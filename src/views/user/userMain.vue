<!-- UserManagement.vue -->
<template>
  <div class="user-management">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleAddUser"><el-icon><Plus /></el-icon> 添加用户</el-button>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-form :model="searchForm" label-width="80px" inline>
          <el-form-item label="账号">
            <el-input v-model="searchForm.account" placeholder="请输入账号" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>  查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 用户列表 -->
      <el-table :data="userList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="账号" />
        <el-table-column prop="beizhu" label="备注信息" />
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
    
    <!-- 用户编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userFormRules"
        label-width="80px"
      >
        <el-form-item label="账号" prop="account">
          <el-input v-model="userForm.account" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="userForm.password" 
            type="password" 
            placeholder="请输入密码"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="备注信息" prop="remark">
          <el-input 
            v-model="userForm.remark" 
            type="textarea" 
            placeholder="请输入备注信息" 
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

// 用户列表数据
const userList = ref([])
const loading = ref(false)

// 搜索表单
const searchForm = reactive({
  account: ''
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

const userFormRef = ref()
// 用户表单数据
const userForm = reactive({
  id: '',
  account: '',
  password: '',
  remark: ''
})

// 表单验证规则
const userFormRules = {
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

// 获取用户列表
const getUserList = () => {
  loading.value = true
  //使用axios发送请求，获取用户列表数据
  axios(
    { 
      url: 'system/user/selectAllInfos',
      method: 'post',
      params: { //请求参数
      
      }
     }
  ).then((res) => { //网络访问成功
      // alert(JSON.stringify(res))
      userList.value = res
      loading.value = false
  }).catch((error) => { //网络访问失败
      ElMessage.error("请检查网络是否畅通！");
      loading.value = false
   })
  
}

// 处理搜索
const handleSearch = () => {
 //axios发送请求，实现用户账号查询
 axios(
    { 
      url: 'system/user/selectAllInfosByWhere',
      method: 'post',
      params: { //请求参数
        name: searchForm.account
      }
     }
  ).then((res) => { //网络访问成功
      // alert(JSON.stringify(res))
      userList.value = res
  }).catch((error) => { //网络访问失败
   })
}

// 重置搜索
const handleReset = () => {
  searchForm.account = ''
  pagination.currentPage = 1
  getUserList()
}

// 处理分页变化
const handleSizeChange = (val) => {
  pagination.pageSize = val
  getUserList()
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
  getUserList()
}

// 添加用户
const handleAddUser = () => {
  dialogTitle.value = '添加用户'
  isEdit.value = false
  dialogVisible.value = true
  // 重置表单
  Object.assign(userForm, {
    id: '',
    account: '',
    password: '',
    remark: ''
  })
}

// 编辑用户
const handleEdit = (row) => {
  dialogTitle.value = '编辑用户'
  isEdit.value = true
  dialogVisible.value = true
  // 使用axios发送请求，实现用户信息查询
  axios(
    { 
      url: 'system/user/selectInfoById',
      method: 'post',
      params: { //请求参数
        id: row.id
      }
     }
  ).then((res) => { //网络访问成功
      // alert(JSON.stringify(res))
      userForm.id=res.id
      userForm.account=res.name
      userForm.password=res.pass
      userForm.remark=res.beizhu
  }).catch((error) => { //网络访问失败
})
 
}

// 删除用户
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除用户 "${row.name}" 吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 使用axios发送请求，实现用户删除
    axios(
      { 
        url: 'system/user/deleteInfoByid',
        method: 'post',
        params: { //请求参数
          id: row.id
        }
       }
    ).then((res) => { //网络访问成功
       if(res.result=='success'){
          ElMessage.success("删除成功！");
          getUserList()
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
  userFormRef.value.validate((valid) => {
    if (valid) {
      if (isEdit.value) {//修改
          axios(
        { 
          url: 'system/user/saveOrUpdateInfo',
          method: 'post',
          params: { //请求参数
            id: userForm.id,
            name: userForm.account,
            beizhu: userForm.remark
          }
         }
      ).then((res) => { //网络访问成功
         if(res.result=='success'){
            ElMessage.success("修改成功！");
            dialogVisible.value = false
            getUserList()
         }else{
             ElMessage.error("修改失败！");
         }
      })
      } else {//新增
      //使用axios发送请求，实现用户添加
      axios(
        { 
          url: 'system/user/saveOrUpdateInfo',
          method: 'post',
          params: { //请求参数
            name: userForm.account,
            pass: userForm.password,
            beizhu: userForm.remark
          }
         }
      ).then((res) => { //网络访问成功
         if(res.result=='success'){
            ElMessage.success("添加成功！");
            dialogVisible.value = false
            getUserList()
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
  userFormRef.value.resetFields()
}

// 组件挂载时获取数据
onMounted(() => {
  getUserList()
})
</script>

<style scoped>
.user-management {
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