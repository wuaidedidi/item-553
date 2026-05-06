<template>
  <div class="book-list-container">
    <!-- Header -->
    <div class="page-header">
      <h1 class="page-title">图书管理</h1>
      <el-button v-if="userStore.canManage" type="primary" @click="openDialog()">
        <el-icon><Plus /></el-icon>
        添加图书
      </el-button>
    </div>
    
    <!-- Filters -->
    <el-card class="filter-card">
      <div class="filter-row">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索书名、作者、ISBN..."
          clearable
          @clear="fetchBooks"
          @keyup.enter="fetchBooks"
          style="width: 300px"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        
        <el-select
          v-model="filters.categoryId"
          placeholder="全部分类"
          clearable
          @change="fetchBooks"
          style="width: 200px"
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
        
        <el-button type="primary" @click="fetchBooks">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        
        <el-button @click="resetFilters">重置</el-button>
      </div>
    </el-card>
    
    <!-- Table -->
    <el-card class="table-card">
      <el-table :data="books" v-loading="loading" style="width: 100%">
        <el-table-column prop="isbn" label="ISBN" width="140" />
        <el-table-column prop="title" label="书名" min-width="200" />
        <el-table-column prop="author" label="作者" width="150" />
        <el-table-column prop="categoryName" label="分类" width="140">
          <template #default="{ row }">
            <el-tag type="info" round>{{ row.categoryName || '未分类' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="库存" width="120">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.availableStock === 0 }">
              {{ row.availableStock }} / {{ row.totalStock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" round>
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.availableStock > 0 && row.status === 1"
              type="primary"
              size="small"
              @click="borrowBook(row)"
            >
              借阅
            </el-button>
            <el-button
              v-if="userStore.canManage"
              type="warning"
              size="small"
              @click="openDialog(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="userStore.canManage"
              type="danger"
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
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
          @size-change="fetchBooks"
          @current-change="fetchBooks"
        />
      </div>
    </el-card>
    
    <!-- Book Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑图书' : '添加图书'"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        label-position="top"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ISBN" prop="isbn">
              <el-input v-model="form.isbn" placeholder="请输入ISBN" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
                <el-option
                  v-for="cat in categories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" placeholder="请输入书名" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="作者" prop="author">
              <el-input v-model="form.author" placeholder="请输入作者" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出版社" prop="publisher">
              <el-input v-model="form.publisher" placeholder="请输入出版社" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="出版日期" prop="publishDate">
              <el-date-picker
                v-model="form.publishDate"
                type="date"
                placeholder="选择日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存数量" prop="totalStock">
              <el-input-number v-model="form.totalStock" :min="1" :max="9999" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="存放位置" prop="location">
              <el-input v-model="form.location" placeholder="如: A-1-01" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="简介" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入图书简介"
          />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="上架"
            inactive-text="下架"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ isEdit ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- Borrow Dialog -->
    <el-dialog
      v-model="borrowDialogVisible"
      title="借阅图书"
      width="450px"
      destroy-on-close
    >
      <div class="borrow-info">
        <p><strong>书名：</strong> {{ borrowingBook?.title }}</p>
        <p><strong>作者：</strong> {{ borrowingBook?.author }}</p>
        <p><strong>可借数量：</strong> {{ borrowingBook?.availableStock }}</p>
      </div>
      
      <el-form-item label="备注（选填）">
        <el-input
          v-model="borrowRemark"
          type="textarea"
          :rows="2"
          placeholder="添加借阅备注"
        />
      </el-form-item>
      
      <template #footer>
        <el-button @click="borrowDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="confirmBorrow">
          提交申请
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { bookApi, categoryApi, borrowApi } from '../../api/modules'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const loading = ref(false)
const submitting = ref(false)
const books = ref([])
const categories = ref([])
const dialogVisible = ref(false)
const borrowDialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const borrowingBook = ref(null)
const borrowRemark = ref('')

const filters = reactive({
  keyword: '',
  categoryId: null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const form = reactive({
  isbn: '',
  title: '',
  author: '',
  publisher: '',
  publishDate: '',
  categoryId: null,
  totalStock: 1,
  location: '',
  description: '',
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  isbn: [{ required: true, message: '请输入ISBN', trigger: 'blur' }],
  totalStock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }]
}

const fetchBooks = async () => {
  loading.value = true
  try {
    const res = await bookApi.getList({
      page: pagination.page,
      size: pagination.size,
      keyword: filters.keyword || undefined,
      categoryId: filters.categoryId || undefined
    })
    books.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('Failed to fetch books:', error)
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res = await categoryApi.getAll()
    categories.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch categories:', error)
  }
}

const resetFilters = () => {
  filters.keyword = ''
  filters.categoryId = null
  pagination.page = 1
  fetchBooks()
}

const openDialog = (book = null) => {
  isEdit.value = !!book
  editId.value = book?.id || null
  
  if (book) {
    Object.assign(form, {
      isbn: book.isbn,
      title: book.title,
      author: book.author,
      publisher: book.publisher,
      publishDate: book.publishDate,
      categoryId: book.categoryId,
      totalStock: book.totalStock,
      location: book.location,
      description: book.description,
      status: book.status
    })
  } else {
    Object.assign(form, {
      isbn: '',
      title: '',
      author: '',
      publisher: '',
      publishDate: '',
      categoryId: null,
      totalStock: 1,
      location: '',
      description: '',
      status: 1
    })
  }
  
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitting.value = true
    
    if (isEdit.value) {
      await bookApi.update(editId.value, form)
      ElMessage.success('图书更新成功')
    } else {
      await bookApi.create(form)
      ElMessage.success('图书添加成功')
    }
    
    dialogVisible.value = false
    fetchBooks()
  } catch (error) {
    console.error('Submit error:', error)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除"${book.title}"吗？`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await bookApi.delete(book.id)
    ElMessage.success('图书删除成功')
    fetchBooks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Delete error:', error)
    }
  }
}

const borrowBook = (book) => {
  borrowingBook.value = book
  borrowRemark.value = ''
  borrowDialogVisible.value = true
}

const confirmBorrow = async () => {
  try {
    submitting.value = true
    await borrowApi.request({
      bookId: borrowingBook.value.id,
      remark: borrowRemark.value
    })
    ElMessage.success('借阅申请已提交')
    borrowDialogVisible.value = false
    fetchBooks()
  } catch (error) {
    console.error('Borrow error:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchBooks()
  fetchCategories()
})
</script>

<style scoped>
.book-list-container {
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

.text-danger {
  color: #ef4444;
  font-weight: 600;
}

.borrow-info {
  background: #f8fafc;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.borrow-info p {
  margin-bottom: 8px;
}

.borrow-info p:last-child {
  margin-bottom: 0;
}
</style>
