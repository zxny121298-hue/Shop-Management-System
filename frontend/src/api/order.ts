import request, { type ApiResponse } from '@/utils/request'
import type { Order, PageResult } from '@/types'

// 订单查询参数类型
export interface OrderQueryParams {
  page?: number
  pageSize?: number
  orderNo?: string
  status?: string
  userId?: number
  startDate?: string
  endDate?: string
}

/**
 * 获取订单列表
 * @param params 查询参数
 */
export function getOrders(params?: OrderQueryParams) {
  return request.get<ApiResponse<PageResult<Order>>>('/orders', { params })
}

/**
 * 获取单个订单详情
 * @param id 订单ID
 */
export function getOrderById(id: number) {
  return request.get<ApiResponse<Order>>(`/orders/${id}`)
}

/**
 * 创建订单
 * @param userId 用户ID（已废弃，从token中获取）
 * @param items 订单项列表
 */
export function createOrder(userId: number, items: { productId: number; quantity: number }[]) {
  return request.post<ApiResponse<Order>>('/orders', items)
}

/**
 * 付款（普通用户）
 * @param id 订单ID
 */
export function payOrder(id: number) {
  return request.post<ApiResponse<Order>>(`/orders/${id}/pay`)
}

/**
 * 签收订单（普通用户）
 * @param id 订单ID
 */
export function receiveOrder(id: number) {
  return request.post<ApiResponse<Order>>(`/orders/${id}/receive`)
}

/**
 * 更新订单状态（管理员）
 * @param id 订单ID
 * @param status 状态
 */
export function updateOrderStatus(
  id: number,
  status: 'PENDING' | 'PAID' | 'SHIPPED' | 'COMPLETED' | 'CANCELLED'
) {
  return request.patch<ApiResponse<Order>>(`/orders/${id}/status?status=${status}`)
}

/**
 * 取消订单
 * @param id 订单ID
 */
export function cancelOrder(id: number) {
  return request.post<ApiResponse<null>>(`/orders/${id}/cancel`)
}

/**
 * 删除订单
 * @param id 订单ID
 */
export function deleteOrder(id: number) {
  return request.delete<ApiResponse<null>>(`/orders/${id}`)
}

/**
 * 获取订单统计
 */
export function getOrderStats() {
  return request.get<
    ApiResponse<{
      totalOrders: number
      pendingOrders: number
      completedOrders: number
      totalRevenue: number
    }>
  >('/orders/stats')
}

