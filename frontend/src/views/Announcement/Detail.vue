<template>
  <div class="announcement-detail" v-loading="loading">
    <div class="back-btn">
      <el-button @click="goBack" :icon="ArrowLeft">返回</el-button>
    </div>
    
    <el-card v-if="announcement" class="detail-card">
      <template #header>
        <div class="card-header">
          <div class="title-row">
            <el-tag v-if="announcement.isTop" type="danger" size="small">置顶</el-tag>
            <el-tag v-if="announcement.type === 'IMPORTANT'" type="warning" size="small">重要</el-tag>
            <el-tag v-if="announcement.type === 'URGENT'" type="danger" size="small">紧急</el-tag>
            <h1 class="title">{{ announcement.title }}</h1>
          </div>
          <div class="meta">
            <span class="time">发布时间：{{ formatDate(announcement.publishTime) }}</span>
            <span class="views">浏览：{{ announcement.viewCount || 0 }}</span>
          </div>
        </div>
      </template>
      
      <div class="content" v-html="formatContent(announcement.content)"></div>
    </el-card>
    
    <el-empty v-else-if="!loading" description="公告不存在" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getAnnouncementDetail } from '@/api/announcement'
import { ArrowLeft } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const announcement = ref(null)

onMounted(() => {
  loadAnnouncement()
})

const loadAnnouncement = async () => {
  loading.value = true
  try {
    const id = route.params.id
    announcement.value = await getAnnouncementDetail(id)
  } catch (error) {
    console.error('加载公告详情失败:', error)
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/announcements')
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}
</script>

<style scoped lang="scss">
.announcement-detail {
  max-width: 900px;
  margin: 0 auto;
  padding: 30px 20px;
}

.back-btn {
  margin-bottom: 20px;
}

.detail-card {
  .card-header {
    .title-row {
      display: flex;
      align-items: center;
      gap: 10px;
      flex-wrap: wrap;
      margin-bottom: 15px;
    }
    
    .title {
      font-size: 24px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0;
    }
    
    .meta {
      display: flex;
      gap: 20px;
      color: var(--text-secondary);
      font-size: 14px;
    }
  }
  
  .content {
    line-height: 1.8;
    color: var(--text-primary);
    font-size: 16px;
  }
}
</style>
