<template>
  <div class="layout">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-content">
        <div class="logo">
          <span class="logo-icon">🎭</span>
          <span class="logo-text">万隆社区</span>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/home" class="nav-item">首页</router-link>
          <router-link to="/activities" class="nav-item">活动列表</router-link>
          <router-link to="/announcements" class="nav-item">社区公告</router-link>
          <router-link to="/ranking" class="nav-item">排行榜</router-link>
          <router-link to="/user/center" class="nav-item" v-if="userStore.isLogin">个人中心</router-link>
          <router-link to="/user/my-activities" class="nav-item" v-if="userStore.isLogin">我的活动</router-link>
        </nav>
        
        <div class="user-info">
          <template v-if="userStore.isLogin">
            <el-dropdown>
              <span class="user-name">
                {{ userStore.userInfo.realName || '用户' }}
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="applyActivity">申请创建活动</el-dropdown-item>
                  <el-dropdown-item @click="goToAdmin" v-if="isAdmin">后台管理</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="goToRegister" class="register-btn">注册</el-button>
            <el-button type="primary" @click="goToLogin">登录</el-button>
          </template>
        </div>
      </div>
    </header>
    
    <!-- 主内容区 -->
    <main class="main-content">
      <router-view />
    </main>
    
    <!-- 底部 -->
    <footer class="footer">
      <p>&copy; 2025 万隆社区文化活动管理系统 | 让社区更美好</p>
    </footer>
  </div>
</template>

<script setup>
import { useUserStore } from '@/store/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { computed } from 'vue'

const userStore = useUserStore()
const router = useRouter()

// 是否管理员
const isAdmin = computed(() => userStore.userInfo.roleId !== 3)

const goToLogin = () => {
  router.push('/login')
}

const goToRegister = () => {
  router.push('/register')
}

const goToUserCenter = () => {
  router.push('/user/center')
}

const goToMyActivities = () => {
  router.push('/user/my-activities')
}

const goToAdmin = () => {
  router.push('/admin')
}

const applyActivity = () => {
  router.push('/apply-activity')
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('退出成功')
  router.push('/home')
}
</script>

<style scoped lang="scss">
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: var(--primary-gradient);
  box-shadow: var(--shadow-md);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.logo-icon {
  font-size: 28px;
}

.logo-text {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-white);
}

.nav-menu {
  display: flex;
  gap: 30px;
}

.nav-item {
  color: var(--text-white);
  text-decoration: none;
  font-size: 16px;
  transition: opacity 0.3s;
  padding: 10px 0;
  border-bottom: 2px solid transparent;
}

.nav-item:hover,
.nav-item.router-link-active {
  opacity: 0.8;
  border-bottom-color: var(--text-white);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.register-btn {
  background: transparent;
  border-color: var(--text-white);
  color: var(--text-white);
  
  &:hover {
    background: rgba(255, 255, 255, 0.1);
    border-color: var(--text-white);
    color: var(--text-white);
  }
}

.user-name {
  color: var(--text-white);
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

.main-content {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
}

.footer {
  background: var(--white);
  border-top: 1px solid var(--border-color);
  padding: 20px;
  text-align: center;
  color: var(--text-secondary);
}
</style>
