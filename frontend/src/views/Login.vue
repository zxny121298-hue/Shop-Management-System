<template>
  <div class="login-container">
    <div class="login-background">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
    </div>
    
    <div class="login-card">
      <div class="login-header">
        <div class="logo">
          <el-icon :size="48" color="#6366f1">
            <Shop />
          </el-icon>
        </div>
        <h1 class="title">Shop Admin</h1>
        <p class="subtitle">商城管理系统</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        size="large"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item class="remember-me">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <el-link type="primary" :underline="false">忘记密码?</el-link>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>

<!--      <div class="login-footer">-->
<!--        <p>演示账号: admin / admin123</p>-->
<!--      </div>-->
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive } from 'vue'
  import { User, Lock, Shop } from '@element-plus/icons-vue'
  import type { FormInstance, FormRules } from 'element-plus'
  import { ElMessage } from 'element-plus'
  import { useAuthStore } from '@/stores/auth'

  // Store
  const authStore = useAuthStore()

  // 表单引用
  const loginFormRef = ref<FormInstance>()

  // 表单数据
  const loginForm = reactive({
    username: '',
    password: '',
  })

  // 记住我
  const rememberMe = ref(false)

  // 加载状态
  const loading = ref(false)

  // 表单验证规则
  const loginRules: FormRules = {
    username: [
      { required: true, message: '请输入用户名', trigger: 'blur' },
      { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' },
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' },
    ],
  }

  // 登录处理
  const handleLogin = async () => {
    if (!loginFormRef.value) return

    await loginFormRef.value.validate(async valid => {
      if (!valid) return

      loading.value = true

      try {
        await authStore.login({
          username: loginForm.username,
          password: loginForm.password,
        })

        ElMessage.success('登录成功')
      } catch (error: any) {
        ElMessage.error(error.message || '登录失败，请检查用户名和密码')
      } finally {
        loading.value = false
      }
    })
  }
</script>

<style lang="scss" scoped>
  .login-container {
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #1e1b4b 0%, #312e81 50%, #4338ca 100%);
    position: relative;
    overflow: hidden;
  }

  .login-background {
    position: absolute;
    inset: 0;
    pointer-events: none;

    .shape {
      position: absolute;
      border-radius: 50%;
      filter: blur(80px);
      opacity: 0.4;
    }

    .shape-1 {
      width: 500px;
      height: 500px;
      background: #818cf8;
      top: -200px;
      right: -100px;
      animation: float 8s ease-in-out infinite;
    }

    .shape-2 {
      width: 400px;
      height: 400px;
      background: #c084fc;
      bottom: -150px;
      left: -100px;
      animation: float 10s ease-in-out infinite reverse;
    }

    .shape-3 {
      width: 300px;
      height: 300px;
      background: #22d3ee;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      animation: pulse 6s ease-in-out infinite;
    }
  }

  @keyframes float {
    0%,
    100% {
      transform: translateY(0) rotate(0deg);
    }
    50% {
      transform: translateY(-30px) rotate(10deg);
    }
  }

  @keyframes pulse {
    0%,
    100% {
      transform: translate(-50%, -50%) scale(1);
      opacity: 0.4;
    }
    50% {
      transform: translate(-50%, -50%) scale(1.1);
      opacity: 0.6;
    }
  }

  .login-card {
    width: 100%;
    max-width: 420px;
    padding: 48px 40px;
    background: rgba(255, 255, 255, 0.95);
    backdrop-filter: blur(20px);
    border-radius: 24px;
    box-shadow:
      0 25px 50px -12px rgba(0, 0, 0, 0.25),
      0 0 0 1px rgba(255, 255, 255, 0.1);
    position: relative;
    z-index: 1;
  }

  .login-header {
    text-align: center;
    margin-bottom: 40px;

    .logo {
      width: 80px;
      height: 80px;
      margin: 0 auto 20px;
      background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
      border-radius: 20px;
      display: flex;
      align-items: center;
      justify-content: center;
      box-shadow: 0 10px 40px rgba(99, 102, 241, 0.3);
    }

    .title {
      font-size: 28px;
      font-weight: 700;
      color: #1e1b4b;
      margin: 0 0 8px;
      letter-spacing: -0.5px;
      font-family: 'SF Pro Display', -apple-system, BlinkMacSystemFont, sans-serif;
    }

    .subtitle {
      font-size: 14px;
      color: #6b7280;
      margin: 0;
    }
  }

  .login-form {
    :deep(.el-input__wrapper) {
      background: #f8fafc;
      border-radius: 12px;
      padding: 4px 16px;
      box-shadow: none;
      border: 2px solid transparent;
      transition: all 0.3s ease;

      &:hover {
        background: #f1f5f9;
      }

      &.is-focus {
        background: #fff;
        border-color: #6366f1;
        box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.1);
      }
    }

    :deep(.el-input__inner) {
      height: 48px;
      font-size: 15px;
    }

    :deep(.el-form-item) {
      margin-bottom: 24px;
    }
  }

  .remember-me {
    :deep(.el-form-item__content) {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    :deep(.el-checkbox__label) {
      color: #6b7280;
    }
  }

  .login-btn {
    width: 100%;
    height: 52px;
    font-size: 16px;
    font-weight: 600;
    border-radius: 12px;
    background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
    border: none;
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 10px 40px rgba(99, 102, 241, 0.4);
    }

    &:active {
      transform: translateY(0);
    }
  }

  .login-footer {
    text-align: center;
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid #e5e7eb;

    p {
      font-size: 13px;
      color: #9ca3af;
      margin: 0;
    }
  }
</style>

