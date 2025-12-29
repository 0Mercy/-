<template>
  <div class="settings-page">
    <div class="page-header">
      <h2 class="page-title">个人设置</h2>
    </div>
    
    <div class="settings-content card">
      <el-form :model="profileForm" :rules="rules" ref="formRef" label-width="100px">
        <!-- 头像上传 -->
        <el-form-item label="头像">
          <div class="avatar-upload">
            <el-avatar :size="100" :src="profileForm.avatar || defaultAvatar">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="upload-tip">
              <el-input 
                v-model="profileForm.avatar" 
                placeholder="请输入头像URL"
                style="margin-top: 10px; max-width: 400px;"
              >
                <template #append>
                  <el-button @click="useDefaultAvatar">使用默认</el-button>
                </template>
              </el-input>
              <div class="tip-text">暂不支持上传，请输入图片URL地址</div>
            </div>
          </div>
        </el-form-item>
        
        <!-- 昵称 -->
        <el-form-item label="昵称" prop="nickname">
          <el-input 
            v-model="profileForm.nickname" 
            placeholder="设置昵称后将优先显示昵称"
            maxlength="50"
            show-word-limit
            style="max-width: 400px;"
          />
        </el-form-item>
        
        <!-- 真实姓名 -->
        <el-form-item label="真实姓名" prop="realName">
          <el-input 
            v-model="profileForm.realName" 
            placeholder="请输入真实姓名"
            maxlength="50"
            style="max-width: 400px;"
          />
        </el-form-item>
        
        <!-- 性别 -->
        <el-form-item label="性别">
          <el-radio-group v-model="profileForm.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="0">女</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <!-- 年龄 -->
        <el-form-item label="年龄">
          <el-input-number 
            v-model="profileForm.age" 
            :min="1" 
            :max="150"
          />
        </el-form-item>
        
        <!-- 手机号 -->
        <el-form-item label="手机号" prop="phone">
          <el-input 
            v-model="profileForm.phone" 
            placeholder="请输入手机号"
            maxlength="11"
            style="max-width: 400px;"
          />
        </el-form-item>
        
        <!-- 邮箱 -->
        <el-form-item label="邮箱" prop="email">
          <el-input 
            v-model="profileForm.email" 
            placeholder="请输入邮箱"
            style="max-width: 400px;"
          />
        </el-form-item>
        
        <!-- 提交按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            保存修改
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { updateProfile } from '@/api/review'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'

const userStore = useUserStore()
const formRef = ref(null)
const submitting = ref(false)

const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const profileForm = reactive({
  realName: '',
  nickname: '',
  phone: '',
  email: '',
  avatar: '',
  gender: null,
  age: null
})

const rules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

onMounted(() => {
  loadUserInfo()
})

const loadUserInfo = () => {
  const userInfo = userStore.userInfo
  profileForm.realName = userInfo.realName || ''
  profileForm.nickname = userInfo.nickname || ''
  profileForm.phone = userInfo.phone || ''
  profileForm.email = userInfo.email || ''
  profileForm.avatar = userInfo.avatar || ''
  profileForm.gender = userInfo.gender
  profileForm.age = userInfo.age
}

const useDefaultAvatar = () => {
  profileForm.avatar = defaultAvatar
}

const handleSubmit = async () => {
  await formRef.value.validate()
  
  submitting.value = true
  try {
    await updateProfile(profileForm)
    
    // 更新本地用户信息
    userStore.setUserInfo({
      ...userStore.userInfo,
      ...profileForm
    })
    
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  loadUserInfo()
}
</script>

<style scoped lang="scss">
.settings-page {
  .page-header {
    margin-bottom: 30px;
  }
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.settings-content {
  max-width: 800px;
}

.avatar-upload {
  display: flex;
  align-items: flex-start;
  gap: 20px;
  
  .upload-tip {
    flex: 1;
    
    .tip-text {
      margin-top: 8px;
      font-size: 12px;
      color: var(--text-secondary);
    }
  }
}
</style>
