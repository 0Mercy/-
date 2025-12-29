<template>
  <div class="announcement-list">
    <div class="page-header">
      <h2 class="page-title">社区公告</h2>
    </div>
    
    <div class="announcement-container" v-loading="loading">
      <el-empty v-if="!loading && announcements.length === 0" description="暂无公告" />
      
      <div v-else class="announcement-cards">
        <div 
          class="announcement-card card" 
          v-for="item in announcements" 
          :key="item.id"
          @click="goToDetail(item.id)"
        >
          <div class="card-header">
            <div class="title-row">
              <el-tag v-if="item.isTop" type="danger" size="small">置顶</el-tag>
              <el-tag v-if="item.type === 'IMPORTANT'" type="warning" size="small">重要</el-tag>
              <el-tag v-if="item.type === 'URGENT'" type="danger" size="small">紧急</el-tag>
              <h3 class="title">{{ item.title }}</h3>
            </div>
            <span class="time">{{ formatDate(item.publishTime) }}</span>
          </div>
          
          <div class="card-content">
            <p class="summary">{{ getSummary(item.content) }}</p>
          </div>
          
          <div class="card-footer">
            <span class="view-count">
              <el-icon><View /></el-icon>
              {{ item.viewCount || 0 }}
            </span>
            <el-button type="primary" link>查看详情 →</el-button>
          </div>
        </div>
      </div>
      
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadAnnouncements"
          @current-change="loadAnnouncements"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAnnouncementList } from '@/api/announcement'
import { View } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const announcements = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

onMounted(() => {
  loadAnnouncements()
})

const loadAnnouncements = async () => {
  loading.value = true
  try {
    const result = await getAnnouncementList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: 1  // 只显示已发布的
    })
    announcements.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载公告失败:', error)
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/announcements/${id}`)
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const getSummary = (content) => {
  if (!content) return ''
  return content.length > 100 ? content.substring(0, 100) + '...' : content
}
</script>

<style scoped lang="scss">
.announcement-list {
  max-width: 1000px;
  margin: 0 auto;
  padding: 30px 20px;
}

.page-header {
  margin-bottom: 30px;
  
  .page-title {
    font-size: 28px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.announcement-cards {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.announcement-card {
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-md);
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 15px;
    
    .title-row {
      display: flex;
      align-items: center;
      gap: 8px;
      flex-wrap: wrap;
    }
    
    .title {
      font-size: 18px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0;
    }
    
    .time {
      color: var(--text-secondary);
      font-size: 14px;
      white-space: nowrap;
    }
  }
  
  .card-content {
    margin-bottom: 15px;
    
    .summary {
      color: var(--text-secondary);
      line-height: 1.6;
      margin: 0;
    }
  }
  
  .card-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 15px;
    border-top: 1px solid var(--divider-color);
    
    .view-count {
      display: flex;
      align-items: center;
      gap: 4px;
      color: var(--text-secondary);
      font-size: 14px;
    }
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
