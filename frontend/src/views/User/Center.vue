<template>
  <div class="user-center">
    <el-card class="center-card">
      <template #header>
        <div class="card-header">
          <span class="title">我的报名</span>
        </div>
      </template>
      
      <el-table :data="registrationList" v-loading="loading" style="width: 100%">
        <el-table-column prop="activityId" label="活动" width="200">
          <template #default="{ row }">
            <el-link type="primary" @click="goToActivity(row.activityId)">
              活动 #{{ row.activityId }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="registrationInfo" label="报名信息" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="registrationTime" label="报名时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.registrationTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING' || row.status === 'APPROVED'"
              type="danger"
              link
              @click="handleCancel(row)"
            >
              取消报名
            </el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadMyRegistrations"
          @current-change="loadMyRegistrations"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyRegistrations, cancelRegistration } from '@/api/registration'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const registrationList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

onMounted(() => {
  loadMyRegistrations()
})

const loadMyRegistrations = async () => {
  loading.value = true
  try {
    const result = await getMyRegistrations({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    registrationList.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载报名记录失败:', error)
  } finally {
    loading.value = false
  }
}

const goToActivity = (id) => {
  router.push(`/activities/${id}`)
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', {
      type: 'warning'
    })
    
    await cancelRegistration(row.id)
    ElMessage.success('取消成功')
    loadMyRegistrations()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
    }
  }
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
  return typeMap[status] || ''
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}
</script>

<style scoped lang="scss">
.user-center {
  padding: 20px;
  
  .center-card {
    max-width: 1200px;
    margin: 0 auto;
    
    .card-header {
      .title {
        font-size: 18px;
        font-weight: 600;
        color: var(--text-primary);
      }
    }
    
    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
