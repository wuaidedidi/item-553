<template>
  <div class="my-borrows-container">
    <!-- Header -->
    <div class="page-header">
      <h1 class="page-title">我的借阅</h1>
    </div>
    
    <!-- Stats -->
    <div class="stats-row">
      <div class="stat-item">
        <span class="stat-num">{{ borrowStats.borrowing }}</span>
        <span class="stat-label">借阅中</span>
      </div>
      <div class="stat-item">
        <span class="stat-num">{{ borrowStats.pending }}</span>
        <span class="stat-label">待审批</span>
      </div>
      <div class="stat-item">
        <span class="stat-num">{{ borrowStats.returned }}</span>
        <span class="stat-label">已归还</span>
      </div>
    </div>
    
    <!-- Table -->
    <el-card class="table-card">
      <el-table :data="borrows" v-loading="loading" style="width: 100%">
        <el-table-column prop="bookTitle" label="图书" min-width="200" />
        <el-table-column prop="bookIsbn" label="ISBN" width="140" />
        <el-table-column label="借阅日期" width="140">
          <template #default="{ row }">
            {{ formatDate(row.borrowDate) }}
          </template>
        </el-table-column>
        <el-table-column label="应还日期" width="140">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isOverdue(row) }">
              {{ formatDate(row.dueDate) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="归还日期" width="140">
          <template #default="{ row }">
            {{ row.returnDate ? formatDate(row.returnDate) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" round>
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150">
          <template #default="{ row }">
            {{ row.remark || '-' }}
          </template>
        </el-table-column>
      </el-table>
      
      <!-- Pagination -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchBorrows"
          @current-change="fetchBorrows"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { borrowApi } from '../../api/modules'

const loading = ref(false)
const borrows = ref([])

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const borrowStats = computed(() => {
  return {
    borrowing: borrows.value.filter(b => b.status === 1).length,
    pending: borrows.value.filter(b => b.status === 0).length,
    returned: borrows.value.filter(b => b.status === 2).length
  }
})

const fetchBorrows = async () => {
  loading.value = true
  try {
    const res = await borrowApi.getMyBorrows({
      page: pagination.page,
      size: pagination.size
    })
    borrows.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('Failed to fetch borrows:', error)
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const isOverdue = (row) => {
  if (row.status !== 1) return false
  return new Date(row.dueDate) < new Date()
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger', 4: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审批', 1: '借阅中', 2: '已归还', 3: '已逾期', 4: '已拒绝' }
  return texts[status] || '未知'
}

onMounted(() => {
  fetchBorrows()
})
</script>

<style scoped>
.my-borrows-container {
  max-width: 1200px;
  margin: 0 auto;
}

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

.stats-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.stat-item {
  background: white;
  padding: 20px 32px;
  border-radius: 12px;
  box-shadow: var(--shadow);
  text-align: center;
}

.stat-num {
  display: block;
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.table-card {
  margin-bottom: 20px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.text-danger {
  color: #ef4444;
  font-weight: 600;
}
</style>
