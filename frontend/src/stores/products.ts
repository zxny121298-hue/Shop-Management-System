import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Product, ProductQueryParams, PageResult } from '@/types'
import {
  getProducts as getProductsApi,
  createProduct as createProductApi,
  updateProduct as updateProductApi,
  deleteProduct as deleteProductApi,
} from '@/api/product'

export const useProductsStore = defineStore('products', () => {
  // 状态
  const products = ref<Product[]>([])
  const loading = ref(false)
  const total = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(10)
  const searchKeyword = ref('')
  const selectedCategory = ref('')

  // 计算属性
  const hasProducts = computed(() => products.value.length > 0)
  const activeProducts = computed(() =>
    products.value.filter(p => p.status === 'active')
  )
  const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

  // 获取商品列表
  async function fetchProducts(params?: ProductQueryParams) {
    loading.value = true
    try {
      const queryParams: ProductQueryParams = {
        page: currentPage.value,
        pageSize: pageSize.value,
        keyword: searchKeyword.value || undefined,
        category: selectedCategory.value || undefined,
        ...params,
      }

      const res = await getProductsApi(queryParams)
      const data: PageResult<Product> = res.data.data

      products.value = data.list
      total.value = data.total
      currentPage.value = data.page
      pageSize.value = data.pageSize

      return data
    } catch (error) {
      console.error('获取商品列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 添加商品
  async function addProduct(product: Omit<Product, 'id'>) {
    loading.value = true
    try {
      const res = await createProductApi(product)
      // 刷新列表
      await fetchProducts()
      return res.data.data
    } catch (error) {
      console.error('添加商品失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 更新商品
  async function updateProduct(id: number, product: Partial<Product>) {
    loading.value = true
    try {
      const res = await updateProductApi(id, product)
      // 更新本地状态
      const index = products.value.findIndex(p => p.id === id)
      if (index !== -1) {
        products.value[index] = { ...products.value[index], ...res.data.data }
      }
      return res.data.data
    } catch (error) {
      console.error('更新商品失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 删除商品
  async function deleteProduct(id: number) {
    loading.value = true
    try {
      await deleteProductApi(id)
      // 从本地状态移除
      products.value = products.value.filter(p => p.id !== id)
      total.value -= 1
    } catch (error) {
      console.error('删除商品失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 设置搜索关键词
  function setSearchKeyword(keyword: string) {
    searchKeyword.value = keyword
    currentPage.value = 1
  }

  // 设置分类筛选
  function setCategory(category: string) {
    selectedCategory.value = category
    currentPage.value = 1
  }

  // 设置当前页
  function setCurrentPage(page: number) {
    currentPage.value = page
  }

  // 设置每页数量
  function setPageSize(size: number) {
    pageSize.value = size
    currentPage.value = 1
  }

  // 重置筛选条件
  function resetFilters() {
    searchKeyword.value = ''
    selectedCategory.value = ''
    currentPage.value = 1
    pageSize.value = 10
  }

  return {
    // 状态
    products,
    loading,
    total,
    currentPage,
    pageSize,
    searchKeyword,
    selectedCategory,
    // 计算属性
    hasProducts,
    activeProducts,
    totalPages,
    // 方法
    fetchProducts,
    addProduct,
    updateProduct,
    deleteProduct,
    setSearchKeyword,
    setCategory,
    setCurrentPage,
    setPageSize,
    resetFilters,
  }
})

