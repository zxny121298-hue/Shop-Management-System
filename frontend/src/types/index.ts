// 用户信息类型
export interface UserInfo {
  id: number
  username: string
  email: string
  avatar?: string
  role: string
  status?: string
  createdAt?: string
}

// 登录请求参数
export interface LoginParams {
  username: string
  password: string
}

// 登录响应数据
export interface LoginResult {
  token: string
  refreshToken?: string
  userInfo: UserInfo
}

// 商品类型
export interface Product {
  id: number
  name: string
  price: number
  stock: number
  category: string
  description?: string
  image?: string
  status: 'active' | 'inactive' | 'out_of_stock'
  createdAt?: string
  updatedAt?: string
}

// 商品查询参数
export interface ProductQueryParams {
  page?: number
  pageSize?: number
  keyword?: string
  category?: string
  status?: string
  sortBy?: string
  sortOrder?: 'asc' | 'desc'
}

// 分页响应
export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

// 订单类型
export interface Order {
  id: number
  orderNo: string
  userId?: number
  user?: UserInfo
  totalAmount: number
  status: 'PENDING' | 'PAID' | 'SHIPPED' | 'COMPLETED' | 'CANCELLED'
  items?: OrderItem[]
  createdAt: string
  updatedAt?: string
}

// 订单项类型
export interface OrderItem {
  id: number
  productId: number
  productName: string
  price: number
  quantity: number
}

// 表格列配置类型
export interface TableColumn {
  prop: string
  label: string
  width?: string | number
  minWidth?: string | number
  sortable?: boolean | 'custom'
  fixed?: boolean | 'left' | 'right'
  align?: 'left' | 'center' | 'right'
  formatter?: (row: any, column: any, cellValue: any, index: number) => any
  slot?: string
}

// 分页配置类型
export interface Pagination {
  page: number
  pageSize: number
  total: number
  pageSizes?: number[]
}

