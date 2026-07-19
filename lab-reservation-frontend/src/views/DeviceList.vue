<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { Search, Plus, Monitor, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'

const userStore = useUserStore()

interface Device {
  id: number
  deviceName: string
  labId: number
  status: string
  spec: string
}

interface Lab {
  id: number
  labName: string
}

const tableData = ref<Device[]>([])
const labs = ref<Lab[]>([])
const searchKeyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const loading = ref(false)

const form = ref({
  id: undefined,
  deviceName: '',
  labId: '',
  spec: '',
  status: 'IDLE'
})

const rules = {
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  labId: [{ required: true, message: '请选择所属实验室', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const fetchData = async () => {
  try {
    const res = await request.get('/devices')
    tableData.value = res as any
  } catch (error) {
    console.error(error)
  }
}

const fetchLabs = async () => {
  try {
    const res = await request.get('/labs')
    labs.value = res as any
  } catch (error) {
    console.error(error)
  }
}

const handleAdd = () => {
  isEdit.value = false
  fetchLabs()
  form.value = {
    id: undefined,
    deviceName: '',
    labId: '',
    spec: '',
    status: 'IDLE'
  }
  dialogVisible.value = true
}

const handleEdit = (item: any) => {
  isEdit.value = true
  fetchLabs()
  form.value = { ...item }
  dialogVisible.value = true
}

const handleDelete = async (item: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这个设备吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/devices/${item.id}`)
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
          await request.put('/devices', form.value)
          ElMessage.success('设备更新成功')
        } else {
          await request.post('/devices', form.value)
          ElMessage.success('设备创建成功')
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

const getLabName = (labId: number) => {
  const lab = labs.value.find(l => l.id === labId)
  return lab ? lab.labName : '未知实验室'
}

import { useRouter } from 'vue-router'

const router = useRouter()

// ...

const handleItemClick = (device: any) => {
  router.push({
    path: '/dashboard/reservations',
    query: {
      type: 'DEVICE',
      id: device.id
    }
  })
}

onMounted(() => {
  fetchData()
  fetchLabs()
})
</script>

<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="search-wrapper">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索设备"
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
        <div class="item-icon">
          <el-icon color="white" :size="20"><Monitor /></el-icon>
        </div>
        <div class="item-content">
          <div class="item-main">
            <div class="item-title">{{ item.deviceName }}</div>
            <div class="item-subtitle">{{ getLabName(item.labId) }} • {{ item.spec || '无规格描述' }}</div>
          </div>
          <div class="item-status">
            <span class="status-tag" :class="item.status.toLowerCase()">
              {{ item.status === 'IDLE' ? '空闲' : (item.status === 'MAINTENANCE' ? '维护中' : (item.status === 'USING' ? '使用中' : item.status)) }}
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

    <!-- Create/Edit Device Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑设备' : '添加新设备'"
      width="500px"
      class="apple-dialog"
      align-center
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="form.deviceName" placeholder="例如：示波器 A1" class="apple-input" />
        </el-form-item>
        <el-form-item label="所属实验室" prop="labId">
          <el-select v-model="form.labId" placeholder="选择实验室" class="w-100 apple-select">
            <el-option
              v-for="lab in labs"
              :key="lab.id"
              :label="lab.labName"
              :value="lab.id"
            />
          </el-select>
        </el-form-item>
        <div class="form-row">
          <el-form-item label="规格/型号" prop="spec" style="flex: 1">
            <el-input v-model="form.spec" placeholder="例如：Tektronix TBS1000" class="apple-input" />
          </el-form-item>
          <el-form-item label="状态" prop="status" style="flex: 1">
            <el-select v-model="form.status" class="w-100">
              <el-option label="空闲" value="IDLE" />
              <el-option label="使用中" value="USING" />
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
  background: #5856D6; /* System Indigo */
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

.status-tag {
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 100px;
  text-transform: uppercase;
}

.status-tag.idle {
  background: #E8F5E9;
  color: #34C759;
}

.status-tag.using {
  background: #E3F2FD;
  color: #007AFF;
}

.status-tag.maintenance {
  background: #FFEBEE;
  color: #FF3B30;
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
