import request, { type ApiResponse } from '@/utils/request'

export interface DashboardStats {
  totalOrders: number
  pendingOrders: number
  completedOrders: number
  totalRevenue: number
  totalProducts: number
  activeProducts: number
  totalUsers: number
  activeUsers: number
}

/**
 * 获取仪表盘统计数据
 */
export function getDashboardStats() {
  return request.get<ApiResponse<DashboardStats>>('/dashboard/stats')
}
