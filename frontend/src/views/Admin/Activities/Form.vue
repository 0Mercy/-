<template>
  <div class="create-activity">
    <div class="page-header">
      <h2 class="page-title">
        {{ isAdmin ? (isEdit ? '编辑活动' : '创建活动') : (isEdit ? '编辑活动申请' : '申请创建活动') }}
      </h2>
      <el-button @click="goBack">返回列表</el-button>
    </div>
    
    <div class="form-container card">
      <el-form
        ref="formRef"
        :model="activityForm"
        :rules="rules"
        label-width="120px"
        size="large"
      >
        <el-divider content-position="left">基本信息</el-divider>
        
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="activityForm.title" placeholder="请输入活动标题" />
        </el-form-item>
        
        <el-form-item label="活动分类" prop="categoryId">
          <el-select v-model="activityForm.categoryId" placeholder="请选择分类">
            <el-option label="文艺演出" :value="1" />
            <el-option label="体育运动" :value="2" />
            <el-option label="知识讲座" :value="3" />
            <el-option label="手工制作" :value="4" />
            <el-option label="志愿服务" :value="5" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="activityForm.location" placeholder="请输入活动地点" />
        </el-form-item>
        
        <el-form-item label="活动详情" prop="content">
          <el-input
            v-model="activityForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入活动详情说明"
          />
        </el-form-item>
        
        <el-divider content-position="left">时间设置</el-divider>
        
        <el-form-item label="活动时间" prop="activityTime">
          <el-date-picker
            v-model="activityTime"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        
        <el-form-item label="报名时间" prop="registrationTime">
          <el-date-picker
            v-model="registrationTime"
            type="datetimerange"
            range-separator="至"
            start-placeholder="报名开始"
            end-placeholder="报名结束"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        
        <el-divider content-position="left">报名设置</el-divider>
        
        <el-form-item label="人数限制" prop="maxParticipants">
          <el-input-number v-model="activityForm.maxParticipants" :min="1" :max="10000" />
        </el-form-item>
        
        <el-form-item label="活动费用" prop="fee">
          <el-input-number v-model="activityForm.fee" :min="0" :precision="2" />
          <span style="margin-left: 10px; color: var(--text-secondary)">元（0为免费）</span>
        </el-form-item>
        
        <el-form-item label="报名需审核">
          <el-switch v-model="activityForm.needAudit" :active-value="1" :inactive-value="0" />
          <span style="margin-left: 10px; color: var(--text-secondary)">开启后，报名需要您审核通过</span>
        </el-form-item>
        
        <!-- 管理员专属设置 -->
        <template v-if="isAdmin">
          <el-divider content-position="left">管理员设置</el-divider>
          
          <el-form-item label="活动状态" prop="status">
            <el-radio-group v-model="activityForm.status">
              <el-radio label="DRAFT">草稿</el-radio>
              <el-radio label="PUBLISHED">发布</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item label="置顶">
            <el-switch v-model="activityForm.isTop" :active-value="1" :inactive-value="0" />
          </el-form-item>
          
          <el-form-item label="推荐">
            <el-switch v-model="activityForm.isRecommend" :active-value="1" :inactive-value="0" />
          </el-form-item>
          
          <el-form-item label="标签">
            <el-input v-model="activityForm.tags" placeholder="多个标签用逗号分隔" />
          </el-form-item>
        </template>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isAdmin ? (isEdit ? '保存修改' : '创建活动') : '提交申请' }}
          </el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createActivity, updateActivity, getActivityDetail } from '@/api/activity'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const submitting = ref(false)
const activityTime = ref([])
const registrationTime = ref([])

const isEdit = computed(() => !!route.params.id)

const activityForm = reactive({
  title: '',
  categoryId: null,
  location: '',
  content: '',
  startTime: '',
  endTime: '',
  registrationStart: '',
  registrationEnd: '',
  maxParticipants: 100,
  fee: 0,
  needAudit: 0,
  status: 'PUBLISHED', // status字段后端会强制改为DRAFT，审核通过后改为PUBLISHED
  isTop: 0,
  isRecommend: 0,
  tags: ''
})

// 是否是管理员
const isAdmin = computed(() => userStore.userInfo.roleId !== 3)

const rules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择活动分类', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  content: [{ required: true, message: '请输入活动详情', trigger: 'blur' }],
  maxParticipants: [{ required: true, message: '请设置人数限制', trigger: 'blur' }]
}

onMounted(() => {
  if (isEdit.value) {
    loadActivityDetail()
  }
})

const loadActivityDetail = async () => {
  try {
    const data = await getActivityDetail(route.params.id)
    Object.assign(activityForm, data)
    activityTime.value = [data.startTime, data.endTime]
    registrationTime.value = [data.registrationStart, data.registrationEnd]
  } catch (error) {
    console.error('加载活动详情失败:', error)
    ElMessage.error('加载活动详情失败')
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  
  // 处理时间
  if (activityTime.value && activityTime.value.length === 2) {
    activityForm.startTime = activityTime.value[0]
    activityForm.endTime = activityTime.value[1]
  }
  if (registrationTime.value && registrationTime.value.length === 2) {
    activityForm.registrationStart = registrationTime.value[0]
    activityForm.registrationEnd = registrationTime.value[1]
  }
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateActivity(route.params.id, activityForm)
      ElMessage.success('修改成功')
    } else {
      await createActivity(activityForm)
      ElMessage.success('创建成功')
    }
    goBack()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  // 根据用户角色判断跳转
  if (isAdmin.value) {
    router.push('/admin/activities')
  } else {
    router.push('/user/my-activities')
  }
}
</script>

<style scoped lang="scss">
.create-activity {
  .page-header {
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
  
  .form-container {
    max-width: 800px;
    
    .el-divider {
      margin: 30px 0 20px;
      
      :deep(.el-divider__text) {
        font-size: 16px;
        font-weight: 500;
        color: var(--primary-color);
      }
    }
    
    .el-form-item {
      margin-bottom: 22px;
    }
  }
}
</style>
