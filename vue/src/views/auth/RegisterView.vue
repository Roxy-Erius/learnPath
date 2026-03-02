<!-- src/views/auth/RegisterView.vue -->
<template>
  <div class="register-container">
    <el-card class="register-form">
      <h2>注册新账号</h2>
      <el-form :model="form" :rules="rules" ref="registerForm" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="密码（至少6位）"
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input
              v-model="form.phone"
              placeholder="请输入11位手机号（仅数字）"
          />
        </el-form-item>

        <el-form-item label="权限" prop="permission">
          <el-select v-model="form.permission" placeholder="请选择用户权限" style="width: 100%">
            <el-option label="普通用户" :value="0" />
            <el-option label="编辑者" :value="1" />
            <el-option label="管理员" :value="2" />
          </el-select>
        </el-form-item>

        <el-button
            type="primary"
            @click="handleRegister"
            :loading="loading"
            class="register-btn"
        >
          立即注册
        </el-button>
        <el-button @click="$router.push('/login')" link>已有账号？去登录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { register } from '@/api/auth';

const router = useRouter();
const registerForm = ref(null);
const loading = ref(false);

const form = ref({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  permission: null
});

// 校验：确认密码
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.value.password) {
    callback(new Error('两次输入的密码不一致'));
  } else {
    callback();
  }
};

// 校验：11位纯数字手机号
const validatePhone = (rule, value, callback) => {
  if (!value) {
    callback(new Error('手机号不能为空'));
  } else if (!/^\d{11}$/.test(value)) {
    callback(new Error('手机号必须是11位纯数字'));
  } else {
    callback();
  }
};

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  permission: [{ required: true, message: '请选择权限', trigger: 'change' }]
};

const handleRegister = async () => {
  try {
    await registerForm.value.validate();
    loading.value = true;

    // 调用注册 API
    const response = await register(form.value);

    // 🔍 调试日志（发布时可移除）
    console.log('[Register Response]', response?.data);

    // ✅ 判断注册是否成功（根据你后端返回结构）
    if (response.data.code === 200) {
      ElMessage.success('注册成功！请前往登录');

      // 💡 关键：确保跳转执行（加 .catch 避免静默失败）
      router.push('/login').catch((err) => {
        console.warn('[Router Push Error]', err);
      });
    } else {
      const msg = response?.data?.message || '注册失败，请稍后重试';
      ElMessage.error(msg);
      console.error('[Register Failed]', msg);
    }
  } catch (error) {
    // 网络错误或异常
    console.error('[Register Exception]', error);
    const errMsg = error.response?.data?.message || error.message || '网络错误，请检查后端是否运行';
    ElMessage.error('请求失败：' + errMsg);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

.register-form {
  width: 100%;
  max-width: 450px;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.register-btn {
  width: 100%;
  margin: 24px 0;
  height: 48px;
  font-size: 16px;
}

:deep(.el-form-item__label) {
  font-weight: 600;
  color: #333;
}
</style>