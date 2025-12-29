<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="logo-area">
        <span class="logo-icon">🎭</span>
        <span class="logo-text">后台管理</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        background-color="#ffffff"
        text-color="#333333"
        active-text-color="#FF9800"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/activities">
          <el-icon><Calendar /></el-icon>
          <span>活动管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/activity-approvals">
          <el-icon><Document /></el-icon>
          <span>活动审批</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/registrations">
          <el-icon><List /></el-icon>
          <span>报名管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/announcements">
          <el-icon><Bell /></el-icon>
          <span>公告管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/settings">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </el-menu-item>
      </el-menu>
      
      <div class="sidebar-footer">
        <el-button type="primary" link @click="backToHome">
          <el-icon><HomeFilled /></el-icon>
          返回前台
        </el-button>
      </div>
    </aside>
    
    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶部栏 -->
      <header class="admin-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
            {{ item.title }}
          </el-breadcrumb-item>
        </el-breadcrumb>
        
        <div class="user-area">
          <span class="welcome-text">欢迎，{{ userStore.userInfo.realName }}</span>
          <el-dropdown>
            <el-avatar :size="36" :src="userStore.userInfo.avatar">
              {{ userStore.userInfo.realName?.charAt(0) }}
            </el-avatar>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      
      <!-- 内容区域 -->
      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 当前激活的菜单
const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/admin/activities')) return '/admin/activities'
  if (path.startsWith('/admin/registrations')) return '/admin/registrations'
  if (path.startsWith('/admin/users')) return '/admin/users'
  if (path.startsWith('/admin/announcements')) return '/admin/announcements'
  if (path.startsWith('/admin/settings')) return '/admin/settings'
  return '/admin/dashboard'
})

// 面包屑
const breadcrumbs = computed(() => {
  const crumbs = []
  const path = route.path
  
  if (path.includes('/activities')) {
    crumbs.push({ title: '活动管理', path: '/admin/activities' })
    if (path.includes('/create')) crumbs.push({ title: '创建活动' })
    if (path.includes('/edit')) crumbs.push({ title: '编辑活动' })
  } else if (path.includes('/registrations')) {
    crumbs.push({ title: '报名管理', path: '/admin/registrations' })
  } else if (path.includes('/users')) {
    crumbs.push({ title: '用户管理', path: '/admin/users' })
  } else if (path.includes('/settings')) {
    crumbs.push({ title: '系统设置', path: '/admin/settings' })
  }
  
  return crumbs
})

const backToHome = () => {
  router.push('/home')
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('退出成功')
  router.push('/login')
}
</script>

<style scoped lang="scss">
.admin-layout {
  display: flex;
  height: 100vh;
  background: var(--white-soft);
}

.sidebar {
  width: 220px;
  background: var(--white);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid var(--border-color);
  background: var(--primary-gradient);
}

.logo-icon {
  font-size: 24px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-white);
}

.sidebar-menu {
  flex: 1;
  border: none;
  padding: 20px 0;
  
  :deep(.el-menu-item) {
    margin: 4px 12px;
    border-radius: var(--radius-md);
    
    &:hover {
      background: var(--primary-lighter);
    }
    
    &.is-active {
      background: var(--primary-lighter);
      color: var(--primary-color);
      font-weight: 500;
    }
  }
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid var(--border-color);
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.admin-header {
  height: 60px;
  background: var(--white);
  border-bottom: 1px solid var(--border-color);
  padding: 0 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 15px;
}

.welcome-text {
  color: var(--text-secondary);
  font-size: 14px;
}

.admin-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}
</style>
