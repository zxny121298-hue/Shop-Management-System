import request, { type ApiResponse } from '@/utils/request'
import type { UserInfo, PageResult } from '@/types'

// 用户查询参数类型
export interface UserQueryParams {
  page?: number
  pageSize?: number
  keyword?: string
  role?: string
  status?: string
}

// 创建用户参数类型
export interface CreateUserParams {
  username: string
  email: string
  password: string
  role?: string
}

/**
 * 获取用户列表
 * @param params 查询参数
 */
export function getUsers(params?: UserQueryParams) {
  return request.get<ApiResponse<PageResult<UserInfo>>>('/users', { params })
}

/**
 * 获取单个用户详情
 * @param id 用户ID
 */
export function getUserById(id: number) {
  return request.get<ApiResponse<UserInfo>>(`/users/${id}`)
}

/**
 * 创建用户
 * @param data 用户数据
 */
export function createUser(data: CreateUserParams) {
  return request.post<ApiResponse<UserInfo>>('/users', data)
}

/**
 * 更新用户
 * @param id 用户ID
 * @param data 用户数据
 */
export function updateUser(id: number, data: Partial<UserInfo>) {
  return request.put<ApiResponse<UserInfo>>(`/users/${id}`, data)
}

/**
 * 删除用户
 * @param id 用户ID
 */
export function deleteUser(id: number) {
  return request.delete<ApiResponse<null>>(`/users/${id}`)
}

/**
 * 重置用户密码
 * @param id 用户ID
 * @param newPassword 新密码
 */
export function resetUserPassword(id: number, newPassword: string) {
  return request.put<ApiResponse<null>>(`/users/${id}/password`, { newPassword })
}

/**
 * 更新用户角色
 * @param id 用户ID
 * @param role 角色
 */
export function updateUserRole(id: number, role: string) {
  return request.patch<ApiResponse<UserInfo>>(`/users/${id}/role`, { role })
}

/**
 * 批量删除用户
 * @param ids 用户ID数组
 */
export function batchDeleteUsers(ids: number[]) {
  return request.post<ApiResponse<null>>('/users/batch-delete', { ids })
}

