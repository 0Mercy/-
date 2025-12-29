<template>
  <div class="my-activities">
    <el-card class="activity-card">
      <template #header>
        <div class="card-header">
          <span class="title">我的活动</span>
          <el-button type="primary" @click="goToCreate">申请创建活动</el-button>
        </div>
      </template>
      
      <!-- 使用Tabs区分创建的活动和报名的活动 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="我创建的活动" name="created">
          <el-table :data="createdList" v-loading="createdLoading" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="活动标题" min-width="200" />
            <el-table-column prop="auditStatus" label="审核状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getAuditStatusType(row.auditStatus)">
                  {{ getAuditStatusText(row.auditStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button type="primary" link @click="goToEdit(row.id)" v-if="row.auditStatus === 'PENDING'">
                  编辑
                </el-button>
                <el-button type="info" link @click="goToDetail(row.id)">查看</el-button>
                <el-button type="danger" link @click="handleDelete(row)" v-if="row.auditStatus === 'PENDING' || row.auditStatus === 'REJECTED'">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination" v-if="createdTotal > 0">
            <el-pagination
              v-model:current-page="createdPageNum"
              v-model:page-size="createdPageSize"
              :total="createdTotal"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadCreatedActivities"
              @current-change="loadCreatedActivities"
            />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="我报名的活动" name="registered">
          <el-empty v-if="!registeredLoading && registeredList.length === 0" description="您还没有报名任何活动">
            <el-button type="primary" @click="goToActivities">去看看活动</el-button>
          </el-empty>
          
          <el-table v-else :data="registeredList" v-loading="registeredLoading" style="width: 100%">
            <el-table-column prop="activityId" label="活动ID" width="80" />
            <el-table-column prop="activityTitle" label="活动标题" min-width="200" />
            <el-table-column prop="status" label="报名状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getRegistrationStatusType(row.status)">
                  {{ getRegistrationStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="registrationTime" label="报名时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.registrationTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button type="info" link @click="goToDetail(row.activityId)">查看活动</el-button>
                <el-button type="danger" link @click="handleCancelRegistration(row)" v-if="row.status === 'PENDING'">
                  取消报名
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination" v-if="registeredTotal > 0">
            <el-pagination
              v-model:current-page="registeredPageNum"
              v-model:page-size="registeredPageSize"
              :total="registeredTotal"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadRegisteredActivities"
              @current-change="loadRegisteredActivities"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getMyActivities, deleteActivity } from '@/api/activity'
import { getMyRegistrations, cancelRegistration } from '@/api/registration'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

// 当前Tab
const activeTab = ref('created')

// 我创建的活动
const createdLoading = ref(false)
const createdList = ref([])
const createdTotal = ref(0)
const createdPageNum = ref(1)
const createdPageSize = ref(10)

// 我报名的活动
const registeredLoading = ref(false)
const registeredList = ref([])
const registeredTotal = ref(0)
const registeredPageNum = ref(1)
const registeredPageSize = ref(10)

onMounted(() => {
  loadCreatedActivities()
})

const handleTabChange = (tab) => {
  if (tab === 'created') {
    loadCreatedActivities()
  } else {
    loadRegisteredActivities()
  }
}

// 加载我创建的活动
const loadCreatedActivities = async () => {
  createdLoading.value = true
  try {
    const result = await getMyActivities({
      pageNum: createdPageNum.value,
      pageSize: createdPageSize.value
    })
    createdList.value = result.records || []
    createdTotal.value = result.total || 0
  } catch (error) {
    console.error('加载我的活动失败:', error)
  } finally {
    createdLoading.value = false
  }
}

// 加载我报名的活动
const loadRegisteredActivities = async () => {
  registeredLoading.value = true
  try {
    const result = await getMyRegistrations({
      pageNum: registeredPageNum.value,
      pageSize: registeredPageSize.value
    })
    registeredList.value = result.records || []
    registeredTotal.value = result.total || 0
  } catch (error) {
    console.error('加载报名列表失败:', error)
  } finally {
    registeredLoading.value = false
  }
}

const goToCreate = () => {
  router.push('/apply-activity')
}

const goToEdit = (id) => {
  router.push(`/admin/activities/edit/${id}`)
}

const goToDetail = (id) => {
  window.open(`/activities/${id}`, '_blank')
}

const goToActivities = () => {
  router.push('/activities')
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除活动"${row.title}"吗？`, '提示', {
      type: 'warning'
    })
    
    await deleteActivity(row.id)
    ElMessage.success('删除成功')
    loadCreatedActivities()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleCancelRegistration = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', {
      type: 'warning'
    })
    
    await cancelRegistration(row.id)
    ElMessage.success('取消成功')
    loadRegisteredActivities()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消报名失败:', error)
    }
  }
}

// 审核状态文本
const getAuditStatusText = (auditStatus) => {
  const statusMap = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝'
  }
  return statusMap[auditStatus] || auditStatus
}

const getAuditStatusType = (auditStatus) => {
  const typeMap = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return typeMap[auditStatus] || ''
}

// 报名状态文本
const getRegistrationStatusText = (status) => {
  const statusMap = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const getRegistrationStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'CANCELLED': 'info'
  }
  return typeMap[status] || 'info'
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}
</script>

<style scoped lang="scss">
.my-activities {
  padding: 20px;
  
  .activity-card {
    max-width: 1200px;
    margin: 0 auto;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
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
