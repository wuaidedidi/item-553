<template>
  <div class="dashboard-container">
    <!-- Stats Cards -->
    <div class="stats-grid">
      <div class="stat-card blue">
        <div class="stat-icon">
          <el-icon :size="28"><Reading /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.totalBooks || 0 }}</span>
          <span class="stat-label">图书总数</span>
        </div>
      </div>
      
      <div class="stat-card green">
        <div class="stat-icon">
          <el-icon :size="28"><User /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.totalUsers || 0 }}</span>
          <span class="stat-label">用户总数</span>
        </div>
      </div>
      
      <div class="stat-card purple">
        <div class="stat-icon">
          <el-icon :size="28"><Tickets /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.activeBorrows || 0 }}</span>
          <span class="stat-label">借阅中</span>
        </div>
      </div>
      
      <div class="stat-card orange">
        <div class="stat-icon">
          <el-icon :size="28"><DocumentCopy /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.availableBooks || 0 }}</span>
          <span class="stat-label">可借图书</span>
        </div>
      </div>
    </div>
    
    <!-- Today's Activity -->
    <div class="activity-cards">
      <div class="activity-card">
        <div class="activity-header">
          <el-icon :size="20" color="#10b981"><TrendCharts /></el-icon>
          <span>今日借出</span>
        </div>
        <span class="activity-value">{{ stats.todayBorrows || 0 }}</span>
      </div>
      
      <div class="activity-card">
        <div class="activity-header">
          <el-icon :size="20" color="#3b82f6"><CircleCheck /></el-icon>
          <span>今日归还</span>
        </div>
        <span class="activity-value">{{ stats.todayReturns || 0 }}</span>
      </div>
      
      <div class="activity-card">
        <div class="activity-header">
          <el-icon :size="20" color="#ef4444"><Warning /></el-icon>
          <span>逾期未还</span>
        </div>
        <span class="activity-value warning">{{ stats.overdueBorrows || 0 }}</span>
      </div>
    </div>
    
    <!-- Recent Borrows -->
    <el-card class="recent-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">最近借阅记录</span>
          <el-button text type="primary" @click="router.push('/borrows')">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </template>
      
      <el-table :data="recentBorrows" style="width: 100%" v-loading="loading">
        <el-table-column prop="username" label="用户" min-width="100" />
        <el-table-column prop="bookTitle" label="图书" min-width="180" />
        <el-table-column prop="borrowDate" label="借阅日期" width="160">
          <template #default="{ row }">
            {{ formatDate(row.borrowDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="应还日期" width="160">
          <template #default="{ row }">
            {{ formatDate(row.dueDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" round>
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- Quick Actions -->
    <el-card class="quick-actions-card" v-if="userStore.canManage">
      <template #header>
        <span class="card-title">快捷操作</span>
      </template>
      
      <div class="quick-actions">
        <el-button type="primary" @click="router.push('/books')">
          <el-icon><Plus /></el-icon>
          添加图书
        </el-button>
        <el-button @click="router.push('/categories')">
          <el-icon><FolderAdd /></el-icon>
          添加分类
        </el-button>
        <el-button @click="router.push('/borrows')">
          <el-icon><DocumentChecked /></el-icon>
          审批借阅
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Reading, User, Tickets, DocumentCopy, TrendCharts,
  CircleCheck, Warning, ArrowRight, Plus, FolderAdd, DocumentChecked
} from '@element-plus/icons-vue'
import { dashboardApi } from '../api/modules'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const stats = ref({})
const recentBorrows = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const [statsRes, borrowsRes] = await Promise.all([
      dashboardApi.getStats(),
      dashboardApi.getRecentBorrows()
    ])
    stats.value = statsRes.data || {}
    recentBorrows.value = borrowsRes.data || []
  } catch (error) {
    console.error('Failed to fetch dashboard data:', error)
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

const getStatusType = (status) => {
  const types = {
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'danger',
    4: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    0: '待审批',
    1: '借阅中',
    2: '已归还',
    3: '已逾期',
    4: '已拒绝'
  }
  return texts[status] || '未知'
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.dashboard-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* Stats Grid */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: var(--shadow);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-card.blue .stat-icon {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
}

.stat-card.green .stat-icon {
  background: linear-gradient(135deg, #10b981, #059669);
}

.stat-card.purple .stat-icon {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
}

.stat-card.orange .stat-icon {
  background: linear-gradient(135deg, #f59e0b, #d97706);
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-top: 4px;
}

/* Activity Cards */
.activity-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.activity-card {
  background: white;
  border-radius: 14px;
  padding: 20px;
  box-shadow: var(--shadow);
}

.activity-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  font-size: 14px;
  color: var(--text-secondary);
}

.activity-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
}

.activity-value.warning {
  color: #ef4444;
}

/* Recent Card */
.recent-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

/* Quick Actions */
.quick-actions-card {
  margin-bottom: 24px;
}

.quick-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

/* Responsive */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .activity-cards {
    grid-template-columns: 1fr;
  }
}
</style>
