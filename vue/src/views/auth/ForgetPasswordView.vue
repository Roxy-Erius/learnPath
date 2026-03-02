<!-- src/views/ForgetPasswordView.vue -->
<template>
  <div class="forget-container">
    <el-card class="forget-form">
      <h2>找回密码</h2>

      <!-- 步骤1：输入信息 & 获取验证码 -->
      <div v-if="!showResult">
        <el-form :model="form" :rules="rules" ref="forgetForm">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" />
          </el-form-item>
          <el-form-item prop="phone">
            <el-input v-model="form.phone" placeholder="手机号" />
          </el-form-item>
          <el-form-item prop="verificationCode">
            <div class="code-row">
              <el-input v-model="form.verificationCode" placeholder="验证码" />
              <el-button
                  :disabled="countdown > 0"
                  @click="sendCode"
                  :loading="sending"
              >
                {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>

          <el-button type="primary" @click="handleSubmit" :loading="loading" class="submit-btn">
            找回密码
          </el-button>
          <el-button @click="$router.push('/login')" link>返回登录</el-button>
        </el-form>
      </div>

      <!-- 步骤2：显示找回结果 -->
      <div v-else class="result-box">
        <h3>✅ 密码找回成功！</h3>
        <p><strong>用户名：</strong>{{ resultData.username }}</p>
        <p><strong>密码：</strong>{{ resultData.password }}</p>
        <el-alert
            title="请妥善保管密码，建议立即修改为更安全的密码。"
            type="info"
            show-icon
            style="margin: 20px 0;"
        />
        <el-button type="primary" @click="$router.push('/login')">
          前往登录
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { sendVerificationCode, forgetPassword } from '@/api/auth';

const router = useRouter();
const forgetForm = ref(null);
const loading = ref(false);
const sending = ref(false);
const countdown = ref(0);
const form = ref({
  username: '',
  phone: '',
  verificationCode: ''
});

// 是否显示结果页面
const showResult = ref(false);
// 存储返回的用户信息
const resultData = ref({});

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  verificationCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
};

const sendCode = async () => {
  try {
    await forgetForm.value.validateField(['username', 'phone']);
    sending.value = true;
    const res = await sendVerificationCode(form.value.username, form.value.phone);

    if (res?.data?.code === 200) {
      ElMessage.success('验证码已发送，请查收短信');
      startCountdown();
    } else {
      ElMessage.error(res?.data?.message || '发送失败');
    }
  } catch (err) {
    ElMessage.error('发送失败：' + (err.response?.data?.message || err.message));
  } finally {
    sending.value = false;
  }
};

const startCountdown = () => {
  countdown.value = 60;
  const timer = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--;
    } else {
      clearInterval(timer);
    }
  }, 1000);
};

const handleSubmit = async () => {
  try {
    await forgetForm.value.validate();
    loading.value = true;

    const res = await forgetPassword(
        form.value.username,
        form.value.phone,
        form.value.verificationCode
    );

    if (res?.data?.code === 200 && res?.data?.data) {
      // 保存返回的用户信息
      resultData.value = res.data.data;
      // 显示结果页面
      showResult.value = true;
      ElMessage.success('密码已找回');
    } else {
      ElMessage.error(res?.data?.message || '找回失败');
    }
  } catch (err) {
    ElMessage.error('请求失败：' + (err.response?.data?.message || err.message));
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.forget-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.forget-form {
  width: 100%;
  max-width: 400px;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.code-row {
  display: flex;
  gap: 10px;
}

.code-row .el-input {
  flex: 1;
}

.submit-btn {
  width: 100%;
  margin: 20px 0;
}

.result-box {
  text-align: center;
  padding: 30px;
}

.result-box h3 {
  color: #67c23a;
  margin-bottom: 20px;
}

.result-box p {
  font-size: 16px;
  margin: 10px 0;
  word-break: break-all;
}

.result-box strong {
  color: #909399;
}
</style>