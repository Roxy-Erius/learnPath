<!-- src/views/editor/ConEditorView.vue -->
<template>
  <div class="con-editor">
    <div class="header">
      <span>协作文档: {{ documentId }}</span>
      <el-button @click="inviteUser">邀请</el-button>
      <el-button @click="goBack">返回列表</el-button>
    </div>

    <!-- ✅ 使用 WangEditor 组件 -->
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
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import * as Y from 'yjs';
import { WebsocketProvider } from 'y-websocket';
import { useUserStore } from '@/stores/user';
import { getOne, updateDocument } from '@/api/document';
import { invite } from '@/api/conDocument';
// ✅ 引入 WangEditor 组件
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const username = userStore.user?.username;

// ✅ 状态
const title = ref('');
const content = ref('<p>开始编辑...</p>');
const editorRef = ref(null);
const mode = 'default';

// ✅ 配置
const toolbarConfig = {};
const editorConfig = {
  placeholder: '开始协作编辑...',
  MENU_CONF: {
    uploadImage: {
      server: '/upload'
    }
  }
};

// ✅ 文档 ID
const documentId = ref('');

// ✅ Yjs 相关
let ydoc, provider;
let saveInterval;

// ✅ 加载文档
const loadDocument = async () => {
  if (!documentId.value) {
    ElMessage.error('文档 ID 为空');
    return;
  }

  try {
    const res = await getOne(documentId.value);
    if (res.data.code === 200) {
      title.value = res.data.data.title || '未命名文档';
      content.value = res.data.data.content || '<p>开始编辑...</p>';

      // ✅ 初始化 Yjs
      ydoc = new Y.Doc();
      const ytext = ydoc.getText('content');
      ytext.insert(0, content.value);

      // ✅ 连接 WebSocket
      initWebSocket();

    } else {
      ElMessage.error(res.data.message || '获取文档失败');
      router.push('/editor/con-editor');
    }
  } catch (err) {
    console.error('加载文档错误:', err);
    ElMessage.error('网络错误');
    router.push('/editor/con-editor');
  }
};

// ✅ 初始化 WebSocket 和 Yjs 绑定
const initWebSocket = () => {
  const token = userStore.token;
  provider = new WebsocketProvider(
      `ws://localhost:8085/collab/${documentId.value}?token=${encodeURIComponent(token)}`,
      documentId.value,
      ydoc
  );

  // ✅ 绑定 Yjs 和 Editor
  const changeHandler = () => {
    if (!editorRef.value) return;
    const newContent = editorRef.value.getHtml();
    const ytext = ydoc.getText('content');
    if (newContent !== ytext.toString()) {
      ytext.delete(0, ytext.length);
      ytext.insert(0, newContent);
    }
  };

  // 等待编辑器创建后再绑定
  const waitForEditor = () => {
    if (editorRef.value) {
      editorRef.value.on('change', changeHandler);
      ydoc.getText('content').observe(() => {
        if (editorRef.value) {
          editorRef.value.setHtml(ydoc.getText('content').toString());
        }
      });
    } else {
      setTimeout(waitForEditor, 100);
    }
  };
  waitForEditor();

  // ✅ 启动自动保存和快照
  startAutoSave();
};

// ✅ 启动自动保存和快照
const startAutoSave = () => {
  // 1. 定时保存内容到数据库
  saveInterval = setInterval(() => {
    if (ydoc) {
      const currentContent = ydoc.getText('content').toString();
      updateDocument(username, documentId.value, {
        title: title.value,
        content: currentContent
      }).catch(err => console.error('自动保存失败:', err));
    }
  }, 30000);

  // 2. 定时保存快照
  setInterval(async () => {
    if (ydoc) {
      const snapshot = Y.encodeStateAsUpdate(ydoc); // ✅ 获取 Yjs 快照
      const res = await saveSnapshot(documentId.value, snapshot);
      if (res.data.code !== 200) {
        console.warn('保存快照失败:', res.data.message);
      }
    }
  }, 60000); // 每 60 秒保存一次快照
};

// ✅ 编辑器创建完成
const handleCreated = (editor) => {
  editorRef.value = editor;
  console.log('【DEBUG】协作编辑器创建完成');
};

// ✅ 组件挂载
onMounted(() => {
  const idParam = route.params.documentId;
  if (!idParam || idParam.trim() === '') {
    ElMessage.error('文档 ID 无效');
    router.replace('/editor/con-editor');
    return;
  }

  documentId.value = idParam;
  loadDocument();
});

// ✅ 组件卸载
onBeforeUnmount(() => {
  if (saveInterval) clearInterval(saveInterval);
  if (provider) provider.destroy();
  if (ydoc) ydoc.destroy();
  if (editorRef.value) {
    editorRef.value.destroy();
  }
});

// ✅ 邀请用户
const inviteUser = async () => {
  const invitee = prompt('请输入要邀请的用户名:');
  if (!invitee) return;

  try {
    const res = await invite(invitee, documentId.value);
    if (res.data.code === 200) {
      ElMessage.success('邀请成功');
    } else {
      ElMessage.error(res.data.message || '邀请失败');
    }
  } catch (err) {
    console.error('邀请失败:', err);
    ElMessage.error('邀请失败：' + (err.response?.data?.message || '网络错误'));
  }
};

// ✅ 返回列表
const goBack = () => {
  router.push('/editor/con-editor');
};
</script>

<style scoped>
.con-editor {
  padding: 20px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}

.editor-container {
  flex: 1;
  border: 1px solid #ccc;
  padding: 0;
  background: white;
  min-height: 500px;
  border-radius: 4px;
}

:deep(.w-e-text-container) {
  min-height: 400px;
  height: 100%;
}
</style>

<style>
@import '@wangeditor/editor/dist/css/style.css';
</style>