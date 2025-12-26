<template>
  <div class="login-container">
    <el-card class="login-card">
      <h2>账号登录</h2>
      <el-form :model="form" :rules="rules" ref="loginFormRef" label-width="80px">
        <!-- Username Field -->
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号"></el-input>
        </el-form-item>
        <!-- Password Field -->
        <el-form-item label="密码" prop="password">
          <el-input
            type="password"
            v-model="form.password"
            placeholder="请输入密码"
            show-password
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm">登录</el-button>
          <el-button type="danger" @click="resetForm" style="margin-left: 70px;">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
<script setup>
// 导入vue框架的两个函数--定义变量的
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';//导入项目路由方法
import { ElMessage } from 'element-plus';
import { setUserName,setUserId,setToken } from '@/utils/cookieData.js';
import axios from '@/utils/request.js';

const router = useRouter();//生成路由对象

//js是面向对象的语言，简单，在java里定义对象必须先有类
//js的特点就是非常随意，非常灵活，弱类型 对象表示为一个大括号 var obj = {}
//对象-----属性+方法 {name:'张三',age:18}
// Form Reference
const loginFormRef = ref(null);
// Form Data
const form = reactive({
  username: 'admin',
  password: '1',
});
// Validation Rules
const rules = reactive({
  username: [
    { required: true, message: '账号不能为空', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '密码不能为空', trigger: 'blur' },
    { min: 1, message: '长度不能低于1个', trigger: 'blur' },
  ],
});

// Form Submission
const submitForm = () => {
  loginFormRef.value.validate((valid) => {
    if (valid) {
      //登录
      //访问后台http://localhost:8088/user/login?username=admin&password=1
      axios(
        {
          url: 'system/user/login',
          method: 'post',
          params: {
            username: form.username,
            password: form.password,
          },
        }
      ).then((res) => { //网络访问成功
          // alert(JSON.stringify(res))
         if (res.id) { //登录成功
            // 登录成功  跳转到主界面
            router.push('home');
            // 保存用户信息
            setUserName(res.name)
            setUserId(res.id)
            setToken(res.satoken)
          } else {
             ElMessage.error("账号密码错误！");
          }
      }).catch((error) => { //网络访问失败
          ElMessage.error("网络错误")
      })

      
    } else {
      console.log('Validation failed');
    }
  });
};
// Reset Form
const resetForm = () => {
  loginFormRef.value.resetFields();
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f7fa;
}
.login-card {
  width: 400px;
  padding: 20px;
}
</style>