import request, { type ApiResponse } from '@/utils/request'
import type { Product, ProductQueryParams, PageResult } from '@/types'

/**
 * 获取商品列表
 * @param params 查询参数
 */
export function getProducts(params?: ProductQueryParams) {
  return request.get<ApiResponse<PageResult<Product>>>('/products', { params })
}

/**
 * 获取单个商品详情
 * @param id 商品ID
 */
export function getProductById(id: number) {
  return request.get<ApiResponse<Product>>(`/products/${id}`)
}

/**
 * 创建商品
 * @param data 商品数据
 */
export function createProduct(data: Omit<Product, 'id'>) {
  return request.post<ApiResponse<Product>>('/products', data)
}

/**
 * 更新商品
 * @param id 商品ID
 * @param data 商品数据
 */
export function updateProduct(id: number, data: Partial<Product>) {
  return request.put<ApiResponse<Product>>(`/products/${id}`, data)
}

/**
 * 删除商品
 * @param id 商品ID
 */
export function deleteProduct(id: number) {
  return request.delete<ApiResponse<null>>(`/products/${id}`)
}

/**
 * 批量删除商品
 * @param ids 商品ID数组
 */
export function batchDeleteProducts(ids: number[]) {
  return request.post<ApiResponse<null>>('/products/batch-delete', { ids })
}

/**
 * 获取商品分类列表
 */
export function getCategories() {
  return request.get<ApiResponse<string[]>>('/products/categories')
}

/**
 * 更新商品状态
 * @param id 商品ID
 * @param status 状态
 */
export function updateProductStatus(id: number, status: 'active' | 'inactive') {
  return request.patch<ApiResponse<Product>>(`/products/${id}/status`, { status })
}

