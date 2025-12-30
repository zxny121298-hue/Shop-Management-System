<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapsed ? '64px' : '240px'" class="layout-aside">
      <div class="logo-container">
        <el-icon :size="28" color="#fff">
          <Shop />
        </el-icon>
        <span v-show="!isCollapsed" class="logo-text">{{ isAdmin ? 'Shop Admin' : 'Shop' }}</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        :collapse-transition="false"
        class="sidebar-menu"
        background-color="transparent"
        text-color="#a1a1aa"
        active-text-color="#fff"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>

        <el-menu-item index="/products">
          <el-icon><Goods /></el-icon>
          <template #title>{{ isAdmin ? '商品管理' : '商城' }}</template>
        </el-menu-item>

        <el-menu-item index="/orders">
          <el-icon><Document /></el-icon>
          <template #title>{{ isAdmin ? '订单管理' : '我的订单' }}</template>
        </el-menu-item>

        <el-menu-item v-if="isAdmin" index="/users">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>

        <el-menu-item index="/profile">
          <el-icon><UserFilled /></el-icon>
          <template #title>个人中心</template>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <el-button
          :icon="isCollapsed ? Expand : Fold"
          circle
          @click="toggleCollapse"
        />
      </div>
    </el-aside>

    <!-- 主内容区域 -->
    <el-container class="main-container">
      <!-- 头部 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRoute.meta?.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-tooltip content="全屏" placement="bottom">
            <el-button :icon="FullScreen" circle size="small" @click="toggleFullscreen" />
          </el-tooltip>

          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="36" class="user-avatar">
                {{ userInfo?.username?.charAt(0)?.toUpperCase() || 'U' }}
              </el-avatar>
              <div class="user-details">
                <span class="username">{{ userInfo?.username || '用户' }}</span>
                <span class="role">{{ userInfo?.role || '管理员' }}</span>
              </div>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>

            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  系统设置
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容 -->
      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
  import { ref, computed } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import {
    Shop,
    Odometer,
    Goods,
    Document,
    User,
    UserFilled,
    Setting,
    SwitchButton,
    Fold,
    Expand,
    FullScreen,
    ArrowDown,
  } from '@element-plus/icons-vue'
  import { ElMessageBox, ElMessage } from 'element-plus'
  import { useAuthStore } from '@/stores/auth'

  // Store
  const authStore = useAuthStore()
  const route = useRoute()
  const router = useRouter()

  // 侧边栏折叠状态
  const isCollapsed = ref(false)

  // 当前路由
  const currentRoute = computed(() => route)

  // 当前激活菜单
  const activeMenu = computed(() => route.path)

  // 用户信息
  const userInfo = computed(() => authStore.userInfo)
  
  // 是否为管理员
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')


  // 切换侧边栏折叠
  const toggleCollapse = () => {
    isCollapsed.value = !isCollapsed.value
  }

  // 切换全屏
  const toggleFullscreen = () => {
    if (!document.fullscreenElement) {
      document.documentElement.requestFullscreen()
    } else {
      document.exitFullscreen()
    }
  }

  // 处理下拉菜单命令
  const handleCommand = async (command: string) => {
    switch (command) {
      case 'profile':
        router.push('/profile')
        break
      case 'settings':
        ElMessage.info('系统设置功能开发中')
        break
      case 'logout':
        ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }).then(() => {
          authStore.logout()
        })
        break
    }
  }

</script>

<style lang="scss" scoped>
  .layout-container {
    height: 100vh;
    overflow: hidden;
  }

  .layout-aside {
    background: linear-gradient(180deg, #18181b 0%, #27272a 100%);
    display: flex;
    flex-direction: column;
    transition: width 0.3s ease;
    border-right: 1px solid #3f3f46;
  }

  .logo-container {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    border-bottom: 1px solid #3f3f46;
    padding: 0 16px;

    .logo-text {
      font-size: 18px;
      font-weight: 700;
      color: #fff;
      white-space: nowrap;
      font-family: 'SF Pro Display', -apple-system, BlinkMacSystemFont, sans-serif;
    }
  }

  .sidebar-menu {
    flex: 1;
    border: none;
    padding: 16px 8px;
    overflow-y: auto;

    &::-webkit-scrollbar {
      width: 4px;
    }

    &::-webkit-scrollbar-thumb {
      background: #52525b;
      border-radius: 2px;
    }

    :deep(.el-menu-item) {
      height: 48px;
      line-height: 48px;
      margin-bottom: 4px;
      border-radius: 8px;
      transition: all 0.2s ease;

      &:hover {
        background: rgba(99, 102, 241, 0.1) !important;
      }

      &.is-active {
        background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%) !important;
        color: #fff !important;
        font-weight: 500;
      }

      .el-icon {
        font-size: 18px;
      }
    }

    :deep(.el-menu--collapse) {
      .el-menu-item {
        padding: 0 !important;
        justify-content: center;
      }
    }
  }

  .sidebar-footer {
    padding: 16px;
    border-top: 1px solid #3f3f46;
    display: flex;
    justify-content: center;

    .el-button {
      background: #3f3f46;
      border-color: #52525b;
      color: #a1a1aa;

      &:hover {
        background: #52525b;
        border-color: #71717a;
        color: #fff;
      }
    }
  }

  .main-container {
    background: #f4f4f5;
    display: flex;
    flex-direction: column;
  }

  .layout-header {
    height: 64px;
    background: #fff;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 24px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
    border-bottom: 1px solid #e4e4e7;
  }

  .header-left {
    display: flex;
    align-items: center;

    :deep(.el-breadcrumb__item) {
      .el-breadcrumb__inner {
        color: #71717a;

        &.is-link:hover {
          color: #6366f1;
        }
      }

      &:last-child .el-breadcrumb__inner {
        color: #18181b;
        font-weight: 500;
      }
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 12px;

    .el-button {
      background: #f4f4f5;
      border: none;
      color: #71717a;

      &:hover {
        background: #e4e4e7;
        color: #18181b;
      }
    }

  }

  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 6px 12px;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: #f4f4f5;
    }

    .user-avatar {
      background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
      font-weight: 600;
    }

    .user-details {
      display: flex;
      flex-direction: column;
      line-height: 1.3;

      .username {
        font-size: 14px;
        font-weight: 500;
        color: #18181b;
      }

      .role {
        font-size: 12px;
        color: #71717a;
      }
    }

    .dropdown-icon {
      color: #71717a;
      margin-left: 4px;
    }
  }

  .layout-main {
    flex: 1;
    padding: 24px;
    overflow-y: auto;

    &::-webkit-scrollbar {
      width: 6px;
    }

    &::-webkit-scrollbar-thumb {
      background: #d4d4d8;
      border-radius: 3px;
    }

    &::-webkit-scrollbar-thumb:hover {
      background: #a1a1aa;
    }
  }

  // 页面过渡动画
  .fade-slide-enter-active,
  .fade-slide-leave-active {
    transition: all 0.3s ease;
  }

  .fade-slide-enter-from {
    opacity: 0;
    transform: translateX(20px);
  }

  .fade-slide-leave-to {
    opacity: 0;
    transform: translateX(-20px);
  }

</style>

