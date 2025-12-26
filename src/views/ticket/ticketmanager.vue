<template>
  <div class="ticket-management">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>订票管理系统</span>
        </div>
      </template>
      
      <!-- 查询条件 -->
      <el-form :model="queryForm" label-width="80px" class="query-form">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="始发站">
              <el-input v-model="queryForm.startstation" placeholder="请输入始发站" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="终点站">
              <el-input v-model="queryForm.endstation" placeholder="请输入终点站" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="车次">
              <el-input v-model="queryForm.checi" placeholder="请输入车次" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="日期">
              <el-date-picker
                v-model="queryForm.starttime"
                type="date"
                placeholder="请选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="座位类型">
              <el-select v-model="queryForm.sitetype" placeholder="请选择座位类型" clearable style="width: 100%">
                <el-option
                  v-for="item in seatTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="18" class="query-buttons">
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button @click="resetQuery">重置</el-button>
         
          </el-col>
        </el-row>
      </el-form>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="startstation" label="始发站" />
        <el-table-column prop="endstation" label="终点站" />
        <el-table-column prop="checi" label="车次" />
        <el-table-column prop="starttime" label="日期" width="120">
          <template #default="scope">{{ formatDate(scope.row.starttime) }}</template>
        </el-table-column>
        <el-table-column prop="sitetype" label="座位类型" width="120">
        </el-table-column>
         <el-table-column prop="username" label="用户" width="120">
        </el-table-column>
          <el-table-column prop="state" label="状态" width="120">
            <template #default="scope">
              <el-tag v-if="scope.row.state === 0" type="info">未处理</el-tag>
               <el-tag v-else-if="scope.row.state === 1" type="success">已接收</el-tag>
                <el-tag v-else-if="scope.row.state === 2" type="danger">已驳回</el-tag>
            </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="acceptOrder(scope.row)" :disabled="scope.row.state !== 0">接收</el-button>
            <el-button size="small" type="danger" @click="boHuiOrder(scope.row)" :disabled="scope.row.state !== 0">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        class="pagination"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      />
    </el-card>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="始发站" prop="startstation">
          <el-input v-model="form.startstation" placeholder="请输入始发站" />
        </el-form-item>
        <el-form-item label="终点站" prop="endstation">
          <el-input v-model="form.endstation" placeholder="请输入终点站" />
        </el-form-item>
        <el-form-item label="车次" prop="checi">
          <el-input v-model="form.checi" placeholder="请输入车次" />
        </el-form-item>
        <el-form-item label="日期" prop="starttime">
          <el-date-picker
            v-model="form.starttime"
            type="date"
            placeholder="请选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="座位类型" prop="sitetype">
          <el-select v-model="form.sitetype" placeholder="请选择座位类型" style="width: 100%">
            <el-option
              v-for="item in seatTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request.js'

// 座位类型选项
const seatTypeOptions = [
  { value: '一等座', label: '一等座' },
  { value: '二等座', label: '二等座' },
  { value: '三等座', label: '三等座' },
  { value: '卧铺', label: '卧铺' }
]

// 查询表单
const queryForm = reactive({
  startstation: '',
  endstation: '',
  checi: '',
  starttime: '',
  sitetype: ''
})

// 表格数据
const tableData = ref([])
const rawData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

// 表单数据
const form = reactive({
  id: null,
  startstation: '',
  endstation: '',
  checi: '',
  starttime: '',
  sitetype: '',
  state: 0,
  version: null
})

// 表单验证规则
const rules = {
  startstation: [
    { required: true, message: '请输入始发站', trigger: 'blur' }
  ],
  endstation: [
    { required: true, message: '请输入终点站', trigger: 'blur' }
  ],
  checi: [
    { required: true, message: '请输入车次', trigger: 'blur' }
  ],
  starttime: [
    { required: true, message: '请选择日期', trigger: 'change' }
  ],
  sitetype: [
    { required: true, message: '请选择座位类型', trigger: 'change' }
  ]
}

const formRef = ref()

// 接收订单
const acceptOrder = (row) => { 
  if (row.state !== 0) {
    ElMessage.warning('该记录已处理')
    return
  }
  axios(
    {
      url:'order/ticket/saveOrUpdateInfo',
      method: 'post',
      params: {
        id: row.id,
        version: row.version,
        state: 1
      }
    }
  ).then((res) => { 
    if(res.result=='success'){
      ElMessage.success('处理成功')
      getAllData()
    }else{
      ElMessage.error(res.msg || '处理失败')
    }
  })
}

// 驳回订单（修改状态为2）
const boHuiOrder = (row) => {
  if (row.state !== 0) {
    ElMessage.warning('该记录已处理')
    return
  }
  axios({
    url: 'order/ticket/saveOrUpdateInfo',
    method: 'post',
    params: {
      id: row.id,
      version: row.version,
      state: 2 // 驳回状态
    }
  }).then((res) => {
    if(res.result=='success'){
      ElMessage.success('驳回成功')
      getAllData() // 刷新表格
    }else{
      ElMessage.error(res.msg || '驳回失败')
    }
  }).catch(() => {
    ElMessage.error('驳回失败')
  })
}


// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  const d = typeof date === 'string' ? date : new Date(date).toISOString()
  return d.slice(0, 10)
}

// 查询+分页
const applyFilter = () => {
  const filtered = (rawData.value || []).filter(item => {
    const startDate = formatDate(item.starttime)
    return (
      (!queryForm.startstation || (item.startstation || '').includes(queryForm.startstation)) &&
      (!queryForm.endstation || (item.endstation || '').includes(queryForm.endstation)) &&
      (!queryForm.checi || (item.checi || '').includes(queryForm.checi)) &&
      (!queryForm.starttime || startDate === queryForm.starttime) &&
      (!queryForm.sitetype || item.sitetype === queryForm.sitetype)
    )
  })
  total.value = filtered.length
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  tableData.value = filtered.slice(start, end)
}

// 查询按钮
const handleQuery = () => {
  currentPage.value = 1
  applyFilter()
}

// 重置查询
const resetQuery = () => {
  queryForm.startstation = ''
  queryForm.endstation = ''
  queryForm.checi = ''
  queryForm.starttime = ''
  queryForm.sitetype = ''
  currentPage.value = 1
  applyFilter()
}

// 新增订票
const handleAdd = () => {
  dialogTitle.value = '新增订票'
  isEdit.value = false
  Object.assign(form,{
    id: null,
    startstation: '',
    endstation: '',
    checi: '',
    starttime: '',
    sitetype: '',
    state: 0,
    version: null
  })
  dialogVisible.value = true
}

// 编辑订票
const handleEdit = (row) => {
  dialogTitle.value = '编辑订票'
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    startstation: row.startstation,
    endstation: row.endstation,
    checi: row.checi,
    starttime: formatDate(row.starttime),
    sitetype: row.sitetype,
    state: row.state ?? 0,
    version: row.version ?? null
  })
  dialogVisible.value = true
}

// 提交表单
const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      axios(
         { 
        url: 'order/ticket/saveOrUpdateInfo',
        method: 'post',
        params: { //请求参数
          id: form.id,
          startstation: form.startstation,
          endstation: form.endstation,
          checi: form.checi,
          starttime: form.starttime,
          sitetype: form.sitetype,
          state: form.state,
          version: form.version
        } 
      }
    ).then((res) => { //网络访问成功
      if(res.result=='success'){
          ElMessage.success(isEdit.value ? '更新成功' : '新增成功！');
          dialogVisible.value = false
          //刷新数据
          getAllData()
       }else{
           ElMessage.error(res.msg || "操作失败！");
       }
    }).catch(() => { //网络访问失败
           ElMessage.error("操作失败,请检查网络是否畅通！");
    })

    }
  })
}

// 关闭对话框
const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: null,
    startstation: '',
    endstation: '',
    checi: '',
    starttime: '',
    sitetype: '',
    state: 0,
    version: null
  })
}

// 分页相关
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  applyFilter()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  applyFilter()
}

// 组件挂载时获取数据
onMounted(() => {
  // 获取当前用户的所有数据
  getAllData()
})
const getAllData = () => { 
  //使用axios发送请求，获取所有用户数据
  loading.value = true
  axios(
    { 
      url: 'order/ticket/selectAllInfosForManager',
      method: 'post',
      params: { //请求参数
      
      } 
    }
  ).then((res) => { //网络访问成功
      rawData.value = res || []
      currentPage.value = 1
      applyFilter()
  }).catch(()=>{
    ElMessage.error('获取订票数据失败')
  }).finally(()=>{
    loading.value=false
  })
}
</script>

<style scoped>
.ticket-management {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: 100vh;
}

.query-form {
  margin-bottom: 20px;
}

.query-buttons {
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}
</style>