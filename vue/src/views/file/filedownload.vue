<template>
  <div class="download-page">
    <h2>文件下载测试</h2>
    <p>点击下方按钮，将从后端下载 <code>main.exe</code></p>

    <button @click="downloadFile" class="download-btn">
      📥 下载 main.exe
    </button>

    <!-- 可选：显示状态 -->
    <div v-if="status" class="status">{{ status }}</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const status = ref('')

const downloadFile = () => {
  // 设置状态
  status.value = '正在准备下载...'

  // 跳转到后端接口（浏览器自动处理下载）
  const url = 'http://localhost:8085/file/download'
  window.location.href = url

  // 可选：延迟清空状态（避免用户以为没反应）
  setTimeout(() => {
    status.value = '已触发下载，请检查下载文件夹'
  }, 1000)
}
</script>

<style scoped>
.download-page {
  padding: 2rem;
  font-family: Arial, sans-serif;
  max-width: 600px;
  margin: 0 auto;
}

h2 {
  color: #333;
}

p {
  color: #666;
  margin-bottom: 1.5rem;
}

.download-btn {
  padding: 12px 24px;
  font-size: 16px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.download-btn:hover {
  background-color: #66b1ff;
}

.download-btn:active {
  background-color: #3a8ee6;
}

.status {
  margin-top: 1rem;
  padding: 0.5rem;
  background: #f0f0f0;
  border-radius: 4px;
  font-size: 14px;
  color: #555;
}
</style>