<template>
  <div class="layout-wrapper">
    <!-- 侧边栏 -->
    <div class="sidebar" :class="{ 'collapsed': isCollapse }">
      <div class="logo">
        <img src="@/assets/logo.png" alt="Logo" v-if="!isCollapse">
        <span v-if="!isCollapse">房产管理</span>
        <img src="@/assets/logo-mini.png" alt="Logo" v-else>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        :collapse="isCollapse"
        :unique-opened="true"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>
        
        <el-sub-menu index="property" v-if="hasPermission('property:manage')">
          <template #title>
            <el-icon><House /></el-icon>
            <span>楼盘管理</span>
          </template>
          <el-menu-item index="/properties">楼盘列表</el-menu-item>
          <el-menu-item index="/properties/create">新增楼盘</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="user" v-if="hasPermission('user:manage')">
          <template #title>
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/users">用户列表</el-menu-item>
          <el-menu-item index="/users/create">新增用户</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="appointment" v-if="hasPermission('appointment:manage')">
          <template #title>
            <el-icon><Calendar /></el-icon>
            <span>预约管理</span>
          </template>
          <el-menu-item index="/appointments">预约列表</el-menu-item>
        </el-sub-menu>
        
        <el-menu-item index="/statistics" v-if="hasPermission('statistics:view')">
          <el-icon><TrendCharts /></el-icon>
          <template #title>统计报表</template>
        </el-menu-item>
        
        <el-menu-item index="/settings" v-if="hasPermission('system:setting')">
          <el-icon><Setting /></el-icon>
          <template #title>系统设置</template>
        </el-menu-item>
      </el-menu>
    </div>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 头部 -->
      <div class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          
          <el-breadcrumb separator="/">
            <el-breadcrumb-item v-for="item in breadcrumbList" :key="item.path" :to="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="user.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ user.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 内容区 -->
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Layout',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const store = useStore()
    
    const isCollapse = ref(false)
    
    // 当前激活的菜单
    const activeMenu = computed(() => {
      return route.path
    })
    
    // 用户信息
    const user = computed(() => store.state.user)
    
    // 面包屑导航
    const breadcrumbList = computed(() => {
      const matched = route.matched.filter(item => item.meta && item.meta.title)
      return matched.map(item => ({
        path: item.path,
        title: item.meta.title
      }))
    })
    
    // 权限检查
    const hasPermission = (permission) => {
      const userRole = user.value?.role
      if (userRole === 'SUPER_ADMIN') return true
      if (userRole === 'ADMIN') {
        return ['property:manage', 'user:manage', 'appointment:manage', 'statistics:view'].includes(permission)
      }
      return false
    }
    
    // 切换侧边栏
    const toggleCollapse = () => {
      isCollapse.value = !isCollapse.value
    }
    
    // 处理下拉菜单命令
    const handleCommand = (command) => {
      switch (command) {
        case 'profile':
          router.push('/profile')
          break
        case 'password':
          router.push('/password')
          break
        case 'logout':
          handleLogout()
          break
      }
    }
    
    // 退出登录
    const handleLogout = () => {
      ElMessageBox.confirm('确认退出登录吗？', '提示', {
        type: 'warning'
      }).then(() => {
        store.dispatch('logout')
        router.push('/login')
        ElMessage.success('退出成功')
      }).catch(() => {})
    }
    
    return {
      isCollapse,
      activeMenu,
      user,
      breadcrumbList,
      hasPermission,
      toggleCollapse,
      handleCommand
    }
  }
}
</script>

<style lang="scss" scoped>
.layout-wrapper {
  display: flex;
  height: 100vh;
}

.sidebar {
  width: 200px;
  background: #304156;
  transition: width 0.3s;
  
  &.collapsed {
    width: 64px;
  }
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #2b2f3a;
    color: #fff;
    font-size: 18px;
    font-weight: bold;
    
    img {
      height: 32px;
      margin-right: 8px;
    }
  }
  
  .sidebar-menu {
    border: none;
    background: #304156;
    
    :deep(.el-menu-item) {
      color: #bfcbd9;
      
      &:hover {
        background: #263445 !important;
        color: #fff !important;
      }
      
      &.is-active {
        background: #409eff !important;
        color: #fff !important;
      }
    }
    
    :deep(.el-sub-menu__title) {
      color: #bfcbd9;
      
      &:hover {
        background: #263445 !important;
        color: #fff !important;
      }
    }
  }
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.header {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .collapse-btn {
      font-size: 20px;
      margin-right: 20px;
      cursor: pointer;
      color: #606266;
      
      &:hover {
        color: #409eff;
      }
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      
      .username {
        margin: 0 8px;
        color: #606266;
      }
    }
  }
}

.content {
  flex: 1;
  padding: 20px;
  background: #f0f2f5;
  overflow-y: auto;
}
</style>