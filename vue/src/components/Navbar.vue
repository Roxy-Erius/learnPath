<template>
  <el-header class="navbar">
    <div class="logo">多人在线编辑系统</div>
    <div class="user-info">
      <span>欢迎，{{ userStore.user?.username }}</span>
      <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
    </div>
  </el-header>
</template>

<script setup>
import { useUserStore } from '@/stores/user';
import { useRouter } from 'vue-router';
import { ElMessageBox } from 'element-plus';

const userStore = useUserStore();
const router = useRouter();

const handleLogout = () => {
  ElMessageBox.confirm('确定退出登录？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout();
    router.push('/login');
  });
};
</script>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #409eff;
  color: white;
  padding: 0 20px;
}
.logo {
  font-size: 18px;
  font-weight: bold;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}
</style>