<!-- src/views/editor/EditorView.vue -->
<template>
  <el-container style="height: 100vh">
    <!-- 左侧菜单 -->
    <el-aside width="200px" class="sidebar">
      <el-menu
          :default-active="activeMenu"
          @select="handleSelect"
          style="height: 100%;"
      >
        <el-menu-item index="personal-edit">
          <el-icon><Document /></el-icon>
          <span>个人文本编辑</span>
        </el-menu-item>
        <el-menu-item index="con-editor">
          <el-icon><EditPen /></el-icon>
          <span>多人协作编辑</span>
        </el-menu-item>
        <el-menu-item index="tasks">
          <el-icon><List /></el-icon>
          <span>任务分配</span>
        </el-menu-item>
        <el-menu-item index="notification">
          <el-icon><BellFilled /></el-icon>
          <span>通知中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 中间工作区 -->
    <el-main>
      <!-- 右上角用户信息 + 退出登录按钮 -->
      <div class="header-actions">
        <span class="username">{{ username || '用户' }}</span>
        <el-button type="danger" size="small" @click="handleLogout">退出登录</el-button>
      </div>

      <!-- 子路由组件渲染区域 -->
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import { useUserStore } from '@/stores/user';
import { ElMessageBox } from 'element-plus';
import { Document, EditPen, List, BellFilled } from '@element-plus/icons-vue';

const router = useRouter();
const userStore = useUserStore();
const activeMenu = ref('personal-edit');

const username = computed(() => userStore.user?.username);

const isLogin = computed(() => !!userStore.token);

if (!isLogin.value) {
  router.push('/login');
}

const currentPath = computed(() => router.currentRoute.value.path);

watch(currentPath, (path) => {
  if (path.startsWith('/editor/personal-edit')) {
    activeMenu.value = 'personal-edit';
  } else if (path.startsWith('/editor/con-editor')) {
    activeMenu.value = 'con-editor';
  } else if (path.startsWith('/editor/notification')) {
    activeMenu.value = 'notification';
  }
});

const handleSelect = (index) => {
  if (index === 'personal-edit') {
    router.push('/editor/personal-edit');
  } else if (index === 'con-editor') {
    router.push('/editor/con-editor');
  } else if (index === 'notification') {
    router.push('/editor/notification');
  }
};

const handleLogout = () => {
  ElMessageBox.confirm('确定退出登录？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 清除用户信息
    userStore.logout();
    // 跳转到登录页
    router.push('/login');
  });
};
</script>

<style scoped>
.sidebar {
  background: #ffffff;
  border-right: 1px solid #e6e6e6;
}

.header-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
}
</style>