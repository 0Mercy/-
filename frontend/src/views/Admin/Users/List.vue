<template>
  <div class="admin-users">
    <!-- 操作栏 -->
    <div class="action-bar">
      <h2 class="page-title">用户管理</h2>
    </div>
    
    <!-- 搜索筛选 -->
    <div class="filter-bar card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索用户名/姓名/手机" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.roleId" placeholder="选择角色" clearable style="width: 150px">
            <el-option label="全部" :value="null" />
            <el-option label="系统管理员" :value="1" />
            <el-option label="活动组织者" :value="2" />
            <el-option label="普通用户" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 用户列表 -->
    <div class="table-container card">
      <el-table :data="userList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="roleId" label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.roleId)">
              {{ getRoleName(row.roleId) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link
              @click="handleStatusChange(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button type="info" link @click="handleRoleChange(row)">角色</el-button>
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
          @size-change="loadUserList"
          @current-change="loadUserList"
        />
      </div>
    </div>
    
    <!-- 编辑用户对话框 -->
    <el-dialog
      v-model="editDialog"
      title="编辑用户"
      width="500px"
    >
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmEdit">确认</el-button>
      </template>
    </el-dialog>
    
    <!-- 分配角色对话框 -->
    <el-dialog
      v-model="roleDialog"
      title="分配角色"
      width="400px"
    >
      <el-form label-width="80px">
        <el-form-item label="用户">
          <span>{{ roleForm.username }}</span>
        </el-form-item>
        <el-form-item label="选择角色">
          <el-select v-model="roleForm.roleId" style="width: 100%">
            <el-option label="系统管理员" :value="1" />
            <el-option label="活动组织者" :value="2" />
            <el-option label="普通用户" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="roleDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmRoleChange">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList, updateUser, updateUserStatus, assignRole } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const userList = ref([])
const total = ref(0)
const editDialog = ref(false)
const roleDialog = ref(false)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  roleId: null
})

const editForm = reactive({
  id: null,
  username: '',
  realName: '',
  phone: '',
  email: ''
})

const roleForm = reactive({
  id: null,
  username: '',
  roleId: null
})

onMounted(() => {
  loadUserList()
})

const loadUserList = async () => {
  loading.value = true
  try {
    const result = await getUserList(searchForm)
    userList.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.pageNum = 1
  loadUserList()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.roleId = null
  handleSearch()
}

const handleEdit = (row) => {
  editForm.id = row.id
  editForm.username = row.username
  editForm.realName = row.realName
  editForm.phone = row.phone
  editForm.email = row.email
  editDialog.value = true
}

const confirmEdit = async () => {
  try {
    await updateUser(editForm.id, editForm)
    ElMessage.success('更新成功')
    editDialog.value = false
    loadUserList()
  } catch (error) {
    console.error('更新失败:', error)
  }
}

const handleStatusChange = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  
  try {
    await ElMessageBox.confirm(`确定要${action}该用户吗？`, '提示', {
      type: 'warning'
    })
    
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(`${action}成功`)
    loadUserList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('状态更新失败:', error)
    }
  }
}

const handleRoleChange = (row) => {
  roleForm.id = row.id
  roleForm.username = row.username
  roleForm.roleId = row.roleId
  roleDialog.value = true
}

const confirmRoleChange = async () => {
  try {
    await assignRole(roleForm.id, roleForm.roleId)
    ElMessage.success('角色分配成功')
    roleDialog.value = false
    loadUserList()
  } catch (error) {
    console.error('角色分配失败:', error)
  }
}

const getRoleName = (roleId) => {
  const roleMap = {
    1: '系统管理员',
    2: '活动组织者',
    3: '普通用户'
  }
  return roleMap[roleId] || '未知'
}

const getRoleType = (roleId) => {
  const typeMap = {
    1: 'danger',
    2: 'warning',
    3: ''
  }
  return typeMap[roleId] || ''
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}
</script>

<style scoped lang="scss">
.admin-users {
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
