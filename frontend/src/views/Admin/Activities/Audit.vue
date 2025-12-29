<template>
  <div class="audit-page">
    <div class="page-header">
      <h2 class="page-title">活动审核</h2>
    </div>

    <div class="audit-content">
      <el-table :data="activityList" v-loading="loading" stripe>
        <el-table-column prop="title" label="活动标题" min-width="200" />
        <el-table-column prop="creatorName" label="创建人" width="120" />
        <el-table-column prop="location" label="活动地点" width="150" />
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleApprove(row)">
              通过
            </el-button>
            <el-button type="danger" size="small" @click="handleReject(row)">
              拒绝
            </el-button>
            <el-button type="info" size="small" @click="viewDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadActivities"
        />
      </div>
    </div>

    <!-- 审核对话框 -->
    <el-dialog
      v-model="auditDialog"
      :title="auditType === 'APPROVED' ? '通过审核' : '拒绝审核'"
      width="500px"
    >
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="活动名称">
          <span>{{ currentActivity?.title }}</span>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input
            v-model="auditForm.auditRemark"
            type="textarea"
            :rows="4"
            :placeholder="auditType === 'APPROVED' ? '审核意见（可选）' : '请填写拒绝原因'"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="auditDialog = false">取消</el-button>
        <el-button
          :type="auditType === 'APPROVED' ? 'success' : 'danger'"
          @click="confirmAudit"
          :loading="auditing"
        >
          确认{{ auditType === 'APPROVED' ? '通过' : '拒绝' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPendingActivities, auditActivity } from '@/api/activity'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const activityList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const auditDialog = ref(false)
const auditType = ref('') // APPROVED 或 REJECTED
const currentActivity = ref(null)
const auditing = ref(false)

const auditForm = reactive({
  auditRemark: ''
})

onMounted(() => {
  loadActivities()
})

const loadActivities = async () => {
  loading.value = true
  try {
    const result = await getPendingActivities({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    activityList.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载待审核活动失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const formatDateTime = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const handleApprove = (activity) => {
  auditType.value = 'APPROVED'
  currentActivity.value = activity
  auditForm.auditRemark = ''
  auditDialog.value = true
}

const handleReject = (activity) => {
  auditType.value = 'REJECTED'
  currentActivity.value = activity
  auditForm.auditRemark = ''
  auditDialog.value = true
}

const confirmAudit = async () => {
  if (auditType.value === 'REJECTED' && !auditForm.auditRemark.trim()) {
    ElMessage.warning('请填写拒绝原因')
    return
  }

  auditing.value = true
  try {
    await auditActivity(
      currentActivity.value.id,
      auditType.value,
      auditForm.auditRemark
    )
    ElMessage.success('审核成功')
    auditDialog.value = false
    loadActivities()
  } catch (error) {
    console.error('审核失败:', error)
  } finally {
    auditing.value = false
  }
}

const viewDetail = (activity) => {
  router.push(`/activities/${activity.id}`)
}
</script>

<style scoped lang="scss">
.audit-page {
  .page-header {
    margin-bottom: 20px;
  }

  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.audit-content {
  background: white;
  border-radius: 8px;
  padding: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
