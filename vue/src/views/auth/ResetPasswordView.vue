<!-- src/views/ResetPasswordView.vue -->
<template>
  <div class="reset-container">
    <el-card class="reset-form">
      <h2>重置密码</h2>
      <el-form :model="form" :rules="rules" ref="resetForm">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" readonly />
        </el-form-item>
        <el-form-item prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" placeholder="旧密码" />
        </el-form-item>
        <el-form-item prop="newPassword">
          <el-input v-model="form.newPassword" type="password" placeholder="新密码" />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="确认新密码" />
        </el-form-item>
        <el-button type="primary" @click="handleReset" :loading="loading" class="reset-btn">
          确认重置
        </el-button>
        <el-button @click="$router.back()" link>返回</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { resetPassword } from '@/api/auth';

const router = useRouter();
const resetForm = ref(null);
const loading = ref(false);
const form = ref({
  username: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

// 从 localStorage 或 store 获取当前用户名（假设登录后保存了 user）
onMounted(() => {
  const user = JSON.parse(localStorage.getItem('user'));
  if (user?.username) {
    form.value.username = user.username;
  } else {
    ElMessage.warning('请先登录');
    router.push('/login');
  }
});

const validateConfirm = (rule, value, callback) => {
  if (value !== form.value.newPassword) {
    callback(new Error('两次密码不一致'));
  } else {
    callback();
  }
};

const rules = {
  username: [{ required: true }],
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
};

const handleReset = async () => {
  await resetForm.value.validate();
  loading.value = true;
  try {
    const res = await resetPassword({
      username: form.value.username,
      oldPassword: form.value.oldPassword,
      newPassword: form.value.newPassword
    });
    if (res.data.success) {
      ElMessage.success('密码重置成功，请重新登录');
      localStorage.removeItem('user');
      router.push('/login');
    } else {
      ElMessage.error(res.data.message || '重置失败');
    }
  } catch (err) {
    ElMessage.error('请求失败：' + (err.response?.data?.message || err.message));
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.reset-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: #f5f7fa;
}
.reset-form {
  width: 400px;
  padding: 30px;
}
.reset-btn {
  width: 100%;
  margin: 20px 0;
}
</style>