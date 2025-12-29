<template>
  <div class="my-points">
    <el-card class="points-overview">
      <template #header>
        <div class="card-header">
          <span class="title">我的积分</span>
        </div>
      </template>
      
      <div class="points-info" v-loading="loading">
        <div class="points-main">
          <div class="points-value">{{ userPoints.totalPoints || 0 }}</div>
          <div class="points-label">总积分</div>
        </div>
        
        <div class="level-info">
          <div class="level-badge">Lv.{{ userPoints.level || 1 }}</div>
          <div class="level-name">{{ getLevelNameText(userPoints.level) }}</div>
        </div>
      </div>
      
      <!-- 勋章展示 -->
      <div class="badges-section" v-if="badges.length > 0">
        <h4>我的勋章</h4>
        <div class="badges-list">
          <div class="badge-item" v-for="badge in badges" :key="badge.id">
            <span class="badge-icon">{{ badge.badgeIcon }}</span>
            <span class="badge-name">{{ badge.badgeName }}</span>
          </div>
        </div>
      </div>
    </el-card>
    
    <!-- 积分记录 -->
    <el-card class="points-records">
      <template #header>
        <div class="card-header">
          <span class="title">积分记录</span>
        </div>
      </template>
      
      <el-table :data="records" v-loading="recordsLoading" style="width: 100%">
        <el-table-column prop="createTime" label="时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="points" label="积分变动" width="120">
          <template #default="{ row }">
            <span :class="row.points > 0 ? 'points-add' : 'points-sub'">
              {{ row.points > 0 ? '+' : '' }}{{ row.points }}
            </span>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination" v-if="recordsTotal > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="recordsTotal"
          layout="total, prev, pager, next"
          @current-change="loadRecords"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyPoints, getPointsRecords, getMyBadges } from '@/api/points'
import dayjs from 'dayjs'

const loading = ref(false)
const recordsLoading = ref(false)
const userPoints = ref({})
const badges = ref([])
const records = ref([])
const recordsTotal = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const levelNames = ['', '新手居民', '热心居民', '活跃居民', '优秀居民', '明星居民']

onMounted(() => {
  loadUserPoints()
  loadBadges()
  loadRecords()
})

const loadUserPoints = async () => {
  loading.value = true
  try {
    userPoints.value = await getMyPoints()
  } catch (error) {
    console.error('加载积分失败:', error)
  } finally {
    loading.value = false
  }
}

const loadBadges = async () => {
  try {
    badges.value = await getMyBadges()
  } catch (error) {
    console.error('加载勋章失败:', error)
  }
}

const loadRecords = async () => {
  recordsLoading.value = true
  try {
    const result = await getPointsRecords({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    records.value = result.records || []
    recordsTotal.value = result.total || 0
  } catch (error) {
    console.error('加载积分记录失败:', error)
  } finally {
    recordsLoading.value = false
  }
}

const getLevelNameText = (level) => {
  return levelNames[level] || '新手居民'
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}
</script>

<style scoped lang="scss">
.my-points {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.points-overview {
  margin-bottom: 20px;
  
  .card-header {
    .title {
      font-size: 18px;
      font-weight: 600;
    }
  }
  
  .points-info {
    display: flex;
    justify-content: space-around;
    align-items: center;
    padding: 30px 0;
    
    .points-main {
      text-align: center;
      
      .points-value {
        font-size: 48px;
        font-weight: 700;
        color: var(--primary-color);
      }
      
      .points-label {
        color: var(--text-secondary);
        margin-top: 10px;
      }
    }
    
    .level-info {
      text-align: center;
      
      .level-badge {
        width: 80px;
        height: 80px;
        border-radius: 50%;
        background: var(--primary-gradient);
        color: white;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24px;
        font-weight: 700;
        margin: 0 auto 10px;
      }
      
      .level-name {
        color: var(--text-secondary);
      }
    }
  }
  
  .badges-section {
    border-top: 1px solid var(--divider-color);
    padding-top: 20px;
    
    h4 {
      margin: 0 0 15px;
      color: var(--text-primary);
    }
    
    .badges-list {
      display: flex;
      flex-wrap: wrap;
      gap: 15px;
      
      .badge-item {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 8px 16px;
        background: var(--white-gray);
        border-radius: 20px;
        
        .badge-icon {
          font-size: 20px;
        }
        
        .badge-name {
          color: var(--text-primary);
        }
      }
    }
  }
}

.points-records {
  .card-header {
    .title {
      font-size: 18px;
      font-weight: 600;
    }
  }
  
  .points-add {
    color: #67c23a;
    font-weight: 600;
  }
  
  .points-sub {
    color: #f56c6c;
    font-weight: 600;
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 20px;
  }
}
</style>
