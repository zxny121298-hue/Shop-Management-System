<template>
  <div class="products-container">
    <div class="page-header">
      <h1 class="page-title">{{ isAdmin ? '商品管理' : '商品商城' }}</h1>
      <el-button v-if="isAdmin" type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加商品
      </el-button>
    </div>

    <el-card shadow="never">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商品名称"
          style="width: 300px"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="selectedCategory" placeholder="选择分类" style="width: 150px" clearable>
          <el-option
            v-for="cat in productCategories"
            :key="cat"
            :label="cat"
            :value="cat"
          />
        </el-select>
        <el-select v-model="selectedStatus" placeholder="选择状态" style="width: 150px" clearable>
          <el-option label="上架" value="ACTIVE" />
          <el-option label="下架" value="INACTIVE" />
          <el-option label="缺货" value="OUT_OF_STOCK" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="products" style="width: 100%" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="商品名称" min-width="200" />
        <el-table-column prop="price" label="价格" width="120">
          <template #default="{ row }">
            <span class="price">¥{{ Number(row.price).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" :width="isAdmin ? 250 : 150" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="!isAdmin && row.status === 'ACTIVE' && row.stock > 0"
              type="success"
              link
              size="small"
              @click="handleBuy(row)"
            >
              <el-icon><ShoppingCart /></el-icon>
              购买
            </el-button>
            <el-button
              v-if="isAdmin"
              type="primary"
              link
              size="small"
              @click="handleEdit(row)"
            >
              编辑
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

    <!-- 购买对话框 -->
    <el-dialog v-model="buyDialogVisible" title="购买商品" width="500px">
      <div v-if="selectedProduct" class="buy-dialog">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="商品名称">
            {{ selectedProduct.name }}
          </el-descriptions-item>
          <el-descriptions-item label="单价">
            <span class="price">¥{{ Number(selectedProduct.price).toFixed(2) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="库存">
            {{ selectedProduct.stock }} 件
          </el-descriptions-item>
        </el-descriptions>
        <el-form ref="buyFormRef" :model="buyForm" :rules="buyRules" label-width="100px" style="margin-top: 20px">
          <el-form-item label="购买数量" prop="quantity">
            <el-input-number
              v-model="buyForm.quantity"
              :min="1"
              :max="selectedProduct.stock"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="总金额">
            <span class="total-price">
              ¥{{ ((buyForm.quantity || 0) * Number(selectedProduct.price)).toFixed(2) }}
            </span>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="buyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmBuy">确认购买</el-button>
      </template>
    </el-dialog>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="cat in productCategories"
              :key="cat"
              :label="cat"
              :value="cat"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="上架" value="ACTIVE" />
            <el-option label="下架" value="INACTIVE" />
            <el-option label="缺货" value="OUT_OF_STOCK" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, computed } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Plus, Search, ShoppingCart } from '@element-plus/icons-vue'
  import { getProducts, createProduct, updateProduct, deleteProduct, getCategories } from '@/api/product'
  import { createOrder } from '@/api/order'
  import { useAuthStore } from '@/stores/auth'
  import type { Product, PageResult } from '@/types'

  const authStore = useAuthStore()
  const router = useRouter()
  const isAdmin = computed(() => authStore.userRole === 'ADMIN')

  const loading = ref(false)
  const products = ref<Product[]>([])
  const categories = ref<string[]>([])
  const searchKeyword = ref('')
  const selectedCategory = ref('')
  const selectedStatus = ref('')
  const currentPage = ref(1)
  const pageSize = ref(10)
  const total = ref(0)

  // 商品分类列表
  const productCategories = [
    '电子产品',
    '服装鞋帽',
    '食品饮料',
    '家居用品',
    '图书文具',
    '运动户外',
    '美妆护肤',
    '母婴用品',
    '汽车用品',
    '数码配件',
    '家电',
    '玩具',
    '其他'
  ]

  const dialogVisible = ref(false)
  const dialogTitle = ref('添加商品')
  const formRef = ref()
  const form = ref({
    id: null as number | null,
    name: '',
    price: 0,
    stock: 0,
    category: '',
    description: '',
    status: 'ACTIVE',
  })

  const buyDialogVisible = ref(false)
  const buyFormRef = ref()
  const selectedProduct = ref<Product | null>(null)
  const buyForm = ref({
    quantity: 1,
  })

  const buyRules = {
    quantity: [
      { required: true, message: '请输入购买数量', trigger: 'blur' },
      {
        validator: (_rule: any, value: number, callback: Function) => {
          if (value < 1) {
            callback(new Error('购买数量至少为1'))
          } else if (selectedProduct.value && value > selectedProduct.value.stock) {
            callback(new Error('购买数量不能超过库存'))
          } else {
            callback()
          }
        },
        trigger: 'blur',
      },
    ],
  }

  const rules = {
    name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
    price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
    stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
    category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  }

  const fetchProducts = async () => {
    loading.value = true
    try {
      const res = await getProducts({
        page: currentPage.value,
        pageSize: pageSize.value,
        keyword: searchKeyword.value || undefined,
        category: selectedCategory.value || undefined,
        status: selectedStatus.value || undefined,
      })
      const data: PageResult<Product> = res.data.data
      products.value = data.list
      total.value = data.total
    } catch (error: any) {
      ElMessage.error(error.message || '获取商品列表失败')
    } finally {
      loading.value = false
    }
  }

  const fetchCategories = async () => {
    try {
      const res = await getCategories()
      categories.value = res.data.data
    } catch (error) {
      console.error('获取分类失败', error)
    }
  }

  const handleSearch = () => {
    currentPage.value = 1
    fetchProducts()
  }

  const handleReset = () => {
    searchKeyword.value = ''
    selectedCategory.value = ''
    selectedStatus.value = ''
    currentPage.value = 1
    fetchProducts()
  }

  const handleAdd = () => {
    dialogTitle.value = '添加商品'
    form.value = {
      id: null,
      name: '',
      price: 0,
      stock: 0,
      category: '',
      description: '',
      status: 'ACTIVE',
    }
    dialogVisible.value = true
  }

  const handleEdit = (row: Product) => {
    dialogTitle.value = '编辑商品'
    form.value = { ...row }
    dialogVisible.value = true
  }

  const handleBuy = (row: Product) => {
    if (!row || !row.id) {
      ElMessage.error('商品信息错误')
      return
    }
    if (row.status !== 'ACTIVE') {
      ElMessage.warning('该商品已下架')
      return
    }
    if (row.stock <= 0) {
      ElMessage.warning('该商品库存不足')
      return
    }
    selectedProduct.value = row
    buyForm.value = { quantity: 1 }
    buyDialogVisible.value = true
  }

  const handleConfirmBuy = async () => {
    if (!buyFormRef.value || !selectedProduct.value) {
      ElMessage.error('请选择商品')
      return
    }
    
    await buyFormRef.value.validate(async (valid: boolean) => {
      if (!valid) {
        ElMessage.error('请填写正确的购买数量')
        return
      }
      
      try {
        const userId = authStore.userInfo?.id
        if (!userId) {
          ElMessage.error('请先登录')
          return
        }

        if (!selectedProduct.value.id) {
          ElMessage.error('商品信息错误')
          return
        }

        console.log('开始创建订单，商品ID:', selectedProduct.value.id, '数量:', buyForm.value.quantity)
        
        const res = await createOrder(userId, [
          {
            productId: selectedProduct.value.id,
            quantity: buyForm.value.quantity,
          },
        ])
        
        console.log('订单创建响应:', res)
        
        // 检查响应格式
        if (!res || !res.data) {
          throw new Error('订单创建失败：响应数据为空')
        }
        
        const orderData = res.data.data
        if (!orderData) {
          throw new Error('订单创建失败：订单数据为空')
        }
        
        console.log('订单数据:', orderData)
        
        ElMessage.success({
          message: `购买成功！订单号：${orderData.orderNo || '未知'}`,
          duration: 3000,
        })
        
        buyDialogVisible.value = false
        selectedProduct.value = null
        buyForm.value = { quantity: 1 }
        fetchProducts() // 刷新商品列表以更新库存
        
        // 跳转到订单页面
        setTimeout(() => {
          router.push('/orders')
        }, 1500)
      } catch (error: any) {
        console.error('购买失败:', error)
        console.error('错误详情:', {
          message: error.message,
          response: error.response,
          data: error.response?.data,
        })
        
        let errorMessage = '购买失败，请稍后重试'
        if (error.response?.data?.message) {
          errorMessage = error.response.data.message
        } else if (error.message) {
          errorMessage = error.message
        }
        
        ElMessage.error(errorMessage)
      }
    })
  }

  const handleDelete = async (row: Product) => {
    try {
      await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
        type: 'warning',
      })
      await deleteProduct(row.id!)
      ElMessage.success('删除成功')
      fetchProducts()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '删除失败')
      }
    }
  }

  const handleSubmit = async () => {
    if (!formRef.value) return
    await formRef.value.validate(async (valid: boolean) => {
      if (!valid) return
      try {
        if (form.value.id) {
          await updateProduct(form.value.id, form.value)
          ElMessage.success('更新成功')
        } else {
          await createProduct(form.value)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchProducts()
      } catch (error: any) {
        ElMessage.error(error.message || '操作失败')
      }
    })
  }

  const handleDialogClose = () => {
    formRef.value?.resetFields()
  }

  const handleSizeChange = () => {
    fetchProducts()
  }

  const handlePageChange = () => {
    fetchProducts()
  }

  const getStatusType = (status: string) => {
    const types: Record<string, string> = {
      ACTIVE: 'success',
      INACTIVE: 'info',
      OUT_OF_STOCK: 'danger',
    }
    return types[status] || 'info'
  }

  const getStatusText = (status: string) => {
    const texts: Record<string, string> = {
      ACTIVE: '上架',
      INACTIVE: '下架',
      OUT_OF_STOCK: '缺货',
    }
    return texts[status] || status
  }

  onMounted(() => {
    fetchProducts()
    fetchCategories()
  })
</script>

<style lang="scss" scoped>
  .products-container {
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

  .price {
    font-weight: 600;
    color: #ef4444;
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 16px;
  }

  .buy-dialog {
    .total-price {
      font-size: 20px;
      font-weight: 700;
      color: #ef4444;
    }
  }
</style>
