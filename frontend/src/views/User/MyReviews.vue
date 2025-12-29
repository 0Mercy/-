<template>
  <div class="my-reviews-page">
    <div class="page-header">
      <h2 class="page-title">我的评价</h2>
    </div>
    
    <div class="reviews-list" v-loading="loading">
      <el-empty v-if="!loading && reviewList.length === 0" description="您还没有评价任何活动">
        <el-button type="primary" @click="goToActivities">去看看活动</el-button>
      </el-empty>
      
      <div v-else class="review-cards">
        <div class="review-card card" v-for="review in reviewList" :key="review.id">
          <div class="card-header">
            <div class="rating-info">
              <el-rate v-model="review.rating" disabled />
              <span class="review-time">{{ formatDateTime(review.createTime) }}</span>
            </div>
            <el-button 
              type="danger" 
              size="small" 
              text
              @click="handleDelete(review.id)"
            >
              删除
            </el-button>
          </div>
          
          <div class="card-body">
            <div class="review-content">{{ review.content }}</div>
          </div>
        </div>
      </div>
      
      <!-- 分页 -->
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadReviews"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyReviews, deleteReview } from '@/api/review'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const reviewList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

onMounted(() => {
  loadReviews()
})

const loadReviews = async () => {
  loading.value = true
  try {
    const result = await getMyReviews({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    reviewList.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载评价列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const formatDateTime = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteReview(id)
    ElMessage.success('删除成功')
    loadReviews()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评价失败:', error)
    }
  }
}

const goToActivities = () => {
  router.push('/activities')
}
</script>

<style scoped lang="scss">
.my-reviews-page {
  .page-header {
    margin-bottom: 30px;
  }
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.review-cards {
  display: grid;
  gap: 20px;
}

.review-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 15px;
    border-bottom: 1px solid var(--divider-color);
    margin-bottom: 15px;
  }
  
  .rating-info {
    display: flex;
    align-items: center;
    gap: 15px;
  }
  
  .review-time {
    font-size: 12px;
    color: var(--text-secondary);
  }
  
  .card-body {
    .review-content {
      font-size: 14px;
      color: var(--text-primary);
      line-height: 1.6;
    }
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
