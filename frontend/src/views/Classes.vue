<template>
  <div class="page-container">
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <h2>班级管理</h2>
          <el-button type="primary" class="add-btn" @click="handleAdd">
            <el-icon class="el-icon--left"><Plus /></el-icon>
            新增班级
          </el-button>
        </div>
      </template>
      
      <!-- Desktop Table -->
      <div class="desktop-table">
        <el-table
          v-loading="loading"
          :data="classes"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="name" label="班级名称" />
          <el-table-column prop="studentCount" label="学生人数" width="150" align="center">
            <template #default="{ row }">
              <el-tag :type="row.studentCount > 0 ? 'success' : 'info'">
                {{ row.studentCount }} 人
              </el-tag>
            </template>
          </el-table-column>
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
        <el-empty v-if="!loading && classes.length === 0" description="暂无数据" />
        <div v-else class="card-list">
          <div v-for="item in classes" :key="item.id" class="mobile-card">
            <div class="card-header-mobile">
              <h3>
                <el-icon><School /></el-icon>
                {{ item.name }}
              </h3>
              <el-tag size="small" :type="item.studentCount > 0 ? 'success' : 'info'">
                {{ item.studentCount }} 人
              </el-tag>
            </div>
            <div class="card-actions">
              <el-button
                type="primary"
                link
                @click="handleEdit(item)"
              >
                <el-icon><Edit /></el-icon> 编辑
              </el-button>
              <el-button
                type="danger"
                link
                @click="handleDelete(item)"
              >
                <el-icon><Delete /></el-icon> 删除
              </el-button>
            </div>
          </div>
        </div>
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
        label-width="100px"
      >
        <el-form-item label="班级名称" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="请输入班级名称"
          />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getClasses, createClass, updateClass, deleteClass } from '../api'

const loading = ref(false)
const classes = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const formData = reactive({
  id: null,
  name: ''
})

const rules = {
  name: [{ required: true, message: '请输入班级名称', trigger: 'blur' }]
}

const dialogTitle = ref('新增班级')

onMounted(() => {
  loadClasses()
})

const loadClasses = async () => {
  try {
    loading.value = true
    const res = await getClasses()
    if (res.success) {
      classes.value = res.data
    }
  } catch (error) {
    console.error('加载班级列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增班级'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑班级'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除班级 "${row.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteClass(row.id)
      if (res.success) {
        ElMessage.success(res.message)
        await loadClasses()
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
      ? await updateClass(formData.id, { name: formData.name })
      : await createClass({ name: formData.name })
    
    if (res.success) {
      ElMessage.success(res.message)
      dialogVisible.value = false
      await loadClasses()
    }
  } catch (error) {
    console.error('提交失败', error)
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
  formData.id = null
  formData.name = ''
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
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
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

/* Mobile List */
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

.card-header-mobile {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.card-header-mobile h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #ebeef5;
}

/* Responsive */
@media (max-width: 768px) {
  .desktop-table {
    display: none;
  }
  
  .mobile-list {
    display: block;
  }
  
  .card-header {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }
  
  .add-btn {
    width: 100%;
  }

  :deep(.responsive-dialog) {
    width: 90% !important;
  }
}
</style>
