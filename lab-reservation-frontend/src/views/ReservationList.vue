<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '../utils/request'
import { Search, Plus, Calendar, Check, Close, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'

const route = useRoute()
const userStore = useUserStore()

interface Reservation {
  id: number
  userId: number
  resourceType: string
  resourceId: number
  resourceName?: string
  startTime: string
  endTime: string
  status: string
}

interface Lab {
  id: number
  labName: string
  location: string
}

const tableData = ref<Reservation[]>([])
const searchKeyword = ref('')
const dialogVisible = ref(false)
const loading = ref(false)
const formRef = ref()
const labs = ref<Lab[]>([])
const devices = ref<any[]>([])

const form = ref({
  resourceType: 'LAB',
  resourceId: '',
  dateRange: [] as string[],
  status: 'PENDING'
})

const rules = {
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }],
  resourceId: [{ required: true, message: '请选择资源', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择时间范围', trigger: 'change' }]
}

const fetchData = async () => {
  try {
    const res = await request.get('/reservations')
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

const fetchDevices = async () => {
  try {
    const res = await request.get('/devices')
    devices.value = res as any
  } catch (error) {
    console.error(error)
  }
}

const handleAdd = () => {
  fetchLabs()
  fetchDevices()
  dialogVisible.value = true
}

const submitForm = async (formEl: any) => {
  if (!formEl) return
  await formEl.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        const [startTime, endTime] = form.value.dateRange
        const userId = (userStore.userInfo as any)?.id || 1
        await request.post('/reservations', {
          userId: userId,
          resourceType: form.value.resourceType,
          resourceId: form.value.resourceId,
          reserveType: 'SINGLE',
          startTime,
          endTime,
          status: 'PENDING'
        })
        ElMessage.success('预约创建成功')
        dialogVisible.value = false
        fetchData()
        form.value = {
          resourceType: 'LAB',
          resourceId: '',
          dateRange: [],
          status: 'PENDING'
        }
      } catch (error) {
        console.error(error)
        ElMessage.error('预约创建失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleAudit = async (id: number, status: string) => {
  try {
    await request.post(`/reservations/${id}/audit`, {
      status,
      remark: 'Admin audit'
    })
    ElMessage.success(status === 'APPROVED' ? '已批准' : '已拒绝')
    fetchData()
  } catch (error) {
    console.error(error)
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这条预约记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/reservations/${id}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('删除失败')
    }
  }
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

onMounted(async () => {
  await fetchData()
  await fetchLabs()
  
  if (route.query.type && route.query.id) {
    const type = route.query.type as string
    const id = parseInt(route.query.id as string)
    
    // Support pre-filling both LAB and DEVICE
    form.value.resourceType = type
    await fetchDevices() // Ensure devices are loaded if type is DEVICE
    form.value.resourceId = id.toString()
    dialogVisible.value = true
    
    // Clear query params to avoid re-opening on reload? 
    // Usually handled by router.replace but might not be strictly necessary here.
  }
})
</script>

<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="search-wrapper">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索预约"
          prefix-icon="Search"
          class="apple-search"
        />
      </div>
      <el-button type="primary" circle class="add-btn" @click="handleAdd">
        <el-icon><Plus /></el-icon>
      </el-button>
    </div>

    <div class="ios-list">
      <div v-for="item in tableData" :key="item.id" class="list-item">
        <div class="item-icon">
          <el-icon color="white" :size="20"><Calendar /></el-icon>
        </div>
        <div class="item-content">
          <div class="item-main">
            <div class="item-title">{{ item.resourceName || (item.resourceType + ' #' + item.resourceId) }}</div>
            <div class="item-subtitle">{{ formatDate(item.startTime) }} - {{ formatDate(item.endTime) }}</div>
          </div>
          <div class="item-status">
            <span class="status-text" :class="item.status.toLowerCase()">
              {{ 
                item.status === 'PENDING' ? '待审核' : 
                (item.status === 'APPROVED' ? '已批准' : 
                (item.status === 'CANCELED' ? '已取消' : item.status)) 
              }}
            </span>
            <div v-if="(userStore.userInfo as any)?.role === 'ADMIN' && item.status === 'PENDING'" class="audit-actions">
              <el-button type="success" circle size="small" @click.stop="handleAudit(item.id, 'APPROVED')">
                <el-icon><Check /></el-icon>
              </el-button>
              <el-button type="danger" circle size="small" @click.stop="handleAudit(item.id, 'CANCELED')">
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
            <div class="delete-action" v-if="(userStore.userInfo as any)?.role === 'ADMIN' || (userStore.userInfo as any)?.id === item.userId">
               <el-button type="danger" circle size="small" @click.stop="handleDelete(item.id)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Create Reservation Dialog -->
    <el-dialog
      v-model="dialogVisible"
      title="新预约"
      width="500px"
      class="apple-dialog"
      align-center
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item label="资源类型" prop="resourceType">
          <el-radio-group v-model="form.resourceType" class="w-100">
            <el-radio-button label="LAB">实验室</el-radio-button>
            <el-radio-button label="DEVICE">设备</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="form.resourceType === 'LAB' ? '选择实验室' : '选择设备'" prop="resourceId">
          <el-select v-model="form.resourceId" :placeholder="form.resourceType === 'LAB' ? '请选择一个实验室' : '请选择一个设备'" class="w-100 apple-select">
            <template v-if="form.resourceType === 'LAB'">
              <el-option
                v-for="lab in labs"
                :key="lab.id"
                :label="lab.labName + ' (' + lab.location + ')'"
                :value="lab.id"
              />
            </template>
            <template v-else>
              <el-option
                v-for="device in devices"
                :key="device.id"
                :label="device.deviceName + ' (' + device.spec + ')'"
                :value="device.id"
              />
            </template>
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围" prop="dateRange">
          <el-date-picker
            v-model="form.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            class="w-100 apple-date-picker"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false" class="cancel-btn">取消</el-button>
          <el-button type="primary" @click="submitForm(formRef)" :loading="loading" class="confirm-btn">
            预约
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
  background: #FF9500; /* System Orange */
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

.item-status {
  display: flex;
  align-items: center;
}

.status-text {
  font-size: 15px;
  color: #86868B;
}

.status-text.approved {
  color: #34C759;
}

.status-text.pending {
  color: #FF9500;
}

.status-text.canceled {
  color: #FF3B30;
}

.audit-actions {
  display: flex;
  gap: 8px;
  margin-left: 12px;
}

.delete-action {
  margin-left: 8px;
}

/* Dialog Styles */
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
