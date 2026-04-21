<template>
  <div class="admin-login-page">
    <div class="login-box">
      <div class="login-header">
        <el-icon :size="40" color="#ec4141"><Setting /></el-icon>
        <h1>鑫酷音乐管理后台</h1>
      </div>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入管理员账号"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
        
        <el-form-item class="text-center">
          <router-link to="/home" class="back-link">返回前台首页</router-link>
        </el-form-item>
      </el-form>
      
      <div class="login-tip">
        <p>提示：默认管理员账号 admin / admin123</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Setting, User, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/user'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }
  
  loading.value = true
  
  try {
    const res = await login(loginForm.username, loginForm.password)
    
    if (res.data.role !== 1) {
      ElMessage.error('该账号不是管理员账号')
      loading.value = false
      return
    }
    
    userStore.login(res.data)
    ElMessage.success('登录成功')
    router.push('/admin/dashboard')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.admin-login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  padding: 20px;
}

.login-box {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  padding: 40px;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
  
  h1 {
    font-size: 22px;
    color: #333;
    margin-top: 10px;
  }
}

.login-btn {
  width: 100%;
  background: linear-gradient(135deg, #ec4141 0%, #ff6b6b 100%);
  border: none;
  
  &:hover {
    opacity: 0.9;
  }
}

.back-link {
  color: #666;
  font-size: 14px;
  
  &:hover {
    color: #ec4141;
    text-decoration: underline;
  }
}

.login-tip {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
  text-align: center;
  
  p {
    font-size: 12px;
    color: #999;
  }
}
</style>
