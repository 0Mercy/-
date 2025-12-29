<template>
  <div class="page-container">
    <div class="page-title">活动列表</div>
    
    <!-- 搜索筛选 -->
    <div class="search-bar card">
      <el-row :gutter="16">
        <el-col :xs="24" :sm="8">
          <el-input v-model="searchParams.keyword" placeholder="搜索活动名称" clearable @clear="handleSearch">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-select v-model="searchParams.categoryId" placeholder="活动分类" clearable @change="handleSearch">
            <el-option label="全部" :value="null" />
            <el-option label="文艺演出" :value="1" />
            <el-option label="体育运动" :value="2" />
            <el-option label="知识讲座" :value="3" />
            <el-option label="手工制作" :value="4" />
            <el-option label="志愿服务" :value="5" />
          </el-select>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-select v-model="searchParams.status" placeholder="活动状态" clearable @change="handleSearch">
            <el-option label="全部" :value="null" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="进行中" value="ONGOING" />
            <el-option label="已结束" value="COMPLETED" />
          </el-select>
        </el-col>
        <el-col :xs="24" :sm="4">
          <el-button type="primary" @click="handleSearch" style="width: 100%">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-col>
      </el-row>
    </div>
    
    <!-- 活动列表 -->
    <el-row :gutter="20" v-loading="loading">
      <el-col :xs="24" :sm="12" :md="8" v-for="activity in activityList" :key="activity.id">
        <div class="activity-card" @click="goToDetail(activity.id)">
          <div class="activity-cover">
            <el-image :src="activity.coverImage || '/default-cover.jpg'" fit="cover" />
            <span class="activity-status">{{ getStatusText(activity.status) }}</span>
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
    
    <div class="empty-state" v-if="!loading && activityList.length === 0">
      <div class="empty-state-icon">📭</div>
      <div class="empty-state-text">暂无活动</div>
    </div>
    
    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="searchParams.pageNum"
        v-model:page-size="searchParams.pageSize"
        :total="total"
        :page-sizes="[9, 18, 36]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSearch"
        @current-change="handleSearch"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getActivityList } from '@/api/activity'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const activityList = ref([])
const total = ref(0)

const searchParams = reactive({
  pageNum: 1,
  pageSize: 9,
  keyword: '',
  categoryId: null,
  status: null
})

onMounted(() => {
  loadActivityList()
})

const loadActivityList = async () => {
  loading.value = true
  try {
    const result = await getActivityList(searchParams)
    activityList.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载活动列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchParams.pageNum = 1
  loadActivityList()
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

const goToDetail = (id) => {
  router.push(`/activities/${id}`)
}
</script>

<style scoped lang="scss">
.search-bar {
  margin-bottom: 30px;
  
  .el-select {
    width: 100%;
  }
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
  color: var(--primary-color);
  font-weight: 500;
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

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}
</style>
