import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

// 路由配置
const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: {
      title: '登录',
      requiresAuth: false,
    },
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    meta: {
      requiresAuth: true,
    },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: {
          title: '仪表盘',
          icon: 'Odometer',
          requiresAuth: true,
          roles: ['ADMIN', 'USER'],
        },
      },
      {
        path: 'products',
        name: 'Products',
        component: () => import('@/views/Products.vue'),
        meta: {
          title: '商品管理', // 默认标题，页面内会根据角色动态显示
          icon: 'Goods',
          requiresAuth: true,
          roles: ['ADMIN', 'USER'],
        },
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/Orders.vue'),
        meta: {
          title: '订单管理', // 默认标题，页面内会根据角色动态显示
          icon: 'Document',
          requiresAuth: true,
          roles: ['ADMIN', 'USER'],
        },
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/Users.vue'),
        meta: {
          title: '用户管理',
          icon: 'User',
          requiresAuth: true,
          roles: ['ADMIN'], // 只有管理员可以访问
        },
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: {
          title: '个人中心',
          icon: 'User',
          requiresAuth: true,
          roles: ['ADMIN', 'USER'],
        },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: {
      title: '页面未找到',
      requiresAuth: false,
    },
  },
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

// 路由守卫 - 权限验证
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
  const userRole = userInfo?.role || ''
  
  // 设置页面标题
  const isAdmin = userRole === 'ADMIN'
  const titleSuffix = isAdmin ? 'Shop Admin' : 'Shop'
  document.title = `${to.meta.title || '商城管理系统'} - ${titleSuffix}`

  if (requiresAuth && !token) {
    // 需要认证但没有 token，跳转到登录页
    next({
      path: '/login',
      query: { redirect: to.fullPath },
    })
  } else if (to.path === '/login' && token) {
    // 已登录用户访问登录页，跳转到首页
    next({ path: '/' })
  } else if (requiresAuth && token) {
    // 检查角色权限
    const requiredRoles = to.meta.roles as string[] | undefined
    if (requiredRoles && requiredRoles.length > 0) {
      if (!requiredRoles.includes(userRole)) {
        // 权限不足，跳转到首页
        next({ path: '/dashboard' })
      } else {
        next()
      }
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router

