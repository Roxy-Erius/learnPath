<!-- src/views/editor/PersonalEditEditorView.vue -->
<template>
  <div class="personal-edit-editor">
    <div class="header-actions">
      <el-input v-model="title" placeholder="请输入文档标题" clearable style="width: 300px;" />
    </div>

    <!-- ✅ 使用 WangEditor -->
    <div class="editor-container">
      <Toolbar
          :editor="editorRef"
          :defaultConfig="toolbarConfig"
          :mode="mode"
          style="border-bottom: 1px solid #ccc"
      />
      <Editor
          v-model="content"
          :defaultConfig="editorConfig"
          :mode="mode"
          @on-created="handleCreated"
          style="height: 500px; overflow-y: auto;"
      />
    </div>

    <div class="footer-actions">
      <el-button @click="goBack">退出</el-button>
      <el-button type="primary" @click="saveDocument">保存</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useUserStore } from '@/stores/user';
import { updateDocument, getOne } from '@/api/document';
// ✅ 引入 WangEditor
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';

const router = useRouter();
const route = useRoute(); // ✅ 获取路由对象
const userStore = useUserStore();
const username = userStore.user?.username;

const title = ref('');
const content = ref('<p>开始编辑...</p>'); // ✅ 双向绑定内容
const editorRef = ref(null);
const mode = 'default';

// ✅ 编辑器配置
const toolbarConfig = {};
const editorConfig = {
  placeholder: '请输入内容...',
  MENU_CONF: {
    // 可选：自定义菜单
  }
};

// ✅ 文档 ID（String 类型）
const documentId = ref('');

// ✅ 获取并验证 documentId
onMounted(() => {
  console.log('【DEBUG】onMounted 执行了');
  const idParam = route.params.documentId; // ✅ 使用 route.params.documentId

  console.log('【DEBUG】route.params:', route.params);
  console.log('【DEBUG】documentId:', idParam);

  if (!idParam || idParam.trim() === '') {
    ElMessage.error('文档 ID 无效');
    router.replace('/editor/personal-edit');
    return;
  }

  documentId.value = idParam;
  console.log('【DEBUG】准备加载文档...');
  loadDocument(); // ✅ 加载文档内容
});

// ✅ 加载文档内容
const loadDocument = async () => {
  if (!documentId.value) {
    ElMessage.error('文档 ID 为空');
    return;
  }

  console.log('【DEBUG】正在加载文档，ID:', documentId.value);

  try {
    const res = await getOne(documentId.value);
    if (res.data.code === 200) {
      title.value = res.data.data.title || '未命名文档'; // ✅ 访问 title 字段
      content.value = res.data.data.content || '<p>开始编辑...</p>'; // ✅ 访问 content 字段
      if (editorRef.value) {
        editorRef.value.setHtml(content.value);
      }
    } else {
      ElMessage.error(res.message || '获取文档失败');
      router.push('/editor/personal-edit');
    }
  } catch (err) {
    console.error('加载文档错误:', err);
    ElMessage.error('网络错误');
    router.push('/editor/personal-edit');
  }
};

// ✅ 保存文档
const saveDocument = async () => {
  if (!username || !documentId.value) {
    ElMessage.error('用户或文档信息无效');
    return;
  }

  try {
    const res = await updateDocument(username, documentId.value, {
      title: title.value,
      content: content.value
    });

    if (res.data.code === 200) {
      ElMessage.success('保存成功');
    } else {
      ElMessage.error(res.message || '保存失败');
    }
  } catch (err) {
    console.error('[Save Document Error]', err);
    ElMessage.error('保存失败：' + (err.response?.data?.message || '网络错误'));
  }
};

// ✅ 退出编辑
const goBack = () => {
  ElMessageBox.confirm('是否保存当前更改？', '提示', {
    confirmButtonText: '保存',
    cancelButtonText: '不保存',
    type: 'warning',
    distinguishCancelAndClose: true
  })
      .then(async () => {
        await saveDocument();
        router.push('/editor/personal-edit');
      })
      .catch((action) => {
        if (action === 'cancel') {
          router.push('/editor/personal-edit');
        }
      });
};

// ✅ 编辑器创建完成
const handleCreated = (editor) => {
  editorRef.value = editor;
  console.log('【DEBUG】编辑器创建完成');
};

// ✅ 组件卸载时销毁编辑器
onBeforeUnmount(() => {
  const editor = editorRef.value;
  if (editor == null) return;
  editor.destroy();
});

// ✅ 加载文档
// 注意：loadDocument() 已在 onMounted 中调用
</script>

<style scoped>
.personal-edit-editor {
  padding: 20px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header-actions {
  margin-bottom: 20px;
}

.editor-container {
  flex: 1;
  border: 1px solid #ccc;
  padding: 0;
  margin-bottom: 20px;
  background: white;
}

.footer-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>

<!-- ✅ 引入 WangEditor 样式 -->
<style>
@import '@wangeditor/editor/dist/css/style.css';
</style>