<template>
  <div class="activity-approvals">
    <!-- 操作栏 -->
    <div class="action-bar">
      <h2 class="page-title">活动审批</h2>
    </div>
    
    <!-- 活动列表 -->
    <div class="table-container card">
      <el-table :data="activityList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="活动标题" min-width="200" />
        <el-table-column prop="creatorId" label="申请人ID" width="100" />
        <el-table-column prop="location" label="活动地点" width="150" show-overflow-tooltip />
        <el-table-column prop="startTime" label="活动时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="maxParticipants" label="人数限制" width="100" />,
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="info" link @click="viewDetail(row)">查看详情</el-button>
            <el-button type="success" link @click="handleApprove(row, true)">通过</el-button>
            <el-button type="danger" link @click="handleApprove(row, false)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="searchForm.pageNum"
          v-model:page-size="searchForm.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadPendingActivities"
          @current-change="loadPendingActivities"
        />
      </div>
    </div>
    
    <!-- 审批对话框 -->
    <el-dialog
      v-model="approvalDialog"
      title="审批活动"
      width="500px"
    >
      <el-form label-width="80px">
        <el-form-item label="活动标题">
          <span>{{ approvalForm.title }}</span>
        </el-form-item>
        <el-form-item label="审批结果">
          <el-tag :type="approvalForm.approved ? 'success' : 'danger'">
            {{ approvalForm.approved ? '通过' : '拒绝' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input
            v-model="approvalForm.reason"
            type="textarea"
            :rows="4"
            :placeholder="approvalForm.approved ? '审批意见（可选）' : '请输入拒绝理由'"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="approvalDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmApproval">确认</el-button>
      </template>
    </el-dialog>
    
    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialog"
      title="活动详情"
      width="600px"
    >
      <el-descriptions :column="1" border v-if="currentActivity">
        <el-descriptions-item label="活动标题">{{ currentActivity.title }}</el-descriptions-item>
        <el-descriptions-item label="活动地点">{{ currentActivity.location }}</el-descriptions-item>
        <el-descriptions-item label="活动时间">
          {{ formatDate(currentActivity.startTime) }} 至 {{ formatDate(currentActivity.endTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="报名时间">
          {{ formatDate(currentActivity.registrationStart) }} 至 {{ formatDate(currentActivity.registrationEnd) }}
        </el-descriptions-item>
        <el-descriptions-item label="人数限制">{{ currentActivity.maxParticipants }}</el-descriptions-item>
        <el-descriptions-item label="活动费用">
          {{ currentActivity.fee > 0 ? `￥${currentActivity.fee}` : '免费' }}
        </el-descriptions-item>
        <el-descriptions-item label="需要审核">
          {{ currentActivity.needAudit ? '是' : '否' }}
        </el-descriptions-item>
        <el-descriptions-item label="活动详情">
          <div v-html="currentActivity.content" style="max-height: 200px; overflow-y: auto;"></div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPendingActivities, approveActivity } from '@/api/activity'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const activityList = ref([])
const total = ref(0)
const approvalDialog = ref(false)
const detailDialog = ref(false)
const currentActivity = ref(null)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10
})

const approvalForm = reactive({
  id: null,
  title: '',
  approved: true,
  reason: ''
})

onMounted(() => {
  loadPendingActivities()
})

const loadPendingActivities = async () => {
  loading.value = true
  try {
    const result = await getPendingActivities(searchForm)
    activityList.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载待审批活动失败:', error)
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  currentActivity.value = row
  detailDialog.value = true
}

const handleApprove = (row, approved) => {
  approvalForm.id = row.id
  approvalForm.title = row.title
  approvalForm.approved = approved
  approvalForm.reason = ''
  approvalDialog.value = true
}

const confirmApproval = async () => {
  try {
    await approveActivity(approvalForm.id, approvalForm.approved, approvalForm.reason)
    ElMessage.success('审批成功')
    approvalDialog.value = false
    loadPendingActivities()
  } catch (error) {
    console.error('审批失败:', error)
  }
}

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}
</script>

<style scoped lang="scss">
.activity-approvals {
  .action-bar {
    margin-bottom: 20px;
  }
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
  }
  
  .table-container {
    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
