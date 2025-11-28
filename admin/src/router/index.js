import { createRouter, createWebHistory } from 'vue-router'
import store from '@/store'
import Layout from '@/layout'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'DataBoard' }
      }
    ]
  },
  {
    path: '/properties',
    component: Layout,
    redirect: '/properties/list',
    meta: { title: '楼盘管理', icon: 'House', roles: ['ADMIN', 'SUPER_ADMIN'] },
    children: [
      {
        path: 'list',
        name: 'PropertyList',
        component: () => import('@/views/properties/list.vue'),
        meta: { title: '楼盘列表' }
      },
      {
        path: 'create',
        name: 'PropertyCreate',
        component: () => import('@/views/properties/create.vue'),
        meta: { title: '新增楼盘' }
      },
      {
        path: 'edit/:id',
        name: 'PropertyEdit',
        component: () => import('@/views/properties/edit.vue'),
        meta: { title: '编辑楼盘' }
      }
    ]
  },
  {
    path: '/users',
    component: Layout,
    redirect: '/users/list',
    meta: { title: '用户管理', icon: 'User', roles: ['ADMIN', 'SUPER_ADMIN'] },
    children: [
      {
        path: 'list',
        name: 'UserList',
        component: () => import('@/views/users/list.vue'),
        meta: { title: '用户列表' }
      },
      {
        path: 'create',
        name: 'UserCreate',
        component: () => import('@/views/users/create.vue'),
        meta: { title: '新增用户' }
      }
    ]
  },
  {
    path: '/appointments',
    component: Layout,
    children: [
      {
        path: '',
        name: 'Appointments',
        component: () => import('@/views/appointments/index.vue'),
        meta: { title: '预约管理', roles: ['ADMIN', 'SUPER_ADMIN'] }
      }
    ]
  },
  {
    path: '/statistics',
    component: Layout,
    children: [
      {
        path: '',
        name: 'Statistics',
        component: () => import('@/views/statistics/index.vue'),
        meta: { title: '统计报表', roles: ['ADMIN', 'SUPER_ADMIN'] }
      }
    ]
  },
  {
    path: '/settings',
    component: Layout,
    children: [
      {
        path: '',
        name: 'Settings',
        component: () => import('@/views/settings/index.vue'),
        meta: { title: '系统设置', roles: ['SUPER_ADMIN'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = store.getters.token
  
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 房产管理系统` : '房产管理系统'
  
  // 不需要登录的页面
  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
    return
  }
  
  // 检查是否需要登录
  if (!token) {
    next('/login')
    return
  }
  
  // 检查角色权限
  const user = store.getters.user
  if (to.meta.roles && !to.meta.roles.includes(user?.role)) {
    // 无权限访问
    next('/403')
    return
  }
  
  next()
})

export default router