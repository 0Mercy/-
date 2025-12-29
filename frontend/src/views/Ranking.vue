<template>
  <div class="ranking-page">
    <div class="page-header">
      <h2 class="page-title">🏆 积分排行榜</h2>
    </div>
    
    <el-card class="ranking-card" v-loading="loading">
      <div class="ranking-list">
        <div 
          class="ranking-item" 
          v-for="(item, index) in ranking" 
          :key="item.userId"
          :class="{ 'top-three': index < 3 }"
        >
          <div class="rank-number">
            <span v-if="index === 0" class="medal gold">🥇</span>
            <span v-else-if="index === 1" class="medal silver">🥈</span>
            <span v-else-if="index === 2" class="medal bronze">🥉</span>
            <span v-else class="number">{{ index + 1 }}</span>
          </div>
          
          <div class="user-info">
            <div class="avatar">
              <el-avatar :size="50">{{ item.realName?.charAt(0) || '?' }}</el-avatar>
            </div>
            <div class="info">
              <div class="name">{{ item.realName || '匿名用户' }}</div>
              <div class="level">Lv.{{ item.level }} {{ getLevelName(item.level) }}</div>
            </div>
          </div>
          
          <div class="points">
            <span class="value">{{ item.totalPoints }}</span>
            <span class="label">积分</span>
          </div>
        </div>
        
        <el-empty v-if="!loading && ranking.length === 0" description="暂无排行数据" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPointsRanking } from '@/api/points'

const loading = ref(false)
const ranking = ref([])

const levelNames = ['', '新手居民', '热心居民', '活跃居民', '优秀居民', '明星居民']

onMounted(() => {
  loadRanking()
})

const loadRanking = async () => {
  loading.value = true
  try {
    ranking.value = await getPointsRanking(20)
  } catch (error) {
    console.error('加载排行榜失败:', error)
  } finally {
    loading.value = false
  }
}

const getLevelName = (level) => {
  return levelNames[level] || '新手居民'
}
</script>

<style scoped lang="scss">
.ranking-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 30px 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
  
  .page-title {
    font-size: 28px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.ranking-card {
  .ranking-list {
    display: flex;
    flex-direction: column;
    gap: 15px;
  }
  
  .ranking-item {
    display: flex;
    align-items: center;
    padding: 20px;
    background: var(--white-gray);
    border-radius: var(--radius-md);
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateX(5px);
      box-shadow: var(--shadow-sm);
    }
    
    &.top-three {
      background: linear-gradient(135deg, #fff9e6 0%, #fff 100%);
      border: 1px solid #ffd700;
    }
    
    .rank-number {
      width: 50px;
      text-align: center;
      
      .medal {
        font-size: 32px;
      }
      
      .number {
        font-size: 24px;
        font-weight: 700;
        color: var(--text-secondary);
      }
    }
    
    .user-info {
      flex: 1;
      display: flex;
      align-items: center;
      gap: 15px;
      margin-left: 15px;
      
      .info {
        .name {
          font-size: 18px;
          font-weight: 600;
          color: var(--text-primary);
        }
        
        .level {
          font-size: 14px;
          color: var(--text-secondary);
          margin-top: 4px;
        }
      }
    }
    
    .points {
      text-align: right;
      
      .value {
        display: block;
        font-size: 24px;
        font-weight: 700;
        color: var(--primary-color);
      }
      
      .label {
        font-size: 12px;
        color: var(--text-secondary);
      }
    }
  }
}
</style>
