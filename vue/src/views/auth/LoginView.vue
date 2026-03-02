<!-- src/views/auth/LoginView.vue -->
<template>
  <div class="login-container">
    <el-card class="login-form">
      <h2>多人在线编辑系统 - 登录</h2>
      <el-form :model="form" :rules="rules" ref="loginForm" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
          />
        </el-form-item>

        <el-button
            type="primary"
            @click="handleLogin"
            :loading="loading"
            class="login-btn"
        >
          登录
        </el-button>

        <div class="links">
          <el-link type="info" @click="$router.push('/register')">注册账号</el-link>
          <el-link type="info" @click="$router.push('/forget-password')">忘记密码？</el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/stores/user';
import { login } from '@/api/auth';

const router = useRouter();
const userStore = useUserStore();
const loginForm = ref(null);
const loading = ref(false);
const form = ref({
  username: '',
  password: ''
});

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
};

const handleLogin = async () => {
  await loginForm.value.validate();
  loading.value = true;

  try {
    const res = await login(form.value);
    console.log('[Login Response]', res?.data);

    if (res?.data?.code === 200 && res?.data?.data) {
      const userData = res.data.data;

      userStore.setLogin({
        token: userData.token,
        user: {
          userId: userData.userId,
          username: userData.username,
          phone: userData.phone
        }
      });

      ElMessage.success('登录成功！');
      router.push('/editor');
    } else {
      const msg = res?.data?.message || '用户名或密码错误';
      ElMessage.error(msg);
    }
  } catch (error) {
    console.error('[Login Exception]', error);
    const errMsg = error.response?.data?.message || '网络错误，请检查后端是否运行';
    ElMessage.error('登录失败：' + errMsg);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.login-form {
  width: 100%;
  max-width: 400px;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.login-btn {
  width: 100%;
  height: 44px;
  margin: 24px 0;
  font-size: 16px;
}

.links {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
}

:deep(.el-form-item__label) {
  font-weight: 600;
  color: #333;
}
</style>