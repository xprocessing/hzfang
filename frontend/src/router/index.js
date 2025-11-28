import { createRouter, createWebHistory } from 'vue-router'
import store from '@/store'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页', keepAlive: true }
  },
  {
    path: '/properties',
    name: 'PropertyList',
    component: () => import('@/views/properties/list.vue'),
    meta: { title: '楼盘列表' }
  },
  {
    path: '/properties/:id',
    name: 'PropertyDetail',
    component: () => import('@/views/properties/detail.vue'),
    meta: { title: '楼盘详情' }
  },
  {
    path: '/map',
    name: 'MapSearch',
    component: () => import('@/views/map/index.vue'),
    meta: { title: '地图找房' }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/user/favorites.vue'),
    meta: { title: '我的收藏', requiresAuth: true }
  },
  {
    path: '/appointments',
    name: 'Appointments',
    component: () => import('@/views/user/appointments.vue'),
    meta: { title: '预约记录', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/user/profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/register.vue'),
    meta: { title: '注册' }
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
  document.title = to.meta.title ? `${to.meta.title} - 房产网站` : '房产网站'
  
  // 检查是否需要登录
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router