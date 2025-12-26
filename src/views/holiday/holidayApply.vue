<template>
  <div class="holiday-apply">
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

            <el-form-item label="审批状态">
              <el-select v-model="queryForm.state" placeholder="请选择状态" clearable style="width: 100%">
                <el-option label="待审批" :value="0" />
                <el-option label="已通过" :value="1" />
                <el-option label="已驳回" :value="2" />
              </el-select>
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

      <!-- 右侧：记录列表 -->
      <el-col :span="16">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><List /></el-icon>
                <span>我的请假记录</span>
                <el-tag size="small" type="info">{{ tableData.length }} 条</el-tag>
              </div>
              <div class="header-right">
                <el-button type="primary" @click="showFormDialog = true">
                  <el-icon><Plus /></el-icon> 新建申请
                </el-button>
              </div>
            </div>
          </template>

          <!-- 快捷筛选 -->
          <div class="quick-filter">
            <span class="filter-label">状态筛选：</span>
            <el-radio-group v-model="queryForm.state" size="small" @change="loadMyHolidays">
              <el-radio-button :label="null">全部</el-radio-button>
              <el-radio-button :label="0">待审批</el-radio-button>
              <el-radio-button :label="1">已通过</el-radio-button>
              <el-radio-button :label="2">已驳回</el-radio-button>
            </el-radio-group>
          </div>

          <el-table :data="paginatedData" border stripe v-loading="loading" style="width: 100%;">
            <el-table-column label="类型" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)" size="small">
                  {{ getTypeText(row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="开始时间" width="160">
              <template #default="{ row }">{{ row.starttime?.substring(0, 16) }}</template>
            </el-table-column>
            <el-table-column label="结束时间" width="160">
              <template #default="{ row }">{{ row.endtime?.substring(0, 16) }}</template>
            </el-table-column>
            <el-table-column prop="reason" label="原因" min-width="150" show-overflow-tooltip />
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.state === 0" type="warning">待审批</el-tag>
                <el-tag v-else-if="row.state === 1" type="success">已通过</el-tag>
                <el-tag v-else-if="row.state === 2" type="danger">已驳回</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center" fixed="right">
              <template #default="{ row }">
                <template v-if="row.state === 0">
                  <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
                  <el-button link type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
                </template>
                <span v-else style="color: #c0c4cc;">--</span>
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

    <!-- 新建/编辑申请弹窗 -->
    <el-dialog v-model="showFormDialog" :title="isEdit ? '编辑请假' : '新建申请'" width="500px" align-center>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="请假类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="事假" :value="0" />
            <el-option label="产假" :value="1" />
            <el-option label="病假" :value="2" />
            <el-option label="婚假" :value="3" />
            <el-option label="丧假" :value="4" />
          </el-select>
        </el-form-item>

        <el-form-item label="开始时间" prop="starttime">
          <el-date-picker
            v-model="form.starttime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%;"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>

        <el-form-item label="结束时间" prop="endtime">
          <el-date-picker
            v-model="form.endtime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%;"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>

        <el-form-item label="请假原因" prop="reason">
          <el-input 
            type="textarea" 
            v-model="form.reason" 
            :rows="4" 
            placeholder="请详细说明请假原因..."
            maxlength="500" 
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleFormReset">取消</el-button>
        <el-button type="primary" @click="handleSubmit">
          {{ isEdit ? '更新申请' : '提交申请' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, List, Plus, Check } from '@element-plus/icons-vue'
import axios from '@/utils/request.js'
import { getToken } from '@/utils/cookieData.js'

const tableData = ref([])
const loading = ref(false)
const formRef = ref()
const isEdit = ref(false)
const showFormDialog = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)

const form = reactive({ id: null, type: null, starttime: '', endtime: '', reason: '' })
const queryForm = reactive({ type: null, state: null, startDate: '', endDate: '', keyword: '' })

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  starttime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endtime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入原因', trigger: 'blur' }]
}

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return tableData.value.slice(start, start + pageSize.value)
})

const getTypeText = (type) => ({ 0: '事假', 1: '产假', 2: '病假', 3: '婚假', 4: '丧假' }[type] || '未知')
const getTypeTagType = (type) => ({ 0: 'primary', 1: 'success', 2: 'warning', 3: 'danger', 4: 'info' }[type] || 'info')

const loadMyHolidays = () => {
  loading.value = true
  const queryData = {}
  if (queryForm.type !== null && queryForm.type !== undefined) queryData.type = queryForm.type
  if (queryForm.state !== null && queryForm.state !== undefined) queryData.state = queryForm.state
  if (queryForm.startDate) queryData.startDate = queryForm.startDate
  if (queryForm.endDate) queryData.endDate = queryForm.endDate
  if (queryForm.keyword) queryData.keyword = queryForm.keyword

  axios({
    url: '/leave/holiday/selectMyApplyHolidays',
    method: 'post',
    data: queryData,
    headers: { 'Content-Type': 'application/json', 'X-Token': getToken() }
  }).then(res => {
    tableData.value = Array.isArray(res) ? res : []
    currentPage.value = 1
  }).catch(() => ElMessage.error('加载失败')).finally(() => loading.value = false)
}

const handleSearch = () => {
  loadMyHolidays()
}

const handleResetQuery = () => {
  Object.assign(queryForm, { type: null, state: null, startDate: '', endDate: '', keyword: '' })
  loadMyHolidays()
}

const handleSubmit = () => {
  formRef.value.validate(valid => {
    if (valid) {
      axios({
        url: '/leave/holiday/saveOrUpdateInfo',
        method: 'post',
        data: { id: isEdit.value ? form.id : null, type: form.type, starttime: form.starttime, endtime: form.endtime, reason: form.reason },
        headers: { 'Content-Type': 'application/json', 'X-Token': getToken() }
      }).then(res => {
        if (res.result === 'success') {
          ElMessage.success(isEdit.value ? '修改成功' : '提交成功')
          handleFormReset()
          loadMyHolidays()
        } else {
          ElMessage.error(res.message || '操作失败')
        }
      })
    }
  })
}

const handleFormReset = () => {
  formRef.value?.resetFields()
  Object.assign(form, { id: null, type: null, starttime: '', endtime: '', reason: '' })
  isEdit.value = false
  showFormDialog.value = false
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { id: row.id, type: row.type, starttime: row.starttime, endtime: row.endtime, reason: row.reason })
  showFormDialog.value = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除此记录？', '提示', { type: 'warning' }).then(() => {
    axios({
      url: '/leave/holiday/deleteInfoByid',
      method: 'get',
      params: { id },
      headers: { 'X-Token': getToken() }
    }).then(res => {
      if (res.result === 'success') {
        ElMessage.success('删除成功')
        loadMyHolidays()
      }
    })
  }).catch(() => {})
}

onMounted(() => loadMyHolidays())
</script>

<style scoped>
.holiday-apply {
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

.header-left, .header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.list-card .card-header {
  justify-content: space-between;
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
