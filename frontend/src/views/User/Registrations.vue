<template>
  <div class="registrations-page">
    <div class="page-header">
      <h2 class="page-title">我的报名</h2>
    </div>
    
    <div class="registration-list" v-loading="loading">
      <el-empty v-if="!loading && registrationList.length === 0" description="您还没有报名任何活动">
        <el-button type="primary" @click="goToActivities">去看看活动</el-button>
      </el-empty>
      
      <div v-else class="registration-cards">
        <div class="registration-card card" v-for="item in registrationList" :key="item.id">
          <div class="card-header">
            <h3 class="activity-title">{{ item.activityTitle }}</h3>
            <el-tag :type="getStatusType(item.status)">
              {{ getStatusText(item.status) }}
            </el-tag>
          </div>
          
          <div class="card-body">
            <div class="info-row">
              <span class="label">报名时间：</span>
              <span>{{ formatDateTime(item.registrationTime) }}</span>
            </div>
            <div class="info-row" v-if="item.registrationInfo">
              <span class="label">报名信息：</span>
              <span>{{ item.registrationInfo }}</span>
            </div>
            <div class="info-row" v-if="item.approvalReason">
              <span class="label">审核意见：</span>
              <span>{{ item.approvalReason }}</span>
            </div>
          </div>
          
          <div class="card-footer">
            <el-button type="primary" size="small" @click="viewActivity(item.activityId)">
              查看活动
            </el-button>
            <el-button 
              v-if="item.status === 'PENDING'" 
              size="small" 
              @click="handleCancelRegistration(item.id)"
            >
              取消报名
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 分页 -->
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadRegistrations"
          @current-change="loadRegistrations"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyRegistrations, cancelRegistration } from '@/api/registration'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const registrationList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

onMounted(() => {
  loadRegistrations()
})

const loadRegistrations = async () => {
  loading.value = true
  try {
    const result = await getMyRegistrations({ pageNum: pageNum.value, pageSize: pageSize.value })
    registrationList.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载报名列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const formatDateTime = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'CANCELLED': 'info'
  }
  return typeMap[status] || 'info'
}

const viewActivity = (activityId) => {
  router.push(`/activities/${activityId}`)
}

const handleCancelRegistration = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await cancelRegistration(id)
    
    ElMessage.success('取消成功')
    loadRegistrations()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消报名失败:', error)
    }
  }
}

const goToActivities = () => {
  router.push('/activities')
}
</script>

<style scoped lang="scss">
.registrations-page {
  .page-header {
    margin-bottom: 30px;
  }
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.registration-cards {
  display: grid;
  gap: 20px;
}

.registration-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 15px;
    border-bottom: 1px solid var(--divider-color);
    margin-bottom: 15px;
  }
  
  .activity-title {
    font-size: 18px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
  }
  
  .card-body {
    margin-bottom: 15px;
  }
  
  .info-row {
    display: flex;
    margin-bottom: 10px;
    font-size: 14px;
    
    .label {
      color: var(--text-secondary);
      min-width: 100px;
      font-weight: 500;
    }
  }
  
  .card-footer {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    padding-top: 15px;
    border-top: 1px solid var(--divider-color);
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
