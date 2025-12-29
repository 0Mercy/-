<template>
  <div class="home-page">
    <!-- Banner -->
    <div class="banner">
      <div class="banner-content">
        <h1 class="banner-title">万隆社区文化活动</h1>
        <p class="banner-subtitle">参与精彩活动，共建美好社区</p>
        <el-button type="primary" size="large" @click="goToActivities" class="banner-button">
          浏览活动
        </el-button>
      </div>
    </div>
    
    <!-- 推荐活动 -->
    <div class="page-container">
      <div class="section-header">
        <h2 class="section-title">🌟 推荐活动</h2>
      </div>
      
      <el-row :gutter="20" v-loading="loading">
        <el-col :xs="24" :sm="12" :md="8" v-for="activity in recommendActivities" :key="activity.id">
          <div class="activity-card" @click="goToDetail(activity.id)">
            <div class="activity-cover">
              <el-image :src="activity.coverImage || '/default-cover.jpg'" fit="cover" />
              <span class="activity-status" :class="getStatusClass(activity.status)">
                {{ getStatusText(activity.status) }}
              </span>
            </div>
            <div class="activity-info">
              <h3 class="activity-title">{{ activity.title }}</h3>
              <div class="activity-meta">
                <div class="meta-item">
                  <el-icon><Calendar /></el-icon>
                  <span>{{ formatDate(activity.startTime) }}</span>
                </div>
                <div class="meta-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ activity.location }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      
      <div class="empty-state" v-if="!loading && recommendActivities.length === 0">
        <div class="empty-state-icon">📭</div>
        <div class="empty-state-text">暂无推荐活动</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getActivityList } from '@/api/activity'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const recommendActivities = ref([])

onMounted(() => {
  loadRecommendActivities()
})

const loadRecommendActivities = async () => {
  loading.value = true
  try {
    const result = await getActivityList({ pageNum: 1, pageSize: 6, status: 'PUBLISHED' })
    recommendActivities.value = result.records || []
  } catch (error) {
    console.error('加载推荐活动失败:', error)
  } finally {
    loading.value = false
  }
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const getStatusText = (status) => {
  const statusMap = {
    'DRAFT': '草稿',
    'PUBLISHED': '已发布',
    'ONGOING': '进行中',
    'COMPLETED': '已结束',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const getStatusClass = (status) => {
  return `status-${status.toLowerCase()}`
}

const goToActivities = () => {
  router.push('/activities')
}

const goToDetail = (id) => {
  router.push(`/activities/${id}`)
}
</script>

<style scoped lang="scss">
.home-page {
  min-height: 100vh;
}

.banner {
  background: var(--primary-gradient);
  color: var(--text-white);
  padding: 80px 20px;
  text-align: center;
}

.banner-content {
  max-width: 800px;
  margin: 0 auto;
}

.banner-title {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 20px;
}

.banner-subtitle {
  font-size: 20px;
  margin-bottom: 40px;
  opacity: 0.95;
}

.banner-button {
  font-size: 18px;
  padding: 16px 40px;
  height: auto;
}

.section-header {
  margin: 40px 0 30px;
}

.section-title {
  font-size: 28px;
  font-weight: 600;
  color: var(--text-primary);
}

.activity-card {
  background: var(--white);
  border-radius: var(--radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 20px;
  
  &:hover {
    box-shadow: var(--shadow-md);
    transform: translateY(-4px);
  }
}

.activity-cover {
  position: relative;
  height: 200px;
  overflow: hidden;
  
  .el-image {
    width: 100%;
    height: 100%;
  }
}

.activity-status {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.9);
  font-weight: 500;
  
  &.status-published {
    color: var(--success-color);
  }
  
  &.status-ongoing {
    color: var(--primary-color);
  }
  
  &.status-completed {
    color: var(--text-secondary);
  }
}

.activity-info {
  padding: 20px;
}

.activity-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 15px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.activity-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  font-size: 14px;
  
  .el-icon {
    color: var(--primary-color);
  }
}
</style>
