<template>
  <div class="admin-registrations">
    <!-- 操作栏 -->
    <div class="action-bar">
      <h2 class="page-title">报名管理</h2>
    </div>
    
    <!-- 搜索筛选 -->
    <div class="filter-bar card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="活动ID">
          <el-input v-model="searchForm.activityId" placeholder="请输入活动ID" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 150px">
            <el-option label="全部" :value="null" />
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 报名列表 -->
    <div class="table-container card">
      <el-table :data="registrationList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="activityId" label="活动ID" width="100" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="registrationInfo" label="报名信息" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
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
        <el-table-column prop="auditTime" label="审核时间" width="180">
          <template #default="{ row }">
            {{ row.auditTime ? formatDate(row.auditTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button type="success" link @click="handleAudit(row, 'APPROVED')">通过</el-button>
              <el-button type="danger" link @click="handleAudit(row, 'REJECTED')">拒绝</el-button>
            </template>
            <el-button type="info" link @click="viewDetail(row)">详情</el-button>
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
          @size-change="loadRegistrationList"
          @current-change="loadRegistrationList"
        />
      </div>
    </div>
    
    <!-- 审核对话框 -->
    <el-dialog
      v-model="auditDialog"
      title="审核报名"
      width="400px"
    >
      <el-form label-width="80px">
        <el-form-item label="审核结果">
          <el-tag :type="auditForm.status === 'APPROVED' ? 'success' : 'danger'">
            {{ auditForm.status === 'APPROVED' ? '通过' : '拒绝' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="审核理由">
          <el-input
            v-model="auditForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入审核理由（可选）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="auditDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmAudit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getActivityRegistrations, auditRegistration } from '@/api/registration'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const registrationList = ref([])
const total = ref(0)
const auditDialog = ref(false)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  activityId: '',
  status: null
})

const auditForm = reactive({
  id: null,
  status: '',
  reason: ''
})

onMounted(() => {
  loadRegistrationList()
})

const loadRegistrationList = async () => {
  loading.value = true
  try {
    // 如果没有指定活动ID，这里需要调用获取所有报名的接口
    // 暂时使用活动报名列表接口
    const activityId = searchForm.activityId || 1 // 默认活动ID
    const result = await getActivityRegistrations(activityId, {
      pageNum: searchForm.pageNum,
      pageSize: searchForm.pageSize,
      status: searchForm.status
    })
    registrationList.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载报名列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.pageNum = 1
  loadRegistrationList()
}

const handleReset = () => {
  searchForm.activityId = ''
  searchForm.status = null
  handleSearch()
}

const handleAudit = (row, status) => {
  auditForm.id = row.id
  auditForm.status = status
  auditForm.reason = ''
  auditDialog.value = true
}

const confirmAudit = async () => {
  try {
    await auditRegistration(auditForm.id, {
      status: auditForm.status,
      reason: auditForm.reason
    })
    ElMessage.success('审核成功')
    auditDialog.value = false
    loadRegistrationList()
  } catch (error) {
    console.error('审核失败:', error)
  }
}

const viewDetail = (row) => {
  ElMessage.info(`报名详情：ID ${row.id}`)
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
.admin-registrations {
  .action-bar {
    margin-bottom: 20px;
  }
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
  }
  
  .filter-bar {
    margin-bottom: 20px;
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
