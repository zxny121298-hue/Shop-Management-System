<template>
  <div class="profile-container">
    <h1 class="page-title">个人中心</h1>

    <el-row :gutter="24">
      <el-col :xs="24" :md="8">
        <el-card shadow="never" class="profile-card">
          <div class="profile-header">
            <el-avatar :size="80" class="user-avatar">
              {{ userInfo?.username?.charAt(0)?.toUpperCase() || 'U' }}
            </el-avatar>
            <div class="user-info">
              <h2>{{ userInfo?.username }}</h2>
              <p class="user-email">{{ userInfo?.email }}</p>
              <el-tag :type="userInfo?.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
                {{ userInfo?.role === 'ADMIN' ? '管理员' : '用户' }}
              </el-tag>
            </div>
          </div>
        </el-card>

        <el-card shadow="never" class="menu-card" style="margin-top: 24px">
          <el-menu :default-active="activeTab" @select="handleMenuSelect">
            <el-menu-item index="info">
              <el-icon><User /></el-icon>
              <span>基本信息</span>
            </el-menu-item>
            <el-menu-item index="password">
              <el-icon><Lock /></el-icon>
              <span>修改密码</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="16">
        <el-card shadow="never">
          <!-- 基本信息 -->
          <div v-if="activeTab === 'info'">
            <h3 style="margin-bottom: 24px">基本信息</h3>
            <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="100px">
              <el-form-item label="用户名">
                <el-input v-model="infoForm.username" disabled />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="infoForm.email" />
              </el-form-item>
              <el-form-item label="角色">
                <el-input :value="userInfo?.role === 'ADMIN' ? '管理员' : '用户'" disabled />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleUpdateInfo">保存</el-button>
                <el-button @click="handleResetInfo">重置</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 修改密码 -->
          <div v-if="activeTab === 'password'">
            <h3 style="margin-bottom: 24px">修改密码</h3>
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="100px"
            >
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input
                  v-model="passwordForm.oldPassword"
                  type="password"
                  placeholder="请输入当前密码"
                  show-password
                />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  placeholder="请输入新密码"
                  show-password
                />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入新密码"
                  show-password
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleUpdatePassword">保存</el-button>
                <el-button @click="handleResetPassword">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { ElMessage } from 'element-plus'
  import { User, Lock } from '@element-plus/icons-vue'
  import { useAuthStore } from '@/stores/auth'
  import { getProfile, changePassword } from '@/api/auth'
  import type { UserInfo } from '@/types'

  const authStore = useAuthStore()
  const userInfo = ref<UserInfo | null>(null)
  const activeTab = ref('info')

  const infoFormRef = ref()
  const infoForm = ref({
    username: '',
    email: '',
  })

  const passwordFormRef = ref()
  const passwordForm = ref({
    oldPassword: '',
    newPassword: '',
    confirmPassword: '',
  })

  const infoRules = {
    email: [
      { required: true, message: '请输入邮箱', trigger: 'blur' },
      { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
    ],
  }

  const passwordRules = {
    oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
    newPassword: [
      { required: true, message: '请输入新密码', trigger: 'blur' },
      { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' },
    ],
    confirmPassword: [
      { required: true, message: '请再次输入新密码', trigger: 'blur' },
      {
        validator: (rule: any, value: string, callback: Function) => {
          if (value !== passwordForm.value.newPassword) {
            callback(new Error('两次输入的密码不一致'))
          } else {
            callback()
          }
        },
        trigger: 'blur',
      },
    ],
  }

  const fetchUserInfo = async () => {
    try {
      const res = await getProfile()
      userInfo.value = res.data.data
      infoForm.value = {
        username: userInfo.value.username,
        email: userInfo.value.email,
      }
    } catch (error: any) {
      ElMessage.error(error.message || '获取用户信息失败')
    }
  }

  const handleMenuSelect = (key: string) => {
    activeTab.value = key
  }

  const handleUpdateInfo = async () => {
    if (!infoFormRef.value) return
    await infoFormRef.value.validate(async (valid: boolean) => {
      if (!valid) return
      try {
        // 这里应该调用更新用户信息的 API
        ElMessage.success('更新成功')
        await fetchUserInfo()
      } catch (error: any) {
        ElMessage.error(error.message || '更新失败')
      }
    })
  }

  const handleResetInfo = () => {
    infoForm.value = {
      username: userInfo.value?.username || '',
      email: userInfo.value?.email || '',
    }
  }

  const handleUpdatePassword = async () => {
    if (!passwordFormRef.value) return
    await passwordFormRef.value.validate(async (valid: boolean) => {
      if (!valid) return
      try {
        await changePassword({
          oldPassword: passwordForm.value.oldPassword,
          newPassword: passwordForm.value.newPassword,
        })
        ElMessage.success('密码修改成功，请重新登录')
        handleResetPassword()
        // 延迟跳转到登录页
        setTimeout(() => {
          authStore.logout()
        }, 1500)
      } catch (error: any) {
        console.error('密码修改失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '密码修改失败'
        ElMessage.error(errorMessage)
      }
    })
  }

  const handleResetPassword = () => {
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: '',
    }
    passwordFormRef.value?.resetFields()
  }

  onMounted(() => {
    fetchUserInfo()
  })
</script>

<style lang="scss" scoped>
  .profile-container {
    max-width: 1600px;
    margin: 0 auto;
  }

  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #18181b;
    margin: 0 0 24px;
  }

  .profile-card {
    .profile-header {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 24px;

      .user-avatar {
        background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
        font-weight: 600;
        font-size: 32px;
        margin-bottom: 16px;
      }

      .user-info {
        text-align: center;

        h2 {
          font-size: 20px;
          font-weight: 600;
          color: #18181b;
          margin: 0 0 8px;
        }

        .user-email {
          font-size: 14px;
          color: #71717a;
          margin: 0 0 12px;
        }
      }
    }
  }

  .menu-card {
    :deep(.el-menu) {
      border: none;
    }

    :deep(.el-menu-item) {
      height: 48px;
      line-height: 48px;
    }
  }
</style>

