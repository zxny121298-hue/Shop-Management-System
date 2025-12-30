import request, { type ApiResponse } from '@/utils/request'
import type { LoginParams, LoginResult, UserInfo } from '@/types'

/**
 * 用户登录
 * @param data 登录参数
 */
export function login(data: LoginParams) {
  return request.post<ApiResponse<LoginResult>>('/auth/login', data)
}

/**
 * 用户登出
 */
export function logout() {
  return request.post<ApiResponse<null>>('/auth/logout')
}

/**
 * 获取当前用户信息
 */
export function getProfile() {
  return request.get<ApiResponse<UserInfo>>('/auth/profile')
}

/**
 * 刷新 Token
 */
export function refreshToken() {
  return request.post<ApiResponse<{ token: string }>>('/auth/refresh')
}

/**
 * 修改密码
 * @param data 密码数据
 */
export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return request.put<ApiResponse<null>>('/auth/password', data)
}
