<template>
  <div class="orders-container">
    <div class="page-header">
      <h1 class="page-title">{{ isAdmin ? '订单管理' : '我的订单' }}</h1>
      <el-button v-if="isAdmin" type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        创建订单
      </el-button>
    </div>

    <el-card shadow="never">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchOrderNo"
          placeholder="搜索订单号"
          style="width: 200px"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="selectedStatus" placeholder="选择状态" style="width: 150px" clearable>
          <el-option label="待付款" value="PENDING" />
          <el-option label="已付款" value="PAID" />
          <el-option label="已发货" value="SHIPPED" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="orders" style="width: 100%" stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column v-if="isAdmin" label="用户" width="120">
          <template #default="{ row }">
            {{ row.user?.username || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="商品数量" width="100">
          <template #default="{ row }">
            {{ row.items?.length || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="120">
          <template #default="{ row }">
            <span class="amount">¥{{ Number(row.totalAmount).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button
              v-if="!isAdmin && row.status === 'PENDING'"
              type="success"
              link
              size="small"
              @click="handlePay(row)"
            >
              付款
            </el-button>
            <el-button
              v-if="!isAdmin && row.status === 'SHIPPED'"
              type="primary"
              link
              size="small"
              @click="handleReceive(row)"
            >
              已收货
            </el-button>
            <el-button
              v-if="isAdmin && (row.status === 'PENDING' || row.status === 'PAID')"
              type="warning"
              link
              size="small"
              @click="handleUpdateStatus(row)"
            >
              更新状态
            </el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger"
              link
              size="small"
              @click="handleCancel(row)"
            >
              取消订单
            </el-button>
            <el-button
              v-if="isAdmin"
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="800px">
      <div v-if="selectedOrder" class="order-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ selectedOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(selectedOrder.status)">
              {{ getStatusText(selectedOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="isAdmin" label="用户">{{ selectedOrder.user?.username }}</el-descriptions-item>
          <el-descriptions-item label="总金额">
            ¥{{ Number(selectedOrder.totalAmount).toFixed(2) }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="isAdmin ? 1 : 2">
            {{ formatDate(selectedOrder.createdAt) }}
          </el-descriptions-item>
        </el-descriptions>

        <h3 style="margin-top: 24px; margin-bottom: 16px">订单商品</h3>
        <el-table :data="selectedOrder.items" border>
          <el-table-column prop="productName" label="商品名称" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="price" label="单价" width="120">
            <template #default="{ row }">
              ¥{{ Number(row.price).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="{ row }">
              ¥{{ (Number(row.price) * row.quantity).toFixed(2) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <!-- 更新状态对话框 -->
    <el-dialog v-model="statusDialogVisible" title="更新订单状态" width="400px">
      <el-form>
        <el-form-item label="新状态">
          <el-select v-model="newStatus" style="width: 100%">
            <el-option label="已付款" value="PAID" />
            <el-option label="已发货" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmStatus">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, computed, onActivated } from 'vue'
  import { useRoute } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Plus, Search } from '@element-plus/icons-vue'
  import { getOrders, payOrder, receiveOrder, updateOrderStatus, cancelOrder, deleteOrder } from '@/api/order'
  import { useAuthStore } from '@/stores/auth'
  import type { Order, PageResult, OrderQueryParams } from '@/types'

  const authStore = useAuthStore()
  const route = useRoute()
  const isAdmin = computed(() => authStore.userRole === 'ADMIN')

  const loading = ref(false)
  const orders = ref<Order[]>([])
  const searchOrderNo = ref('')
  const selectedStatus = ref('')
  const currentPage = ref(1)
  const pageSize = ref(10)
  const total = ref(0)

  const detailDialogVisible = ref(false)
  const statusDialogVisible = ref(false)
  const selectedOrder = ref<Order | null>(null)
  const newStatus = ref('')

  const fetchOrders = async () => {
    loading.value = true
    try {
      const params: OrderQueryParams = {
        page: currentPage.value,
        pageSize: pageSize.value,
        orderNo: searchOrderNo.value || undefined,
        status: selectedStatus.value || undefined,
      }
      
      // 如果不是管理员，只查询自己的订单
      if (!isAdmin.value) {
        params.userId = authStore.userInfo?.id
      }

      console.log('查询订单参数:', params)
      const res = await getOrders(params)
      console.log('订单查询响应:', res)
      
      if (!res || !res.data) {
        throw new Error('订单查询失败：响应数据为空')
      }
      
      const data: PageResult<Order> = res.data.data
      if (!data) {
        throw new Error('订单查询失败：订单数据为空')
      }
      
      orders.value = data.list || []
      total.value = data.total || 0
      
      console.log('订单列表:', orders.value)
      console.log('订单总数:', total.value)
    } catch (error: any) {
      console.error('获取订单列表失败:', error)
      console.error('错误详情:', {
        message: error.message,
        response: error.response,
        data: error.response?.data,
      })
      ElMessage.error(error.response?.data?.message || error.message || '获取订单列表失败')
    } finally {
      loading.value = false
    }
  }

  const handleSearch = () => {
    currentPage.value = 1
    fetchOrders()
  }

  const handleReset = () => {
    searchOrderNo.value = ''
    selectedStatus.value = ''
    currentPage.value = 1
    fetchOrders()
  }

  const handleCreate = () => {
    ElMessage.info('创建订单功能开发中')
  }

  const handleView = (row: Order) => {
    selectedOrder.value = row
    detailDialogVisible.value = true
  }

  const handleUpdateStatus = (row: Order) => {
    selectedOrder.value = row
    newStatus.value = ''
    statusDialogVisible.value = true
  }

  const handleConfirmStatus = async () => {
    if (!selectedOrder.value || !newStatus.value) return
    try {
      await updateOrderStatus(selectedOrder.value.id!, newStatus.value as any)
      ElMessage.success('状态更新成功')
      statusDialogVisible.value = false
      fetchOrders()
    } catch (error: any) {
      ElMessage.error(error.message || '更新失败')
    }
  }

  const handlePay = async (row: Order) => {
    try {
      await ElMessageBox.confirm(`确定要支付订单 ${row.orderNo} 吗？金额：¥${Number(row.totalAmount).toFixed(2)}`, '确认付款', {
        type: 'info',
        confirmButtonText: '确认付款',
        cancelButtonText: '取消',
      })
      await payOrder(row.id!)
      ElMessage.success('付款成功！')
      fetchOrders()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.response?.data?.message || error.message || '付款失败')
      }
    }
  }

  const handleReceive = async (row: Order) => {
    try {
      await ElMessageBox.confirm(`确定要确认收货订单 ${row.orderNo} 吗？`, '确认收货', {
        type: 'info',
        confirmButtonText: '确认收货',
        cancelButtonText: '取消',
      })
      await receiveOrder(row.id!)
      ElMessage.success('确认收货成功！')
      fetchOrders()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.response?.data?.message || error.message || '确认收货失败')
      }
    }
  }

  const handleCancel = async (row: Order) => {
    try {
      await ElMessageBox.confirm('确定要取消该订单吗？取消后库存将自动恢复。', '取消订单', {
        type: 'warning',
        confirmButtonText: '确认取消',
        cancelButtonText: '不取消',
      })
      await cancelOrder(row.id!)
      ElMessage.success('订单已取消')
      fetchOrders()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.response?.data?.message || error.message || '取消失败')
      }
    }
  }

  const handleDelete = async (row: Order) => {
    try {
      await ElMessageBox.confirm('确定要删除该订单吗？', '提示', {
        type: 'warning',
      })
      await deleteOrder(row.id!)
      ElMessage.success('删除成功')
      fetchOrders()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '删除失败')
      }
    }
  }

  const handleSizeChange = () => {
    fetchOrders()
  }

  const handlePageChange = () => {
    fetchOrders()
  }

  const getStatusType = (status: string) => {
    const types: Record<string, string> = {
      PENDING: 'warning',
      PAID: 'info',
      SHIPPED: 'primary',
      COMPLETED: 'success',
      CANCELLED: 'danger',
    }
    return types[status] || 'info'
  }

  const getStatusText = (status: string) => {
    const texts: Record<string, string> = {
      PENDING: '待付款',
      PAID: '已付款',
      SHIPPED: '已发货',
      COMPLETED: '已完成',
      CANCELLED: '已取消',
    }
    return texts[status] || status
  }

  const formatDate = (date: string) => {
    if (!date) return '-'
    return new Date(date).toLocaleString('zh-CN')
  }

  onMounted(() => {
    fetchOrders()
  })

  // 当页面激活时（从其他页面跳转回来时）刷新订单列表
  onActivated(() => {
    fetchOrders()
  })
</script>

<style lang="scss" scoped>
  .orders-container {
    max-width: 1600px;
    margin: 0 auto;
  }

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
  }

  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #18181b;
    margin: 0;
  }

  .search-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
  }

  .amount {
    font-weight: 600;
    color: #ef4444;
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 16px;
  }

  .order-detail {
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #18181b;
    }
  }
</style>
