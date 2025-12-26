<template>
  <div class="holiday-approval">
    <el-row :gutter="20">
      <!-- 左侧：高级查询 -->
      <el-col :span="8">
        <el-card class="search-card">
          <template #header>
            <div class="card-header">
              <el-icon><Search /></el-icon>
              <span>高级查询</span>
            </div>
          </template>

          <el-form :model="queryForm" label-position="top" size="default">
            <el-form-item label="请假类型">
              <el-select v-model="queryForm.type" placeholder="请选择类型" clearable style="width: 100%">
                <el-option label="事假" :value="0" />
                <el-option label="产假" :value="1" />
                <el-option label="病假" :value="2" />
                <el-option label="婚假" :value="3" />
                <el-option label="丧假" :value="4" />
              </el-select>
            </el-form-item>

            <el-form-item label="申请人">
              <el-input 
                v-model="queryForm.username" 
                placeholder="请输入申请人姓名" 
                clearable
                maxlength="20"
              >
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item label="开始日期">
              <el-date-picker 
                v-model="queryForm.startDate" 
                type="date" 
                placeholder="选择开始日期" 
                style="width: 100%;" 
                value-format="YYYY-MM-DD"
                clearable
              />
            </el-form-item>

            <el-form-item label="结束日期">
              <el-date-picker 
                v-model="queryForm.endDate" 
                type="date" 
                placeholder="选择结束日期" 
                style="width: 100%;" 
                value-format="YYYY-MM-DD"
                clearable
              />
            </el-form-item>

            <el-form-item label="关键词搜索">
              <el-input 
                v-model="queryForm.keyword" 
                placeholder="请输入请假原因关键词" 
                clearable
                maxlength="50"
              >
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleSearch" style="width: 100%;">
                <el-icon><Search /></el-icon> 查询
              </el-button>
              <el-button @click="handleResetQuery" style="width: 100%; margin-top: 10px; margin-left: 0;">
                <el-icon><Refresh /></el-icon> 重置
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 右侧：审批列表 -->
      <el-col :span="16">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><Document /></el-icon>
                <span>请假审批</span>
                <el-tag size="small" type="info">{{ tableData.length }} 条</el-tag>
              </div>
            </div>
          </template>

          <!-- 快捷筛选 -->
          <div class="quick-filter">
            <span class="filter-label">状态筛选：</span>
            <el-radio-group v-model="currentFilter" size="small" @change="handleFilterChange">
              <el-radio-button label="all">全部</el-radio-button>
              <el-radio-button :label="0">待审批</el-radio-button>
              <el-radio-button :label="1">已同意</el-radio-button>
              <el-radio-button :label="2">已驳回</el-radio-button>
            </el-radio-group>
          </div>

          <el-table :data="paginatedData" border stripe v-loading="loading" style="width: 100%;">
            <el-table-column prop="id" label="ID" width="60" align="center" />
            <el-table-column prop="username" label="申请人" width="100" align="center">
              <template #default="{ row }">{{ row.username || '-' }}</template>
            </el-table-column>
            <el-table-column label="类型" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)" size="small">{{ getTypeText(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="开始时间" width="150">
              <template #default="{ row }">{{ row.starttime?.substring(0, 16) }}</template>
            </el-table-column>
            <el-table-column label="结束时间" width="150">
              <template #default="{ row }">{{ row.endtime?.substring(0, 16) }}</template>
            </el-table-column>
            <el-table-column prop="reason" label="原因" min-width="120" show-overflow-tooltip />
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.state === 0" type="warning">待审批</el-tag>
                <el-tag v-else-if="row.state === 1" type="success">已同意</el-tag>
                <el-tag v-else-if="row.state === 2" type="danger">已驳回</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160" align="center" fixed="right">
              <template #default="{ row }">
                <template v-if="row.state === 0">
                  <el-button type="success" size="small" text @click="handleApproval(row)">
                    <el-icon><Check /></el-icon> 同意
                  </el-button>
                  <el-button type="danger" size="small" text @click="handleReject(row)">
                    <el-icon><Close /></el-icon> 驳回
                  </el-button>
                </template>
                <span v-else style="color: #c0c4cc;">已处理</span>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              :total="tableData.length"
              layout="total, sizes, prev, pager, next"
              small
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 审批弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px">
      <el-descriptions :column="1" border size="small">
        <el-descriptions-item label="申请人">{{ approvalForm.username }}</el-descriptions-item>
        <el-descriptions-item label="类型">
          <el-tag :type="getTypeTagType(approvalForm.type)" size="small">{{ getTypeText(approvalForm.type) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="时间">{{ approvalForm.starttime?.substring(0,16) }} ~ {{ approvalForm.endtime?.substring(0,16) }}</el-descriptions-item>
        <el-descriptions-item label="原因">{{ approvalForm.reason }}</el-descriptions-item>
      </el-descriptions>
      <el-form style="margin-top: 20px;">
        <el-form-item label="审批意见">
          <el-input 
            type="textarea" 
            v-model="approvalForm.remark" 
            :rows="3" 
            :placeholder="isReject ? '请填写驳回原因（必填）' : '请输入审批意见（可选）'"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button :type="isReject ? 'danger' : 'success'" @click="submitApproval">
          {{ isReject ? '确认驳回' : '确认同意' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Document, Check, Close } from '@element-plus/icons-vue'
import { getToken } from '@/utils/cookieData.js'
import axios from '@/utils/request.js'

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isReject = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const currentFilter = ref('all')

const queryForm = reactive({ type: null, username: '', state: null, startDate: '', endDate: '', keyword: '' })
const approvalForm = reactive({ id: null, username: '', type: null, starttime: '', endtime: '', reason: '', remark: '' })

const dialogTitle = computed(() => isReject.value ? '驳回申请' : '同意申请')

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return tableData.value.slice(start, start + pageSize.value)
})

const getTypeText = (type) => ({ 0: '事假', 1: '产假', 2: '病假', 3: '婚假', 4: '丧假' }[type] || '未知')
const getTypeTagType = (type) => ({ 0: 'primary', 1: 'success', 2: 'warning', 3: 'danger', 4: 'info' }[type] || 'info')

const loadApprovalHolidays = () => {
  loading.value = true
  const queryData = {}
  
  if (queryForm.type !== null && queryForm.type !== undefined) queryData.type = queryForm.type
  if (queryForm.username) queryData.username = queryForm.username
  
  // 状态查询：根据 currentFilter 或 queryForm.state 确定
  if (currentFilter.value === 'all') {
    queryData.state = -1  // 查询全部
  } else if (currentFilter.value !== null && currentFilter.value !== undefined) {
    queryData.state = currentFilter.value  // 查询具体状态
  } else if (queryForm.state === null) {
    queryData.state = -1  // 查询全部
  } else if (queryForm.state !== undefined) {
    queryData.state = queryForm.state  // 查询具体状态
  }
  // 如果 state 是 undefined，则不传递，后端默认查询待审批
  
  if (queryForm.startDate) queryData.startDate = queryForm.startDate
  if (queryForm.endDate) queryData.endDate = queryForm.endDate
  if (queryForm.keyword) queryData.keyword = queryForm.keyword

  axios({
    url: '/leave/holiday/selectMyApprovalHolidays',
    method: 'post',
    data: queryData,
    headers: { 'Content-Type': 'application/json', 'X-Token': getToken() }
  }).then(res => {
    tableData.value = Array.isArray(res) ? res : []
    currentPage.value = 1
  }).catch(() => ElMessage.error('加载失败')).finally(() => loading.value = false)
}

const handleFilterChange = (val) => {
  if (val === 'all') {
    queryForm.state = null
  } else {
    queryForm.state = val
  }
  loadApprovalHolidays()
}

const handleSearch = () => {
  // 同步 currentFilter 和 queryForm.state
  if (queryForm.state === null) {
    currentFilter.value = 'all'
  } else if (queryForm.state !== undefined) {
    currentFilter.value = queryForm.state
  }
  loadApprovalHolidays()
}

const handleResetQuery = () => {
  Object.assign(queryForm, { type: null, username: '', state: null, startDate: '', endDate: '', keyword: '' })
  currentFilter.value = 'all'
  loadApprovalHolidays()
}

const handleApproval = (row) => {
  isReject.value = false
  Object.assign(approvalForm, { id: row.id, username: row.username, type: row.type, starttime: row.starttime, endtime: row.endtime, reason: row.reason, remark: '' })
  dialogVisible.value = true
}

const handleReject = (row) => {
  isReject.value = true
  Object.assign(approvalForm, { id: row.id, username: row.username, type: row.type, starttime: row.starttime, endtime: row.endtime, reason: row.reason, remark: '' })
  dialogVisible.value = true
}

const submitApproval = () => {
  if (isReject.value && !approvalForm.remark?.trim()) {
    ElMessage.warning('驳回时请填写审批意见')
    return
  }

  axios({
    url: '/leave/holiday/handleApproval',
    method: 'post',
    data: { id: approvalForm.id, state: isReject.value ? 2 : 1, remark: approvalForm.remark },
    headers: { 'X-Token': getToken(), 'Content-Type': 'application/json' }
  }).then(res => {
    if (res?.result === 'success') {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      loadApprovalHolidays()
    } else {
      ElMessage.error(res?.message || '操作失败')
    }
  })
}

onMounted(() => loadApprovalHolidays())
</script>

<style scoped>
.holiday-approval {
  padding: 20px;
  min-height: calc(100vh - 84px);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.card-header .el-icon {
  font-size: 18px;
  color: #409eff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.quick-filter {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 6px;
}

.filter-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
