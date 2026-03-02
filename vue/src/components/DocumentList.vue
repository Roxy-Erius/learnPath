<!-- src/components/DocumentList.vue -->
<template>
  <div class="document-list">
    <div class="list-header">
      <h4>📚 我的文档</h4>
      <el-button type="primary" size="small" @click="createNew">新建</el-button>
    </div>

    <!-- 搜索框 + 搜索按钮 -->
    <div class="search-box">
      <el-input
          v-model="keyword"
          placeholder="搜索标题或内容"
          clearable
          style="width: 70%;"
      />
      <el-button type="primary" size="small" @click="searchNow">搜索</el-button>
    </div>

    <!-- 文档列表 -->
    <el-menu
        :default-active="activeDocId"
        @select="handleSelect"
    >
      <el-menu-item
          v-for="doc in documents"
          :key="doc.documentId"
          :index="doc.documentId.toString()"
      >
        <div class="doc-item">
          <div class="doc-title">{{ doc.title }}</div>
          <div class="doc-time">
            {{ formatDate(doc.updateTime || doc.createTime) }}
          </div>
        </div>
      </el-menu-item>
    </el-menu>

    <!-- 分页（可选） -->
    <el-pagination
        v-if="total > pageSize"
        small
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePageChange"
        style="margin-top: 15px; justify-content: center;"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/stores/user';
import { createDocument, getDocuments } from '@/api/document'; // ✅ 导入 createDocument

const router = useRouter();
const userStore = useUserStore();

const documents = ref([]);
const activeDocId = ref('');
const keyword = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

// ✅ 先定义 debounce 函数
const debounce = (func, delay) => {
  let timer;
  return (...args) => {
    clearTimeout(timer);
    timer = setTimeout(() => func.apply(this, args), delay);
  };
};

// ✅ 再定义 debouncedSearch
const debouncedSearch = debounce((q) => {
  currentPage.value = 1;
  loadDocuments();
}, 300);

// 加载文档列表
const loadDocuments = async () => {
  const username = userStore.user?.username;
  if (!username) return;

  try {
    const res = await getDocuments(username, {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      keyword: keyword.value.trim()
    });

    if (res.data.code === 200) {
      documents.value = res.data.data || [];
      total.value = res.data.data?.length || 0;
    } else {
      ElMessage.error(res.data.message || '加载失败');
    }
  } catch (err) {
    ElMessage.error('网络错误');
  }
};

// 新建文档
const createNew = async () => {
  const username = userStore.user?.username;
  if (!username) return;

  try {
    const res = await createDocument(username, {
      title: '未命名文档',
      content: '<p>开始编辑...</p>'
    });
    if (res.data.code === 200) {
      ElMessage.success('新建成功');
      loadDocuments();
      router.push(`/editor/personal-edit/${res.data.data.documentId}`);
    } else {
      ElMessage.error(res.data.message || '创建失败');
    }
  } catch (err) {
    ElMessage.error('创建失败');
  }
};

// 点击“搜索”按钮
const searchNow = () => {
  currentPage.value = 1;
  loadDocuments();
};

// 选择文档
const handleSelect = (id) => {
  router.push(`/editor/personal-edit/${id}`);
};

// 分页切换
const handlePageChange = (page) => {
  currentPage.value = page;
  loadDocuments();
};

// 工具函数
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  return new Date(dateStr).toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

// 初始化
onMounted(loadDocuments);
</script>

<style scoped>
.document-list { padding: 20px; }
.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
.search-box {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}
.doc-item {
  display: flex;
  flex-direction: column;
}
.doc-title {
  font-weight: 600;
  margin-bottom: 4px;
}
.doc-time {
  font-size: 12px;
  color: #999;
}
</style>