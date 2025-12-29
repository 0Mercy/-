<template>
  <div class="page-container">
    <div class="activity-detail card" v-loading="loading">
      <div class="detail-header">
        <h1 class="detail-title">{{ activity.title }}</h1>
        <div class="detail-tags">
          <el-tag type="warning" v-if="activity.isTop">置顶</el-tag>
          <el-tag type="success" v-if="activity.isRecommend">推荐</el-tag>
          <el-tag>{{ getStatusText(activity.status) }}</el-tag>
        </div>
      </div>
      
      <div class="detail-cover" v-if="activity.coverImage">
        <el-image :src="activity.coverImage" fit="cover" />
      </div>
      
      <div class="detail-info">
        <div class="info-item">
          <span class="info-label">活动时间：</span>
          <span class="info-value">{{ formatDateTime(activity.startTime) }} 至 {{ formatDateTime(activity.endTime) }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">活动地点：</span>
          <span class="info-value">{{ activity.location }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">报名时间：</span>
          <span class="info-value">{{ formatDateTime(activity.registrationStart) }} 至 {{ formatDateTime(activity.registrationEnd) }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">参与人数：</span>
          <span class="info-value">限{{ activity.maxParticipants }}人</span>
        </div>
        <div class="info-item">
          <span class="info-label">活动负责人：</span>
          <span class="info-value">{{ activity.creatorName || '未知' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">活动费用：</span>
          <span class="info-value highlight">{{ activity.fee > 0 ? `￥${activity.fee}` : '免费' }}</span>
        </div>
      </div>
      
      <div class="detail-content">
        <h3 class="content-title">活动详情</h3>
        <div class="content-text" v-html="activity.content"></div>
      </div>
      
      <div class="detail-actions">
        <el-button type="primary" size="large" @click="handleRegister" :loading="registering">
          立即报名
        </el-button>
        <el-button size="large" @click="goBack">
          返回
        </el-button>
      </div>
    </div>
    
    <!-- 活动评价区 -->
    <div class="reviews-section card" v-if="activity.id">
      <div class="section-header">
        <h3 class="section-title">活动评价</h3>
        <div class="rating-summary">
          <el-rate v-model="averageRating" disabled show-score text-color="#ff9900" />
          <span class="review-count">({{ reviewTotal }}条评价)</span>
        </div>
      </div>
      
      <el-button type="primary" @click="showReviewDialog" v-if="userStore.isLogin">
        我要评价
      </el-button>
      
      <div class="reviews-list" v-loading="reviewsLoading">
        <el-empty v-if="!reviewsLoading && reviewList.length === 0" description="暂无评价"></el-empty>
        
        <div class="review-item" v-for="review in reviewList" :key="review.id">
          <div class="review-header">
            <div class="user-info">
              <el-avatar :size="40" :src="review.userAvatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="user-details">
                <span class="user-name">{{ review.userName }}</span>
                <span class="review-time">{{ formatDateTime(review.createTime) }}</span>
              </div>
            </div>
            <el-rate v-model="review.rating" disabled />
          </div>
          <div class="review-content">{{ review.content }}</div>
        </div>
        
        <!-- 评价分页 -->
        <div class="pagination" v-if="reviewTotal > 0">
          <el-pagination
            v-model:current-page="reviewPageNum"
            v-model:page-size="reviewPageSize"
            :total="reviewTotal"
            layout="prev, pager, next"
            @current-change="loadReviews"
          />
        </div>
      </div>
    </div>
    
    <!-- 报名对话框 -->
    <el-dialog
      v-model="registerDialog"
      title="活动报名"
      width="500px"
    >
      <el-form :model="registerForm" label-width="100px">
        <el-form-item label="报名信息">
          <el-input
            v-model="registerForm.registrationInfo"
            type="textarea"
            :rows="4"
            placeholder="请填写您的报名信息（可选）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="registerDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmRegister" :loading="registering">
          确认报名
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 评价对话框 -->
    <el-dialog
      v-model="reviewDialog"
      title="评价活动"
      width="500px"
    >
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" show-text />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="5"
            placeholder="分享您的活动体验..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="reviewDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmReview" :loading="reviewSubmitting">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getActivityDetail } from '@/api/activity'
import { registerActivity } from '@/api/registration'
import { getActivityReviews, submitReview, getAverageRating } from '@/api/review'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { User } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const activity = ref({})
const registerDialog = ref(false)
const registering = ref(false)

// 评价相关
const reviewsLoading = ref(false)
const reviewList = ref([])
const reviewTotal = ref(0)
const reviewPageNum = ref(1)
const reviewPageSize = ref(5)
const averageRating = ref(0)
const reviewDialog = ref(false)
const reviewSubmitting = ref(false)

const registerForm = reactive({
  activityId: null,
  registrationInfo: ''
})

const reviewForm = reactive({
  activityId: null,
  rating: 5,
  content: ''
})

onMounted(() => {
  loadActivityDetail()
  loadReviews()
  loadAverageRating()
})

const loadActivityDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    activity.value = await getActivityDetail(id)
    registerForm.activityId = activity.value.id
    reviewForm.activityId = activity.value.id
  } catch (error) {
    console.error('加载活动详情失败:', error)
  } finally {
    loading.value = false
  }
}

const loadReviews = async () => {
  reviewsLoading.value = true
  try {
    const id = route.params.id
    const result = await getActivityReviews(id, {
      pageNum: reviewPageNum.value,
      pageSize: reviewPageSize.value
    })
    // 处理MyBatis-Plus的分页返回数据
    if (result && typeof result === 'object') {
      reviewList.value = result.records || []
      reviewTotal.value = result.total || 0
    } else {
      reviewList.value = []
      reviewTotal.value = 0
    }
  } catch (error) {
    console.error('加载评价失败:', error)
  } finally {
    reviewsLoading.value = false
  }
}

const loadAverageRating = async () => {
  try {
    const id = route.params.id
    const rating = await getAverageRating(id)
    averageRating.value = rating || 0
  } catch (error) {
    console.error('加载评分失败:', error)
  }
}

const showReviewDialog = () => {
  reviewDialog.value = true
  reviewForm.rating = 5
  reviewForm.content = ''
}

const confirmReview = async () => {
  if (!reviewForm.content.trim()) {
    ElMessage.warning('请填写评价内容')
    return
  }
  
  reviewSubmitting.value = true
  try {
    await submitReview(reviewForm)
    ElMessage.success('评价成功')
    reviewDialog.value = false
    loadReviews()
    loadAverageRating()
  } catch (error) {
    console.error('评价失败:', error)
  } finally {
    reviewSubmitting.value = false
  }
}

const formatDateTime = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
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

const handleRegister = () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  registerDialog.value = true
}

const confirmRegister = async () => {
  registering.value = true
  try {
    await registerActivity(registerForm)
    ElMessage.success('报名成功！')
    registerDialog.value = false
    registerForm.registrationInfo = ''
  } catch (error) {
    console.error('报名失败:', error)
  } finally {
    registering.value = false
  }
}

const goBack = () => {
  router.back()
}
</script>

<style scoped lang="scss">
.activity-detail {
  max-width: 900px;
  margin: 0 auto;
}

.detail-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid var(--divider-color);
}

.detail-title {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 15px;
}

.detail-tags {
  display: flex;
  gap: 10px;
}

.detail-cover {
  margin-bottom: 30px;
  border-radius: var(--radius-md);
  overflow: hidden;
  
  .el-image {
    width: 100%;
    max-height: 400px;
  }
}

.detail-info {
  background: var(--white-gray);
  padding: 20px;
  border-radius: var(--radius-md);
  margin-bottom: 30px;
}

.info-item {
  display: flex;
  margin-bottom: 12px;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.info-label {
  font-weight: 500;
  color: var(--text-secondary);
  min-width: 100px;
}

.info-value {
  color: var(--text-primary);
  
  &.highlight {
    color: var(--primary-color);
    font-weight: 600;
    font-size: 18px;
  }
}

.detail-content {
  margin-bottom: 40px;
}

.content-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid var(--primary-color);
}

.content-text {
  line-height: 1.8;
  color: var(--text-primary);
  font-size: 16px;
}

.detail-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
}

.reviews-section {
  max-width: 900px;
  margin: 30px auto 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid var(--primary-color);
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.rating-summary {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-count {
  color: var(--text-secondary);
  font-size: 14px;
}

.reviews-list {
  margin-top: 20px;
}

.review-item {
  padding: 20px 0;
  border-bottom: 1px solid var(--divider-color);
  
  &:last-child {
    border-bottom: none;
  }
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-weight: 500;
  color: var(--text-primary);
}

.review-time {
  font-size: 12px;
  color: var(--text-secondary);
}

.review-content {
  color: var(--text-primary);
  line-height: 1.6;
  padding-left: 52px;
}
</style>
