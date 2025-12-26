<template>
  <div class="role-management">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="handleAddRole"><el-icon><Plus /></el-icon> 添加角色</el-button>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-form :model="searchForm" label-width="80px" inline>
          <el-form-item label="角色名称">
            <el-input v-model="searchForm.name" placeholder="请输入角色名称" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>  查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 角色列表 -->
      <el-table :data="roleList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="角色名称" />
        <el-table-column prop="remark" label="角色描述" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEdit(scope.row)"><el-icon><Edit /></el-icon> 编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)"><el-icon><Delete /></el-icon> 删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 角色编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form
        ref="roleFormRef"
        :model="roleForm"
        :rules="roleFormRules"
        label-width="80px"
      >
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="roleForm.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色描述" prop="remark">
          <el-input 
            v-model="roleForm.remark" 
            type="textarea" 
            placeholder="请输入角色描述" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '@/utils/request.js'

// 角色列表数据
const roleList = ref([])
const loading = ref(false)

// 搜索表单
const searchForm = reactive({
  name: ''
})

// 分页参数
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

const roleFormRef = ref()
// 角色表单数据
const roleForm = reactive({
  id: '',
  name: '',
  remark: ''
})

// 表单验证规则
const roleFormRules = {
  name: [
    { required: true, message: '请输入角色名称', trigger: 'blur' }
  ]
}

const getRoleList = () => {
  loading.value = true
  axios({ 
    url: 'system/role/selectPage',  // 修正路径：添加/system前缀
    method: 'post', 
    params: {
      page: pagination.currentPage,
      size: pagination.pageSize,
      name: searchForm.name  // 携带搜索条件
    }
  }).then((res) => {
    console.log("后端返回的角色列表数据：", res);
    roleList.value = res.list || [];
    pagination.total = res.total || 0;
    loading.value = false
  }).catch((error) => {
    ElMessage.error("获取角色列表失败：" + error.message);
    loading.value = false
  })
}

// 处理搜索
const handleSearch = () => {
  pagination.currentPage = 1;
  // 直接调用getRoleList即可（已包含搜索条件），无需单独请求
  getRoleList();
}

// 重置搜索
const handleReset = () => {
  searchForm.name = ''
  pagination.currentPage = 1
  getRoleList()
}

// 处理分页变化
const handleSizeChange = (val) => {
  pagination.pageSize = val
  getRoleList()
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
  getRoleList()
}

// 添加角色
const handleAddRole = () => {
  dialogTitle.value = '添加角色'
  isEdit.value = false
  dialogVisible.value = true
  // 重置表单
  Object.assign(roleForm, {
    id: '',
    name: '',
    remark: ''
  })
}

// 编辑角色
const handleEdit = (row) => {
  dialogTitle.value = '编辑角色'
  isEdit.value = true
  dialogVisible.value = true
  axios({ 
    url: 'system/role/selectInfoById',
    method: 'post',
    params: { id: row.id }
  }).then((res) => {
    roleForm.id = res.id
    roleForm.name = res.name
    roleForm.remark = res.remark
  }).catch((error) => {
    ElMessage.error("获取角色信息失败！");
  })
}

// 删除角色
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除角色 "${row.name}" 吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    axios({ 
      url: 'system/role/deleteInfoByid',
      method: 'post',
      params: { id: row.id }
    }).then((res) => {
      if(res.result === 'success'){
        ElMessage.success("删除成功！");
        getRoleList()
      }else{
        ElMessage.error("删除失败！");
      }
    })
  }).catch(() => {
    // 用户取消删除
  })
}

// 提交表单
const handleSubmit = () => {
  roleFormRef.value.validate((valid) => {
    if (valid) {
      if (isEdit.value) {
        // 修改角色
        axios({ 
          url: 'system/role/saveOrUpdateInfo',
          method: 'post',
          params: { 
            id: roleForm.id,
            name: roleForm.name,
            remark: roleForm.remark
          }
        }).then((res) => {
          if(res.result === 'success'){
            ElMessage.success("修改成功！");
            dialogVisible.value = false
            getRoleList()
          }else{
            ElMessage.error("修改失败！");
          }
        })
      } else {
        // 新增角色
        axios({ 
          url: 'system/role/saveOrUpdateInfo',
          method: 'post',
          params: { 
            name: roleForm.name,
            remark: roleForm.remark
          }
        }).then((res) => {
          if(res.result === 'success'){
            ElMessage.success("添加成功！");
            dialogVisible.value = false
            getRoleList()
          }else{
            ElMessage.error("添加失败！");
          }
        })
      }
    }
  })
}

// 关闭对话框
const handleDialogClose = () => {
  roleFormRef.value.resetFields()
}

// 组件挂载时获取数据
onMounted(() => {
  getRoleList()
})
</script>

<style scoped>
.role-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-area {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>