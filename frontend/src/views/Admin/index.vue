<template>
  <div class="dashboard">
    <div class="page-header">
      <h2 class="page-title">数据统计</h2>
    </div>
    
    <!-- 概览卡片 -->
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon users">👥</div>
        <div class="stat-info">
          <div class="stat-value">{{ overview.userCount || 0 }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon activities">🎭</div>
        <div class="stat-info">
          <div class="stat-value">{{ overview.activityCount || 0 }}</div>
          <div class="stat-label">活动总数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon registrations">📝</div>
        <div class="stat-info">
          <div class="stat-value">{{ overview.registrationCount || 0 }}</div>
          <div class="stat-label">报名总数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon reviews">⭐</div>
        <div class="stat-info">
          <div class="stat-value">{{ overview.evaluationCount || 0 }}</div>
          <div class="stat-label">评价总数</div>
        </div>
      </div>
      
      <div class="stat-card pending">
        <div class="stat-icon pending-icon">⏳</div>
        <div class="stat-info">
          <div class="stat-value">{{ overview.pendingActivityCount || 0 }}</div>
          <div class="stat-label">待审核活动</div>
        </div>
      </div>
      
      <div class="stat-card published">
        <div class="stat-icon published-icon">✅</div>
        <div class="stat-info">
          <div class="stat-value">{{ overview.publishedActivityCount || 0 }}</div>
          <div class="stat-label">已发布活动</div>
        </div>
      </div>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-row">
      <el-card class="chart-card">
        <template #header>
          <span class="card-title">活动审核状态分布</span>
        </template>
        <div class="chart-container" ref="activityStatusChart"></div>
      </el-card>
      
      <el-card class="chart-card">
        <template #header>
          <span class="card-title">分类活动统计</span>
        </template>
        <div class="chart-container" ref="categoryChart"></div>
      </el-card>
    </div>
    
    <div class="charts-row">
      <el-card class="chart-card wide">
        <template #header>
          <span class="card-title">近7天新增用户</span>
        </template>
        <div class="chart-container" ref="userTrendChart"></div>
      </el-card>
    </div>
    
    <!-- 最近活动 -->
    <el-card class="recent-activities">
      <template #header>
        <span class="card-title">最近创建的活动</span>
      </template>
      <el-table :data="recentActivities" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="活动标题" min-width="200" />
        <el-table-column prop="auditStatus" label="审核状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.auditStatus)">
              {{ getStatusText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { 
  getOverviewStatistics, 
  getActivityStatusDistribution, 
  getCategoryActivityCount,
  getRecentUserRegistrations,
  getRecentActivities 
} from '@/api/statistics'
import dayjs from 'dayjs'

const overview = ref({})
const recentActivities = ref([])

// 图表DOM引用
const activityStatusChart = ref(null)
const categoryChart = ref(null)
const userTrendChart = ref(null)

// 图表实例
let statusChartInstance = null
let categoryChartInstance = null
let userTrendChartInstance = null

onMounted(async () => {
  await loadData()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  statusChartInstance?.dispose()
  categoryChartInstance?.dispose()
  userTrendChartInstance?.dispose()
})

const loadData = async () => {
  try {
    // 加载概览数据
    overview.value = await getOverviewStatistics()
    
    // 加载最近活动
    recentActivities.value = await getRecentActivities()
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const initCharts = async () => {
  // 初始化活动状态饼图
  await initStatusPieChart()
  
  // 初始化分类统计饼图
  await initCategoryPieChart()
  
  // 初始化用户趋势图
  await initUserTrendChart()
}

const initStatusPieChart = async () => {
  if (!activityStatusChart.value) return
  
  statusChartInstance = echarts.init(activityStatusChart.value)
  
  try {
    const data = await getActivityStatusDistribution()
    
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: 10,
        top: 'center'
      },
      color: ['#e6a23c', '#67c23a', '#f56c6c'],
      series: [{
        name: '活动状态',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        data: data
      }]
    }
    
    statusChartInstance.setOption(option)
  } catch (error) {
    console.error('加载活动状态分布失败:', error)
  }
}

const initCategoryPieChart = async () => {
  if (!categoryChart.value) return
  
  categoryChartInstance = echarts.init(categoryChart.value)
  
  try {
    const data = await getCategoryActivityCount()
    
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: 10,
        top: 'center'
      },
      color: ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399'],
      series: [{
        name: '分类统计',
        type: 'pie',
        radius: '70%',
        center: ['40%', '50%'],
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    }
    
    categoryChartInstance.setOption(option)
  } catch (error) {
    console.error('加载分类统计失败:', error)
  }
}

const initUserTrendChart = async () => {
  if (!userTrendChart.value) return
  
  userTrendChartInstance = echarts.init(userTrendChart.value)
  
  try {
    const data = await getRecentUserRegistrations()
    
    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: data.map(item => item.date.substring(5)) // 只显示月-日
      },
      yAxis: {
        type: 'value',
        minInterval: 1
      },
      series: [{
        name: '新增用户',
        type: 'bar',
        data: data.map(item => item.count),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409eff' },
            { offset: 1, color: '#67c23a' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }]
    }
    
    userTrendChartInstance.setOption(option)
  } catch (error) {
    console.error('加载用户趋势失败:', error)
  }
}

const handleResize = () => {
  statusChartInstance?.resize()
  categoryChartInstance?.resize()
  userTrendChartInstance?.resize()
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return map[status] || 'info'
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}
</script>

<style scoped lang="scss">
.dashboard {
  padding: 20px;
}

.page-header {
  margin-bottom: 25px;
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 20px;
  margin-bottom: 25px;
}

.stat-card {
  background: white;
  border-radius: var(--radius-md);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-3px);
    box-shadow: var(--shadow-md);
  }
  
  .stat-icon {
    width: 50px;
    height: 50px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    
    &.users { background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%); }
    &.activities { background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%); }
    &.registrations { background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%); }
    &.reviews { background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%); }
    &.pending-icon { background: linear-gradient(135deg, #909399 0%, #a6a9ad 100%); }
    &.published-icon { background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%); }
  }
  
  .stat-info {
    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: var(--text-primary);
    }
    
    .stat-label {
      font-size: 14px;
      color: var(--text-secondary);
      margin-top: 4px;
    }
  }
  
  &.pending {
    border-left: 4px solid #e6a23c;
  }
  
  &.published {
    border-left: 4px solid #67c23a;
  }
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 20px;
  
  .chart-card {
    &.wide {
      grid-column: span 2;
    }
    
    .card-title {
      font-size: 16px;
      font-weight: 600;
    }
    
    .chart-container {
      height: 300px;
    }
  }
}

.recent-activities {
  .card-title {
    font-size: 16px;
    font-weight: 600;
  }
}

@media (max-width: 768px) {
  .charts-row {
    grid-template-columns: 1fr;
    
    .chart-card.wide {
      grid-column: span 1;
    }
  }
}
</style>
