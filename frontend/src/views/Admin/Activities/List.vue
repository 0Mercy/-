<template>
  <div class="admin-activities">
    <!-- 操作栏 -->
    <div class="action-bar">
      <h2 class="page-title">活动管理</h2>
      <el-button type="primary" @click="goToCreate">
        <el-icon><Plus /></el-icon>
        创建活动
      </el-button>
    </div>
    
    <!-- 搜索筛选 -->
    <div class="filter-bar card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索活动名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="选择分类" clearable style="width: 150px">
            <el-option label="全部" :value="null" />
            <el-option label="文艺演出" :value="1" />
            <el-option label="体育运动" :value="2" />
            <el-option label="知识讲座" :value="3" />
            <el-option label="手工制作" :value="4" />
            <el-option label="志愿服务" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 150px">
            <el-option label="全部" :value="null" />
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="进行中" value="ONGOING" />
            <el-option label="已结束" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 活动列表 -->
    <div class="table-container card">
      <el-table :data="activityList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="活动标题" min-width="200" />
        <el-table-column prop="categoryId" label="分类" width="120">
          <template #default="{ row }">
            {{ getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maxParticipants" label="人数限制" width="100" />
        <el-table-column prop="fee" label="费用" width="100">
          <template #default="{ row }">
            {{ row.fee > 0 ? `￥${row.fee}` : '免费' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="goToEdit(row.id)">编辑</el-button>
            <el-button type="info" link @click="goToDetail(row.id)">查看</el-button>
            <el-dropdown @command="(cmd) => handleStatusChange(row, cmd)">
              <el-button type="warning" link>
                状态 <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="DRAFT">草稿</el-dropdown-item>
                  <el-dropdown-item command="PUBLISHED">发布</el-dropdown-item>
                  <el-dropdown-item command="ONGOING">进行中</el-dropdown-item>
                  <el-dropdown-item command="COMPLETED">已结束</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
          @size-change="loadActivityList"
          @current-change="loadActivityList"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getActivityList, deleteActivity, updateActivity } from '@/api/activity'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const activityList = ref([])
const total = ref(0)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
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
    const result = await getActivityList(searchForm)
    activityList.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载活动列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.pageNum = 1
  loadActivityList()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.categoryId = null
  searchForm.status = null
  handleSearch()
}

const goToCreate = () => {
  router.push('/admin/activities/create')
}

const goToEdit = (id) => {
  router.push(`/admin/activities/edit/${id}`)
}

const goToDetail = (id) => {
  window.open(`/activities/${id}`, '_blank')
}

const handleStatusChange = async (row, status) => {
  try {
    await updateActivity(row.id, { ...row, status })
    ElMessage.success('状态更新成功')
    loadActivityList()
  } catch (error) {
    console.error('状态更新失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除活动"${row.title}"吗？`, '提示', {
      type: 'warning'
    })
    
    await deleteActivity(row.id)
    ElMessage.success('删除成功')
    loadActivityList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const getCategoryName = (id) => {
  const categories = {
    1: '文艺演出',
    2: '体育运动',
    3: '知识讲座',
    4: '手工制作',
    5: '志愿服务'
  }
  return categories[id] || '未知'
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

const getStatusType = (status) => {
  const typeMap = {
    'DRAFT': 'info',
    'PUBLISHED': 'success',
    'ONGOING': 'warning',
    'COMPLETED': '',
    'CANCELLED': 'danger'
  }
  return typeMap[status] || ''
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}
</script>

<style scoped lang="scss">
.admin-activities {
  .action-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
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
