<template>
  <div class="borrow-list-container">
    <!-- Header -->
    <div class="page-header">
      <h1 class="page-title">借阅管理</h1>
    </div>
    
    <!-- Filters -->
    <el-card class="filter-card">
      <div class="filter-row">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索用户名或图书..."
          clearable
          @clear="fetchBorrows"
          @keyup.enter="fetchBorrows"
          style="width: 280px"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        
        <el-select
          v-model="filters.status"
          placeholder="全部状态"
          clearable
          @change="fetchBorrows"
          style="width: 150px"
        >
          <el-option label="待审批" :value="0" />
          <el-option label="借阅中" :value="1" />
          <el-option label="已归还" :value="2" />
          <el-option label="已逾期" :value="3" />
          <el-option label="已拒绝" :value="4" />
        </el-select>
        
        <el-button type="primary" @click="fetchBorrows">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        
        <el-button @click="resetFilters">重置</el-button>
      </div>
    </el-card>
    
    <!-- Table -->
    <el-card class="table-card">
      <el-table :data="borrows" v-loading="loading" style="width: 100%">
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="bookTitle" label="图书" min-width="200" />
        <el-table-column prop="bookIsbn" label="ISBN" width="140" />
        <el-table-column label="借阅日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.borrowDate) }}
          </template>
        </el-table-column>
        <el-table-column label="应还日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.dueDate) }}
          </template>
        </el-table-column>
        <el-table-column label="归还日期" width="120">
          <template #default="{ row }">
            {{ row.returnDate ? formatDate(row.returnDate) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" round>
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" size="small" @click="handleApprove(row)">
                通过
              </el-button>
              <el-button type="danger" size="small" @click="handleReject(row)">
                拒绝
              </el-button>
            </template>
            <template v-else-if="row.status === 1 || row.status === 3">
              <el-button type="primary" size="small" @click="handleReturn(row)">
                归还
              </el-button>
            </template>
            <span v-else class="no-action">-</span>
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
    
    <!-- Reject Dialog -->
    <el-dialog
      v-model="rejectDialogVisible"
      title="拒绝借阅申请"
      width="450px"
      destroy-on-close
    >
      <p>确定要拒绝这个借阅申请吗？</p>
      <el-form-item label="拒绝原因（选填）">
        <el-input
          v-model="rejectReason"
          type="textarea"
          :rows="2"
          placeholder="请输入拒绝原因"
        />
      </el-form-item>
      
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="confirmReject">
          确定拒绝
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { borrowApi } from '../../api/modules'

const loading = ref(false)
const submitting = ref(false)
const borrows = ref([])
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const rejectingRecord = ref(null)

const filters = reactive({
  keyword: '',
  status: null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const fetchBorrows = async () => {
  loading.value = true
  try {
    const res = await borrowApi.getList({
      page: pagination.page,
      size: pagination.size,
      keyword: filters.keyword || undefined,
      status: filters.status !== null ? filters.status : undefined
    })
    borrows.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('Failed to fetch borrows:', error)
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  filters.keyword = ''
  filters.status = null
  pagination.page = 1
  fetchBorrows()
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger', 4: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审批', 1: '借阅中', 2: '已归还', 3: '已逾期', 4: '已拒绝' }
  return texts[status] || '未知'
}

const handleApprove = async (record) => {
  try {
    await ElMessageBox.confirm(
      `确定通过"${record.bookTitle}"的借阅申请吗？`,
      '审批确认',
      {
        confirmButtonText: '通过',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    await borrowApi.approve(record.id)
    ElMessage.success('借阅申请已通过')
    fetchBorrows()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Approve error:', error)
    }
  }
}

const handleReject = (record) => {
  rejectingRecord.value = record
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  try {
    submitting.value = true
    await borrowApi.reject(rejectingRecord.value.id, { reason: rejectReason.value })
    ElMessage.success('借阅申请已拒绝')
    rejectDialogVisible.value = false
    fetchBorrows()
  } catch (error) {
    console.error('Reject error:', error)
  } finally {
    submitting.value = false
  }
}

const handleReturn = async (record) => {
  try {
    await ElMessageBox.confirm(
      `确定将"${record.bookTitle}"标记为已归还吗？`,
      '归还确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    await borrowApi.return(record.id)
    ElMessage.success('图书归还成功')
    fetchBorrows()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Return error:', error)
    }
  }
}

onMounted(() => {
  fetchBorrows()
})
</script>

<style scoped>
.borrow-list-container {
  max-width: 1400px;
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

.filter-card {
  margin-bottom: 20px;
}

.filter-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.table-card {
  margin-bottom: 20px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.no-action {
  color: var(--text-muted);
}
</style>
