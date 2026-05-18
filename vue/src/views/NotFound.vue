<template>
  <div class="not-found">
    <div class="not-found-content">
      <h1 class="error-code">404</h1>
      <p class="error-message">抱歉，您访问的页面不存在</p>
      <p class="error-hint">请检查网址是否正确，或返回首页</p>
      <button class="back-btn" @click="goHome">返回首页</button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/home')
}
</script>

<style scoped>
.not-found {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: #fafaf5;
}

.not-found-content {
  text-align: center;
  padding: 40px;
}

.error-code {
  font-size: 120px;
  font-weight: 800;
  color: #0f5c2e;
  margin: 0;
  line-height: 1;
  opacity: 0.3;
}

.error-message {
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
  margin: 16px 0 8px;
}

.error-hint {
  font-size: 14px;
  color: #6b7280;
  margin: 0 0 32px;
}

.back-btn {
  display: inline-block;
  padding: 12px 32px;
  background: #0f5c2e;
  color: #ffffff;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.back-btn:hover {
  background: #0d4f28;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(15, 92, 46, 0.3);
}
</style>
