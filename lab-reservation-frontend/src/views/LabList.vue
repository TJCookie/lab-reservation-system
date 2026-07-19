<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { Search, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const tableData = ref<any[]>([])
const searchKeyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const loading = ref(false)

const form = ref({
  id: undefined,
  labName: '',
  location: '',
  capacity: 50,
  status: 'IDLE'
})

const rules = {
  labName: [{ required: true, message: '请输入实验室名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入位置', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容量', trigger: 'blur' }]
}

const fetchData = async () => {
  try {
    const res = await request.get('/labs')
    tableData.value = res as any
  } catch (error) {
    console.error(error)
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.value = {
    id: undefined,
    labName: '',
    location: '',
    capacity: 50,
    status: 'IDLE'
  }
  dialogVisible.value = true
}

const handleEdit = (item: any) => {
  isEdit.value = true
  form.value = { ...item }
  dialogVisible.value = true
}

const handleDelete = async (item: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这个实验室吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/labs/${item.id}`)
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
          await request.put('/labs', form.value)
          ElMessage.success('实验室更新成功')
        } else {
          await request.post('/labs', form.value)
          ElMessage.success('实验室创建成功')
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

import { useRouter } from 'vue-router'

const router = useRouter()

// ...

const handleItemClick = (lab: any) => {
  router.push({
    path: '/dashboard/reservations',
    query: {
      type: 'LAB',
      id: lab.id
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="search-wrapper">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索实验室"
          prefix-icon="Search"
          class="apple-search"
        />
      </div>
      <el-button v-if="(userStore.userInfo as any)?.role !== 'STUDENT'" type="primary" circle class="add-btn" @click="handleAdd">
        <el-icon><Plus /></el-icon>
      </el-button>
    </div>

    <div class="ios-list">
      <div v-for="item in tableData" :key="item.id" class="list-item" @click="handleItemClick(item)">
        <div class="item-content">
          <div class="item-main">
            <div class="item-title">{{ item.labName }}</div>
            <div class="item-subtitle">{{ item.location }} • {{ item.capacity }} 座位</div>
          </div>
          <div class="item-status">
            <span class="status-tag" :class="item.status.toLowerCase()">
              {{ item.status === 'IDLE' ? '空闲' : (item.status === 'MAINTENANCE' ? '维护中' : item.status) }}
            </span>
            <div class="edit-action" v-if="(userStore.userInfo as any)?.role === 'ADMIN'">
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

    <!-- Create/Edit Lab Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑实验室' : '创建新实验室'"
      width="500px"
      class="apple-dialog"
      align-center
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item label="实验室名称" prop="labName">
          <el-input v-model="form.labName" placeholder="例如：物理实验室 101" class="apple-input" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="例如：C楼 204室" class="apple-input" />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="容量" prop="capacity" style="flex: 1">
            <el-input-number v-model="form.capacity" :min="1" :max="500" class="w-100" />
          </el-form-item>
          <el-form-item label="状态" prop="status" style="flex: 1">
            <el-select v-model="form.status" class="w-100">
              <el-option label="空闲" value="IDLE" />
              <el-option label="维护中" value="MAINTENANCE" />
            </el-select>
          </el-form-item>
        </div>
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
  background-color: #E5E5EA; /* System Gray 5 */
  border-radius: 10px;
  box-shadow: none !important;
}

.add-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  box-shadow: 0 4px 12px rgba(0, 122, 255, 0.3);
}

/* iOS List Style */
.ios-list {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}

.list-item {
  padding-left: 16px;
  background: white;
  transition: background-color 0.2s;
  cursor: pointer;
}

.list-item:hover {
  background-color: #F2F2F7;
}

.list-item:last-child .item-content {
  border-bottom: none;
}

.item-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 16px 16px 0;
  border-bottom: 1px solid #E5E5EA;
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

.status-tag {
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 100px;
  text-transform: uppercase;
}

.status-tag.idle {
  background: #E8F5E9;
  color: #34C759; /* System Green */
}

.status-tag.using {
  background: #E3F2FD;
  color: #007AFF; /* System Blue */
}

.status-tag.maintenance {
  background: #FFEBEE;
  color: #FF3B30; /* System Red */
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
