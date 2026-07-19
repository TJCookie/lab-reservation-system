<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { Search, Plus, Reading, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'

const userStore = useUserStore()

interface Course {
  id: number
  courseName: string
  courseCode: string
  teacherId: number
  classInfo: string
}

interface User {
  id: number
  username: string
  role: string
}

const tableData = ref<Course[]>([])
const teachers = ref<User[]>([])
const searchKeyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const loading = ref(false)

const form = ref({
  id: undefined,
  courseName: '',
  courseCode: '',
  teacherId: '',
  classInfo: ''
})

const rules = {
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  courseCode: [{ required: true, message: '请输入课程代码', trigger: 'blur' }],
  teacherId: [{ required: true, message: '请选择授课教师', trigger: 'change' }]
}

const fetchData = async () => {
  try {
    const res = await request.get('/courses')
    tableData.value = res as any
  } catch (error) {
    console.error(error)
  }
}

const fetchTeachers = async () => {
  try {
    const res = await request.get('/users')
    // Filter users with role TEACHER
    teachers.value = (res as any).filter((u: User) => u.role === 'TEACHER')
  } catch (error) {
    console.error(error)
  }
}

const handleAdd = () => {
  isEdit.value = false
  fetchTeachers()
  form.value = {
    id: undefined,
    courseName: '',
    courseCode: '',
    teacherId: '',
    classInfo: ''
  }
  dialogVisible.value = true
}

const handleEdit = (item: any) => {
  isEdit.value = true
  fetchTeachers()
  form.value = { ...item }
  dialogVisible.value = true
}

const handleDelete = async (item: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这门课程吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/courses/${item.id}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('删除失败')
    }
  }
}

const submitForm = async (formEl: any) => {
  if (!formEl) return
  await formEl.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        if (isEdit.value) {
          await request.put('/courses', form.value)
          ElMessage.success('课程更新成功')
        } else {
          await request.post('/courses', form.value)
          ElMessage.success('课程创建成功')
        }
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}

const getTeacherName = (teacherId: number) => {
  const teacher = teachers.value.find(t => t.id === teacherId)
  return teacher ? teacher.username : `教师ID:${teacherId}`
}

onMounted(() => {
  fetchData()
  fetchTeachers() // Pre-fetch to show names in list
})
</script>

<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="search-wrapper">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索课程"
          prefix-icon="Search"
          class="apple-search"
        />
      </div>
      <el-button v-if="(userStore.userInfo as any)?.role !== 'STUDENT'" type="primary" circle class="add-btn" @click="handleAdd">
        <el-icon><Plus /></el-icon>
      </el-button>
    </div>

    <div class="ios-list">
      <div v-for="item in tableData" :key="item.id" class="list-item">
        <div class="item-icon">
          <el-icon color="white" :size="20"><Reading /></el-icon>
        </div>
        <div class="item-content">
          <div class="item-main">
            <div class="item-title">{{ item.courseName }}</div>
            <div class="item-subtitle">{{ item.courseCode }} • {{ getTeacherName(item.teacherId) }}</div>
          </div>
          <div class="item-status">
            <span class="info-text">{{ item.classInfo || '暂无班级信息' }}</span>
            <div class="edit-action" v-if="(userStore.userInfo as any)?.role === 'ADMIN' || (userStore.userInfo as any)?.role === 'TEACHER'">
               <el-button type="primary" circle size="small" @click.stop="handleEdit(item)">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button type="danger" circle size="small" @click.stop="handleDelete(item)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Create/Edit Course Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑课程' : '添加新课程'"
      width="500px"
      class="apple-dialog"
      align-center
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" placeholder="例如：高等数学" class="apple-input" />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="课程代码" prop="courseCode" style="flex: 1">
            <el-input v-model="form.courseCode" placeholder="例如：MATH101" class="apple-input" />
          </el-form-item>
          <el-form-item label="授课教师" prop="teacherId" style="flex: 1">
            <el-select v-model="form.teacherId" placeholder="选择教师" class="w-100 apple-select">
              <el-option
                v-for="teacher in teachers"
                :key="teacher.id"
                :label="teacher.username"
                :value="teacher.id"
              />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="班级信息" prop="classInfo">
          <el-input v-model="form.classInfo" placeholder="例如：计算机科学与技术2022级1班" class="apple-input" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false" class="cancel-btn">取消</el-button>
          <el-button type="primary" @click="submitForm(formRef)" :loading="loading" class="confirm-btn">
            创建
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container {
  max-width: 800px;
  margin: 0 auto;
}

.toolbar {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.search-wrapper {
  flex: 1;
}

.apple-search :deep(.el-input__wrapper) {
  background-color: #E5E5EA;
  border-radius: 10px;
  box-shadow: none !important;
}

.add-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  box-shadow: 0 4px 12px rgba(0, 122, 255, 0.3);
}

.ios-list {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}

.list-item {
  display: flex;
  align-items: center;
  padding-left: 16px;
  background: white;
  transition: background-color 0.2s;
  cursor: pointer;
}

.list-item:hover {
  background-color: #F2F2F7;
}

.item-icon {
  width: 36px;
  height: 36px;
  background: #AF52DE; /* System Purple */
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
}

.item-content {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 16px 16px 0;
  border-bottom: 1px solid #E5E5EA;
}

.list-item:last-child .item-content {
  border-bottom: none;
}

.item-title {
  font-size: 17px;
  font-weight: 500;
  color: #1D1D1F;
  margin-bottom: 4px;
}

.item-subtitle {
  font-size: 13px;
  color: #86868B;
}

.info-text {
  font-size: 13px;
  color: #86868B;
}

.edit-action {
  margin-left: 8px;
}

/* Dialog Styles */
.form-row {
  display: flex;
  gap: 16px;
}

.w-100 {
  width: 100%;
}

:deep(.apple-dialog) {
  border-radius: 20px;
  overflow: hidden;
}

:deep(.el-dialog__header) {
  margin-right: 0;
  padding: 20px 24px;
  border-bottom: 1px solid #F2F2F7;
}

:deep(.el-dialog__title) {
  font-weight: 600;
  font-size: 18px;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

:deep(.el-dialog__footer) {
  padding: 16px 24px;
  background-color: #F9F9FB;
  border-top: 1px solid #F2F2F7;
}

.cancel-btn {
  border: none;
  background: transparent;
  color: #007AFF;
  font-weight: 500;
}

.cancel-btn:hover {
  background: rgba(0, 122, 255, 0.1);
}

.confirm-btn {
  border-radius: 20px;
  padding: 8px 24px;
}
</style>
