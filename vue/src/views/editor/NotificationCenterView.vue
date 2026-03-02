<!-- src/views/editor/NotificationCenterView.vue -->
<template>
  <div class="notification-center">
    <div class="header-actions"></div>
    <el-table :data="invitations" style="width: 100%; margin-top: 20px;" @row-click="handleRowClick">
      <el-table-column prop="inviter" label="邀请人" />
      <el-table-column label="操作" width="100">
        <template #default="scope">
          <el-button size="small" type="primary" @click.stop="handleAcceptInvitation(scope.row)">接受</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
        v-if="total > pageSize"
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePageChange"
        style="margin-top: 20px; justify-content: center; display: flex;"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/stores/user';
import { getAllInvitation, acceptInvitation } from '@/api/conDocument';

const router = useRouter();
const userStore = useUserStore();
const invitations = ref([]);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const keyword = ref('');

const loadInvitations = async () => {
  const username = userStore.user?.username;
  if (!username) return;

  try {
    const res = await getAllInvitation(username, {
      keyword: keyword.value.trim(),
      pageNum: currentPage.value,
      pageSize: pageSize.value
    });
    if (res.data.code === 200) {
      const pageData = res.data.data || {};
      invitations.value = pageData.records || [];
      total.value = pageData.total || 0;
    } else {
      ElMessage.error(res.data.message || '加载邀请失败');
      invitations.value = [];
      total.value = 0;
    }
  } catch (err) {
    console.error('[Load Invitations Error]', err);
    ElMessage.error('网络错误：' + (err.response?.data?.message || err.message || '请求失败'));
    invitations.value = [];
    total.value = 0;
  }
};

const handleAcceptInvitation = async (row) => {
  try {
    const res = await acceptInvitation(row.invitationId);
    if (res.data.code === 200) {
      ElMessage.success('接受邀请成功');
      // ✅ 跳转到协作编辑页面，携带 documentId（从 row 中获取）
      router.push(`/editor/con-editor/${row.documentId}`);
    } else {
      ElMessage.error(res.data.message || '接受邀请失败');
    }
  } catch (err) {
    console.error('接受邀请失败:', err);
    ElMessage.error('接受邀请失败：' + (err.response?.data?.message || '网络错误'));
  }
};

const handleRowClick = (row) => {
  if (!row.invitationId || !row.documentId) {
    ElMessage.error('邀请信息无效');
    return;
  }
  handleAcceptInvitation(row);
};

const handlePageChange = (page) => {
  currentPage.value = page;
  loadInvitations();
};

onMounted(loadInvitations);
</script>

<style scoped>
.notification-center {
  padding: 20px;
  min-height: 100vh;
}
.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
  margin-bottom: 20px;
}
</style>