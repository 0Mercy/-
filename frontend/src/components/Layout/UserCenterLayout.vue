<template>
  <div class="user-center-layout">
    <div class="sidebar">
      <div class="sidebar-header">
        <div class="user-avatar">
          <el-icon :size="40"><User /></el-icon>
        </div>
        <div class="user-name">{{ userStore.userInfo.realName || '用户' }}</div>
        <div class="user-role">{{ getRoleName(userStore.userInfo.roleId) }}</div>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <span>返回首页</span>
        </el-menu-item>
        <el-menu-item index="/user/center">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
        <el-menu-item index="/user/registrations">
          <el-icon><Tickets /></el-icon>
          <span>我的报名</span>
        </el-menu-item>
        <el-menu-item index="/user/my-activities">
          <el-icon><Calendar /></el-icon>
          <span>我的活动</span>
        </el-menu-item>
        <el-menu-item index="/user/my-reviews">
          <el-icon><ChatDotRound /></el-icon>
          <span>我的评价</span>
        </el-menu-item>
        <el-menu-item index="/user/points">
          <el-icon><Trophy /></el-icon>
          <span>我的积分</span>
        </el-menu-item>
        <el-menu-item index="/user/settings">
          <el-icon><Setting /></el-icon>
          <span>个人设置</span>
        </el-menu-item>
        <el-menu-item index="/admin" v-if="isAdmin">
          <el-icon><Setting /></el-icon>
          <span>后台管理</span>
        </el-menu-item>
        <el-menu-item index="logout">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </el-menu-item>
      </el-menu>
    </div>
    
    <div class="content-area">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  User, 
  Tickets, 
  Calendar, 
  Setting, 
  SwitchButton,
  ChatDotRound,
  HomeFilled,
  Trophy
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const isAdmin = computed(() => userStore.userInfo.roleId !== 3)

const getRoleName = (roleId) => {
  const roleMap = {
    1: '管理员',
    2: '组织者',
    3: '普通用户'
  }
  return roleMap[roleId] || '用户'
}

const handleMenuSelect = async (index) => {
  if (index === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      userStore.logout()
      ElMessage.success('退出成功')
      router.push('/home')
    } catch {
      // 用户取消
    }
  } else {
    router.push(index)
  }
}
</script>

<style scoped lang="scss">
.user-center-layout {
  display: flex;
  min-height: calc(100vh - 60px);
  background: var(--white-gray);
}

.sidebar {
  width: 260px;
  background: var(--white);
  box-shadow: var(--shadow-sm);
  position: sticky;
  top: 60px;
  height: calc(100vh - 60px);
  overflow-y: auto;
  
  &::-webkit-scrollbar {
    width: 6px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: var(--border-color);
    border-radius: 3px;
  }
}

.sidebar-header {
  padding: 40px 20px 30px;
  text-align: center;
  border-bottom: 1px solid var(--divider-color);
}

.user-avatar {
  width: 80px;
  height: 80px;
  margin: 0 auto 15px;
  border-radius: 50%;
  background: var(--primary-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-white);
}

.user-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.user-role {
  font-size: 14px;
  color: var(--text-secondary);
  padding: 4px 12px;
  background: var(--white-gray);
  border-radius: 12px;
  display: inline-block;
}

.sidebar-menu {
  border: none;
  
  :deep(.el-menu-item) {
    height: 50px;
    line-height: 50px;
    margin: 4px 12px;
    border-radius: var(--radius-sm);
    
    &:hover {
      background: var(--primary-light);
      color: var(--primary-color);
    }
    
    &.is-active {
      background: var(--primary-gradient);
      color: var(--text-white);
      
      .el-icon {
        color: var(--text-white);
      }
    }
    
    .el-icon {
      margin-right: 8px;
      color: var(--text-secondary);
    }
  }
}

.content-area {
  flex: 1;
  padding: 30px;
  overflow-y: auto;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-center-layout {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    position: static;
    height: auto;
  }
  
  .content-area {
    padding: 20px;
  }
}
</style>
