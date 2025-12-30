<template>
  <div class="dashboard-container">
    <h1 class="page-title">仪表盘</h1>

    <!-- 统计卡片 -->
    <el-row :gutter="24" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card stat-card--primary">
          <div class="stat-icon">
            <el-icon :size="28"><ShoppingCart /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-value">{{ stats.totalOrders || 0 }}</span>
            <span class="stat-label">总订单数</span>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card stat-card--success">
          <div class="stat-icon">
            <el-icon :size="28"><Money /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-value">¥{{ formatMoney(stats.totalRevenue) }}</span>
            <span class="stat-label">总收入</span>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card stat-card--warning">
          <div class="stat-icon">
            <el-icon :size="28"><Goods /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-value">{{ stats.totalProducts || 0 }}</span>
            <span class="stat-label">商品总数</span>
          </div>
        </div>
      </el-col>

      <el-col v-if="isAdmin" :xs="24" :sm="12" :lg="6">
        <div class="stat-card stat-card--info">
          <div class="stat-icon">
            <el-icon :size="28"><User /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-value">{{ stats.totalUsers || 0 }}</span>
            <span class="stat-label">注册用户</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 详细统计 -->
    <el-row :gutter="24" class="detail-stats-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>订单状态</span>
            </div>
          </template>
          <div class="order-stats">
            <div class="order-stat-item">
              <span class="label">待处理订单</span>
              <span class="value pending">{{ stats.pendingOrders || 0 }}</span>
            </div>
            <div class="order-stat-item">
              <span class="label">已完成订单</span>
              <span class="value completed">{{ stats.completedOrders || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>商品状态</span>
            </div>
          </template>
          <div class="product-stats">
            <div class="product-stat-item">
              <span class="label">在售商品</span>
              <span class="value active">{{ stats.activeProducts || 0 }}</span>
            </div>
            <div class="product-stat-item">
              <span class="label">活跃用户</span>
              <span class="value users">{{ stats.activeUsers || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
  import { ref, computed, onMounted } from 'vue'
  import { ShoppingCart, Money, Goods, User } from '@element-plus/icons-vue'
  import { getDashboardStats } from '@/api/dashboard'
  import type { DashboardStats } from '@/api/dashboard'
  import { ElMessage } from 'element-plus'
  import { useAuthStore } from '@/stores/auth'

  const stats = ref<DashboardStats>({
    totalOrders: 0,
    pendingOrders: 0,
    completedOrders: 0,
    totalRevenue: 0,
    totalProducts: 0,
    activeProducts: 0,
    totalUsers: 0,
    activeUsers: 0,
  })

  const loading = ref(false)

  // Store
  const authStore = useAuthStore()
  
  // 是否为管理员
  const isAdmin = computed(() => authStore.userInfo?.role === 'ADMIN')

  const fetchStats = async () => {
    loading.value = true
    try {
      const res = await getDashboardStats()
      stats.value = res.data.data
    } catch (error: any) {
      ElMessage.error(error.message || '获取统计数据失败')
    } finally {
      loading.value = false
    }
  }

  const formatMoney = (amount: number) => {
    return new Intl.NumberFormat('zh-CN', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }).format(amount)
  }

  onMounted(() => {
    fetchStats()
  })
</script>

<style lang="scss" scoped>
  .dashboard-container {
    max-width: 1600px;
    margin: 0 auto;
  }

  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #18181b;
    margin: 0 0 24px;
  }

  .stats-row {
    margin-bottom: 24px;
  }

  .stat-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
    transition: transform 0.2s ease, box-shadow 0.2s ease;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }

    .stat-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
    }

    .stat-content {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 4px;

      .stat-value {
        font-size: 24px;
        font-weight: 700;
        color: #18181b;
      }

      .stat-label {
        font-size: 13px;
        color: #71717a;
      }
    }

    &--primary .stat-icon {
      background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
    }

    &--success .stat-icon {
      background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
    }

    &--warning .stat-icon {
      background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
    }

    &--info .stat-icon {
      background: linear-gradient(135deg, #06b6d4 0%, #0891b2 100%);
    }
  }

  .detail-stats-row {
    margin-top: 24px;
  }

  .card-header {
    font-weight: 600;
    color: #18181b;
  }

  .order-stats,
  .product-stats {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .order-stat-item,
  .product-stat-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px;
    background: #f4f4f5;
    border-radius: 8px;

    .label {
      font-size: 14px;
      color: #71717a;
    }

    .value {
      font-size: 18px;
      font-weight: 600;

      &.pending {
        color: #f59e0b;
      }

      &.completed {
        color: #22c55e;
      }

      &.active {
        color: #6366f1;
      }

      &.users {
        color: #06b6d4;
      }
    }
  }
</style>
