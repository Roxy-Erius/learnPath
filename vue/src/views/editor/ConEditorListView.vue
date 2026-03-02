<!-- src/views/editor/ConEditorListView.vue -->
<template>
  <div class="con-editor-list">
    <div class="header-actions">
      <el-input v-model="keyword" placeholder="搜索标题或内容" clearable style="width: 300px;" @input="debouncedSearch" />
    </div>
    <el-table :data="documents" style="width: 100%; margin-top: 20px;" @row-click="handleRowClick">
      <el-table-column prop="title" label="标题" />
      <el-table-column label="更新时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.updatedTime || scope.row.createdTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="scope">
          <el-button size="small" @click.stop="handleRowClick(scope.row)">进入编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加分页组件 -->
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
import { getDocuments } from '@/api/document';

const router = useRouter();
const userStore = useUserStore();
const documents = ref([]);
const keyword = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const debounce = (func, delay) => {
  let timer;
  return (...args) => {
    clearTimeout(timer);
    timer = setTimeout(() => func.apply(this, args), delay);
  };
};

const debouncedSearch = debounce(() => {
  currentPage.value = 1;
  loadDocuments();
}, 300);

const loadDocuments = async () => {
  const username = userStore.user?.username;
  if (!username) return;

  try {
    const res = await getDocuments(username, {
      keyword: keyword.value.trim(),
      pageNum: currentPage.value,
      pageSize: pageSize.value
    });
    if (res.data.code === 200) {
      const pageData = res.data.data || {};
      documents.value = pageData.records.map(doc => ({
        ...doc,
        id: doc.id
      })) || [];
      total.value = pageData.total || 0;
    } else {
      ElMessage.error(res.data.message || '加载失败');
      documents.value = [];
      total.value = 0;
    }
  } catch (err) {
    console.error('[Load Documents Error]', err);
    ElMessage.error('网络错误：' + (err.response?.data?.message || err.message || '请求失败'));
    documents.value = [];
    total.value = 0;
  }
};

const handleRowClick = (row) => {
  if (!row.id) {
    ElMessage.error('文档 ID 无效');
    return;
  }
  router.push(`/editor/con-editor/${row.id}`); // ✅ 跳转到协作编辑页
};

const handlePageChange = (page) => {
  currentPage.value = page;
  loadDocuments();
};

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  return new Date(dateStr).toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

onMounted(loadDocuments);
</script>

<style scoped>
.con-editor-list {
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