<template>
  <div class="not-found-container">
    <div class="content">
      <h1 class="error-code">404</h1>
      <p class="error-message">页面未找到</p>
      <p class="error-desc">抱歉，您访问的页面不存在</p>
      <el-button type="primary" @click="goHome">返回首页</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { useRouter } from 'vue-router'

  const router = useRouter()

  const goHome = () => {
    router.push('/')
  }
</script>

<style lang="scss" scoped>
  .not-found-container {
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  }

  .content {
    text-align: center;
  }

  .error-code {
    font-size: 120px;
    font-weight: 700;
    color: #6366f1;
    margin: 0;
    line-height: 1;
  }

  .error-message {
    font-size: 24px;
    font-weight: 600;
    color: #18181b;
    margin: 16px 0 8px;
  }

  .error-desc {
    font-size: 14px;
    color: #71717a;
    margin: 0 0 24px;
  }
</style>

