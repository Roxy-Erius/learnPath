<template>
  <div class="local-container">
    <!-- 顶部导航栏 -->
    <div class="local-header">
      <div class="local-header-left">
        <img src="@/assets/image/logo.png" alt="Logo">
        <div class="title">My-blog</div>
      </div>
      <div class="local-header-center">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/local/home' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ router.currentRoute.value.meta.name }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="local-header-right">
        <el-dropdown style="cursor: pointer" @command="handleCommand">
          <div style="padding-right: 20px; display: flex; align-items: center">
            <img style="width: 40px; height: 40px; border-radius: 50%;" src="@/assets/image/avatar.png" alt="头像">
            <span style="margin-left: 5px; color: white">{{ userName }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人资料</el-dropdown-item>
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div style="display: flex">
      <!-- 侧边栏菜单 -->
      <div class="local-main-left">
        <el-menu
            :default-active="router.currentRoute.value.path"
            :default-openeds="['1', '2']"
            router
            class="sidebar-menu"
        >
          <el-menu-item index="/local/home">
            <el-icon><HomeFilled /></el-icon>
            <span>系统首页</span>
          </el-menu-item>

          <el-sub-menu index="1">
            <template #title>
              <el-icon><Menu /></el-icon>
              <span>信息管理</span>
            </template>
            <!-- 可以在这里添加信息管理的子菜单 -->
          </el-sub-menu>

          <el-sub-menu index="2">
            <template #title>
              <el-icon><Menu /></el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/local/admin">管理员信息</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </div>

      <!-- 主内容区 -->
      <div class="local-main-right">
        <RouterView />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { HomeFilled, Menu } from '@element-plus/icons-vue'

const router = useRouter()
const userName = ref('管理员')

// 检查登录状态
onMounted(() => {
  const token = localStorage.getItem('userToken')
  const userPhone = localStorage.getItem('userPhone')

  if (!token) {
    // 未登录，跳转到登录页
    router.push('/login')
    return
  }

  // 如果有用户手机号，显示手机号
  if (userPhone) {
    userName.value = userPhone
  }
})

// 处理下拉菜单命令
const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      ElMessage.info('个人资料功能开发中...')
      break
    case 'password':
      ElMessage.info('修改密码功能开发中...')
      break
    case 'logout':
      await handleLogout()
      break
  }
}

// 处理退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // 清除本地存储的用户信息
    localStorage.removeItem('userToken')
    localStorage.removeItem('userPhone')
    localStorage.removeItem('userInfo')

    ElMessage.success('退出成功')

    // 跳转到登录页
    router.push('/login')
  } catch (error) {
    // 用户取消退出
    console.log('取消退出登录')
  }
}
</script>

<style scoped>
@import "@/assets/css/local.css";

.local-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.local-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #2c3e50;
  color: white;
  padding: 0 20px;
  height: 60px;
}

.local-header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.local-header-left img {
  width: 32px;
  height: 32px;
}

.title {
  font-size: 18px;
  font-weight: bold;
}

.local-header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

.local-header-right {
  display: flex;
  align-items: center;
}

/* 侧边栏样式 */
.local-main-left {
  width: 200px;
  background: #34495e;
  min-height: calc(100vh - 60px);
}

.sidebar-menu {
  border: none;
  background: #34495e;
}

.sidebar-menu .el-menu-item,
.sidebar-menu .el-sub-menu__title {
  color: #bdc3c7;
}

.sidebar-menu .el-menu-item:hover,
.sidebar-menu .el-sub-menu__title:hover {
  background: #2c3e50;
  color: white;
}

.sidebar-menu .el-menu-item.is-active {
  background: #3498db;
  color: white;
}

/* 主内容区样式 */
.local-main-right {
  flex: 1;
  padding: 20px;
  background: #ecf0f1;
  min-height: calc(100vh - 60px);
  overflow-y: auto;
}
</style>