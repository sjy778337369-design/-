<!-- DepartmentManagement.vue -->
<template>
  <div class="department-management">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>部门管理</span>
          <el-button type="primary" @click="handleAdd">新增部门</el-button>
        </div>
      </template>
      
      <!-- 部门列表 -->
      <el-table :data="departmentList" style="width: 100%" border>
        <el-table-column prop="name" label="部门名称" width="180" />
        <el-table-column prop="address" label="地址" width="200" />
        <el-table-column prop="tel" label="电话" width="150" />
        <el-table-column prop="leader" label="负责人" width="120" />
        <el-table-column prop="parentname" label="上级部门" width="150" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button 
              size="small" 
              type="danger" 
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 部门编辑对话框 -->
    <el-dialog 
      :title="dialogTitle" 
      v-model="dialogVisible" 
      width="500px"
      @close="handleClose"
    >
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef" 
        label-width="100px"
      >
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入部门名称" />
        </el-form-item>
        
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入电话" />
        </el-form-item>
        
        <el-form-item label="负责人" prop="manager">
          <el-input v-model="form.manager" placeholder="请输入负责人" />
        </el-form-item>
        
        <el-form-item label="上级部门" prop="parentId">
          <el-select 
            v-model="form.parentId" 
            placeholder="请选择上级部门" 
            clearable
            style="width: 100%"
            :disabled="isHeadquarters"
          >
            <el-option
              v-for="dept in parentDepartments"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
          <div v-if="isHeadquarters" style="color: #909399; font-size: 12px;">总部无法选择上级部门</div>
        </el-form-item>
        
        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="form.remark" 
            type="textarea" 
            placeholder="请输入备注" 
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleClose">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '@/utils/request.js'

// 数据定义
const departmentList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
// 是否为总部（parentid为0或null）
const isHeadquarters = ref(false)

// 表单数据
const form = reactive({
  id: '',
  name: '',
  address: '',
  phone: '',
  manager: '',
  parentId: '',
  remark: ''
})

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入部门名称', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入电话', trigger: 'blur' }
  ],
  manager: [
    { required: true, message: '请输入负责人', trigger: 'blur' }
  ]
}

// 上级部门选项（排除当前编辑的部门）
const parentDepartments = computed(() => {
  if (isEdit.value) {
    return departmentList.value.filter(dept => dept.id !== form.id)
  }
  return departmentList.value
})

const formRef = ref()

// 获取部门列表
const getDepartmentList = () => {
  // 模拟从后端获取数据
  // 实际项目中应替换为 API 调用
  departmentList.value = [
    {
      id: '1',
      name: '技术部',
      address: '北京市朝阳区xxx街道',
      phone: '010-12345678',
      manager: '张三',
      parentId: '',
      parentName: '',
      remark: '负责技术研发'
    },
    {
      id: '2',
      name: '前端开发组',
      address: '北京市朝阳区xxx街道',
      phone: '010-87654321',
      manager: '李四',
      parentId: '1',
      parentName: '技术部',
      remark: '负责前端开发'
    },
    {
      id: '3',
      name: '后端开发组',
      address: '北京市朝阳区xxx街道',
      phone: '010-11111111',
      manager: '王五',
      parentId: '1',
      parentName: '技术部',
      remark: '负责后端开发'
    }
  ]
}

// 新增部门
const handleAdd = () => {
  dialogTitle.value = '新增部门'
  isEdit.value = false
  isHeadquarters.value = false
  dialogVisible.value = true
  //查询上级部门
  getPrarenOrgList()
}
//获取上级部门信息列表
const getPrarenOrgList = () => { 
  //使用axios发送请求，获取所有部门数据
  axios(
    { 
      url: 'system/org/selectAllInfos',
      method: 'post',
      params: { //请求参数
      
      } 
    }
  ).then((res) => { //网络访问成功
      //  alert(JSON.stringify(res))
       departmentList.value = res
  })
}

// 编辑部门
const handleEdit = (row) => {
  dialogTitle.value = '编辑部门'
  isEdit.value = true
  dialogVisible.value = true
  
  // 判断是否为总部（parentid为0或null时为总部）
  isHeadquarters.value = (row.parentid === 0 || row.parentid === null || row.parentid === '')
  
  // 填充表单数据
  Object.keys(form).forEach(key => {
    form[key] = row[key]
  })
  //查询上级部门，不包含当前部门
}

// 删除部门
const handleDelete = (row) => {
  if(row.parentid==0){
    ElMessage.error('不能删除根部门')
    return
  }
  ElMessageBox.confirm(
    `确定要删除部门 "${row.name}" 吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    //使用axios发送请求，删除部门数据
    axios(
      { 
        url: 'system/org/deleteInfoByid',
        method: 'post',
        params: { //请求参数
          id: row.id,
        } 
      }
    ).then((res) => { //网络访问成功
       if(res.result=='success'){
          ElMessage.success("删除成功！");
          getPrarenOrgList()
       }else{
}
    })
  }).catch(() => {
    // 用户取消删除
  })
}

// 提交表单
const handleSubmit = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (isEdit.value) {
        // 编辑操作
        const index = departmentList.value.findIndex(item => item.id === form.id)
        if (index > -1) {
          // 更新上级部门名称
          const parentDept = departmentList.value.find(dept => dept.id === form.parentId)
          form.parentName = parentDept ? parentDept.name : ''
          
          // 更新数据
          Object.assign(departmentList.value[index], form)
          ElMessage.success('更新成功')
        }
      } else {
        // 使用axios发送请求，实现用户新增部门
        axios(
          { 
            url: 'system/org/saveOrUpdateInfo',
            method: 'post',
            params: { //请求参数
              id: form.id,
              name: form.name,
              address: form.address,
              tel: form.phone,
              leader: form.manager,
              parentid: form.parentId,
              remark: form.remark
            } 
          }
        ).then((res) => { //网络访问成功
          if(res.result=='success'){
            ElMessage.success("新增成功！");
            getPrarenOrgList()
          }else{
            ElMessage.error("新增失败！");
          }
        })
       
      }
      
      handleClose()
    }
  })
}

// 关闭对话框
const handleClose = () => {
  dialogVisible.value = false
  // 重置表单
  formRef.value.resetFields()
  Object.keys(form).forEach(key => {
    form[key] = ''
  })
}

// 组件挂载时获取数据
onMounted(() => {
  getPrarenOrgList()
})
</script>

<style scoped>
.department-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  text-align: right;
}
</style>