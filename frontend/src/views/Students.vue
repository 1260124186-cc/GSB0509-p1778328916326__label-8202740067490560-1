<template>
  <div class="page-container">
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <h2>学生管理</h2>
          <div class="header-actions">
            <!-- 班级筛选 -->
            <el-select
              v-model="filterClassId"
              placeholder="所有班级"
              clearable
              class="filter-select"
              @change="handleFilterChange"
            >
              <el-option
                v-for="item in classList"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
            
            <el-input
              v-model="searchKeyword"
              placeholder="搜索学号或姓名"
              clearable
              class="search-input"
              @clear="handleFilterChange"
              @keyup.enter="handleFilterChange"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" class="add-btn" @click="handleAdd">
              <el-icon class="el-icon--left"><Plus /></el-icon>
              新增学生
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- Desktop Table -->
      <div class="desktop-table">
        <el-table
          v-loading="loading"
          :data="students"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="studentNo" label="学号" width="150" />
          <el-table-column prop="name" label="姓名" width="150" />
          <el-table-column prop="className" label="班级" />
          <el-table-column label="操作" width="180" align="center">
            <template #default="{ row }">
              <el-tooltip content="编辑" placement="top">
                <el-button
                  type="primary"
                  circle
                  plain
                  @click="handleEdit(row)"
                >
                  <el-icon><Edit /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="删除" placement="top">
                <el-button
                  type="danger"
                  circle
                  plain
                  @click="handleDelete(row)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- Mobile List -->
      <div class="mobile-list">
        <el-empty v-if="!loading && students.length === 0" description="暂无数据" />
        <div v-else class="card-list">
          <div v-for="item in students" :key="item.id" class="mobile-card">
            <div class="card-status">
              <span class="student-no">#{{ item.studentNo }}</span>
              <div class="card-actions">
                <el-button
                  type="primary"
                  link
                  @click="handleEdit(item)"
                >
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button
                  type="danger"
                  link
                  @click="handleDelete(item)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
            <div class="card-content">
              <h3>{{ item.name }}</h3>
              <p class="class-info">
                <el-icon><School /></el-icon>
                {{ item.className }}
              </p>
            </div>
          </div>
        </div>
      </div>
      
      <!-- Pagination -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          :layout="isMobile ? 'prev, pager, next' : 'total, sizes, prev, pager, next, jumper'"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          background
        />
      </div>
    </el-card>
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      align-center
      class="responsive-dialog"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="学号" prop="studentNo">
          <el-input
            v-model="formData.studentNo"
            :disabled="isEdit"
            placeholder="请输入学号"
          />
        </el-form-item>
        
        <el-form-item label="姓名" prop="name">
          <el-input v-model="formData.name" placeholder="请输入姓名" />
        </el-form-item>
        
        <el-form-item label="班级" prop="classId">
          <el-select
            v-model="formData.classId"
            placeholder="请选择班级"
            style="width: 100%"
          >
            <el-option
              v-for="item in classList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStudents, createStudent, updateStudent, deleteStudent, getClasses } from '../api'

const loading = ref(false)
const students = ref([])
const classList = ref([])
const searchKeyword = ref('')
const filterClassId = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const isMobile = ref(window.innerWidth <= 768)

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const formData = reactive({
  id: null,
  studentNo: '',
  name: '',
  classId: null
})

const rules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }]
}

const dialogTitle = ref('新增学生')

onMounted(() => {
  loadClasses()
  loadStudents()
  window.addEventListener('resize', checkMobile)
})

const checkMobile = () => {
  isMobile.value = window.innerWidth <= 768
}

const loadStudents = async () => {
  try {
    loading.value = true
    const res = await getStudents(
      pagination.currentPage,
      pagination.pageSize,
      searchKeyword.value,
      filterClassId.value
    )
    if (res.success) {
      students.value = res.data.content
      pagination.total = res.data.totalElements
    }
  } catch (error) {
    console.error('加载学生列表失败', error)
  } finally {
    loading.value = false
  }
}

const loadClasses = async () => {
  try {
    const res = await getClasses()
    if (res.success) {
      classList.value = res.data
    }
  } catch (error) {
    console.error('加载班级列表失败', error)
  }
}

const handleFilterChange = () => {
  pagination.currentPage = 1
  loadStudents()
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  loadStudents()
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
  loadStudents()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增学生'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑学生'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除学生 "${row.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteStudent(row.id)
      if (res.success) {
        ElMessage.success(res.message)
        await loadStudents()
      }
    } catch (error) {
      console.error('删除失败', error)
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    const res = isEdit.value
      ? await updateStudent(formData.id, {
          name: formData.name,
          classId: formData.classId
        })
      : await createStudent(formData)
    
    if (res.success) {
      ElMessage.success(res.message)
      dialogVisible.value = false
      await loadStudents()
    }
  } catch (error) {
    console.error('提交失败', error)
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
  formData.id = null
  formData.studentNo = ''
  formData.name = ''
  formData.classId = null
}
</script>

<style scoped>
.page-container {
  max-width: 1200px;
  margin: 0 auto;
}

.page-card {
  border-radius: 12px;
  background: white;
  min-height: 500px;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.header-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.filter-select {
  width: 160px;
}

.search-input {
  width: 200px;
}

.add-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  padding: 8px 16px;
  transition: all 0.3s;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}

/* Pagination */
.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

/* Mobile List Styles */
.mobile-list {
  display: none;
}

.mobile-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  border: 1px solid #ebeef5;
}

.card-status {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.student-no {
  font-size: 13px;
  color: #909399;
  font-family: monospace;
  background: #fff;
  padding: 2px 6px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.card-actions {
  display: flex;
  gap: 8px;
}

.card-content h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #303133;
}

.class-info {
  margin: 0;
  font-size: 14px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* Responsive Styles */
@media (max-width: 768px) {
  .desktop-table {
    display: none;
  }
  
  .mobile-list {
    display: block;
  }
  
  .card-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .header-actions {
    flex-direction: column;
  }
  
  .filter-select,
  .search-input,
  .add-btn {
    width: 100% !important;
  }
  
  .pagination-container {
    justify-content: center;
  }

  :deep(.responsive-dialog) {
    width: 90% !important;
  }
}
</style>
