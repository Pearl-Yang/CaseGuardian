<template>
  <div class="login-container">
    <div class="login-card">
      <!-- Logo区域 -->
      <div class="logo-section">
        <div class="logo-icon">
          <img src="@/assets/logo.svg" alt="logo" @error="handleLogoError" />
        </div>
        <h1 class="title">检管家</h1>
        <p class="subtitle">政法单位智能法律服务平台</p>
      </div>

      <!-- 身份选择区域 -->
      <div class="role-section">
        <h3 class="section-title">请选择您的身份</h3>
        <div class="role-grid">
          <div 
            v-for="role in roles" 
            :key="role.code"
            class="role-card"
            :class="{ active: selectedRole === role.code }"
            @click="selectRole(role.code)"
          >
            <div class="role-icon">{{ role.icon }}</div>
            <div class="role-name">{{ role.name }}</div>
            <div class="role-desc">{{ role.description }}</div>
            <div class="role-check" v-if="selectedRole === role.code">
              <el-icon><Check /></el-icon>
            </div>
          </div>
        </div>
      </div>

      <!-- 登录表单 -->
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        autocomplete="on"
        label-position="left"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            :placeholder="`请输入${getCurrentRoleName()}账号`"
            type="text"
            size="large"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            placeholder="密码"
            :type="showPassword ? 'text' : 'password'"
            size="large"
            @keyup.enter="handleLogin"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
            <template #suffix>
              <el-icon @click="showPassword = !showPassword">
                <View v-if="showPassword" />
                <Hide v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>

        <div class="form-options">
          <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
          <el-link type="primary" :underline="false">忘记密码？</el-link>
        </div>

        <el-button
          :loading="loading"
          type="primary"
          size="large"
          class="login-button"
          @click="handleLogin"
        >
          {{ loading ? '登录中...' : '登 录' }}
        </el-button>

        <!-- 注册入口 -->
        <div class="register-link">
          还没有账号？<el-link type="primary" :underline="false" @click="showRegisterDialog">立即注册</el-link>
        </div>
      </el-form>

      <!-- 当前身份提示 -->
      <div class="current-role-tip">
        当前选择：<el-tag :type="getRoleTagType(selectedRole)" size="small">{{ getCurrentRoleName() }}</el-tag>
      </div>
    </div>

    <!-- 注册对话框 -->
    <el-dialog
      v-model="registerDialogVisible"
      title="用户注册"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="registerForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="所在部门" prop="department">
          <el-select v-model="registerForm.department" placeholder="请选择部门" style="width: 100%">
            <el-option label="刑事检察部门" value="刑事检察部门" />
            <el-option label="民事检察部门" value="民事检察部门" />
            <el-option label="行政检察部门" value="行政检察部门" />
            <el-option label="公益诉讼部门" value="公益诉讼部门" />
            <el-option label="案件管理部门" value="案件管理部门" />
            <el-option label="综合行政部门" value="综合行政部门" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请角色" prop="role">
          <el-select v-model="registerForm.role" placeholder="请选择申请角色" style="width: 100%">
            <el-option label="承办人" value="CASE_HANDLER" />
            <el-option label="部门负责人" value="DEPT_HEAD" />
            <el-option label="案件管理部门" value="CASE_MANAGER" />
          </el-select>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" show-password placeholder="请确认密码" />
        </el-form-item>
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="registerForm.email" placeholder="请输入邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRegister" :loading="registerLoading">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { User, Lock, View, Hide, Check } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const registerFormRef = ref(null)
const showPassword = ref(false)
const loading = ref(false)
const rememberMe = ref(false)
const registerLoading = ref(false)
const selectedRole = ref('CASE_HANDLER')
const registerDialogVisible = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  realName: '',
  department: '',
  role: 'CASE_HANDLER',
  password: '',
  confirmPassword: '',
  phone: '',
  email: ''
})

const roles = [
  { 
    code: 'ADMIN', 
    name: '系统管理员', 
    icon: '👨‍💼',
    description: '拥有系统全部管理权限'
  },
  { 
    code: 'CASE_MANAGER', 
    name: '案件管理部门', 
    icon: '📋',
    description: '管理全院案件和评查'
  },
  { 
    code: 'DEPT_HEAD', 
    name: '部门负责人', 
    icon: '👔',
    description: '管理本部门案件和人员'
  },
  { 
    code: 'CASE_HANDLER', 
    name: '承办人', 
    icon: '⚖️',
    description: '办理本人负责的案件'
  }
]

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  department: [
    { required: true, message: '请选择部门', trigger: 'change' }
  ],
  role: [
    { required: true, message: '请选择申请角色', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const getCurrentRoleName = () => {
  const role = roles.find(r => r.code === selectedRole.value)
  return role ? role.name : '承办人'
}

const getRoleTagType = (code) => {
  const types = {
    'ADMIN': 'warning',
    'CASE_MANAGER': 'success',
    'DEPT_HEAD': 'danger',
    'CASE_HANDLER': 'primary'
  }
  return types[code] || 'info'
}

const selectRole = (code) => {
  selectedRole.value = code
}

const handleLogoError = (e) => {
  e.target.style.display = 'none'
}

const handleLogin = async () => {
  const valid = await loginFormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const loginData = {
      ...loginForm,
      role: selectedRole.value
    }
    await userStore.loginAction(loginData)
    
    // 模拟登录成功
    const mockUserInfo = {
      id: 1,
      username: loginForm.username,
      realName: '演示用户',
      role: selectedRole.value,
      department: '第一检察部',
      token: 'mock-token-' + Date.now()
    }
    
    userStore.setToken(mockUserInfo.token)
    userStore.setUserInfo(mockUserInfo)
    
    ElMessage.success({
      message: `欢迎回来，${getCurrentRoleName()}！`,
      duration: 2000
    })
    router.push('/')
  } catch (error) {
    console.error(error)
    ElMessage.error('登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  const valid = await registerFormRef.value?.validate().catch(() => false)
  if (!valid) return

  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.error('两次密码输入不一致')
    return
  }

  registerLoading.value = true
  try {
    // 模拟注册请求
    await new Promise(resolve => setTimeout(resolve, 1500))
    ElMessage.success('注册申请已提交，请等待管理员审核')
    registerDialogVisible.value = false
  } catch (error) {
    ElMessage.error('注册失败')
  } finally {
    registerLoading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  width: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.login-card {
  width: 480px;
  max-width: 100%;
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

/* Logo区域 */
.logo-section {
  text-align: center;
  margin-bottom: 30px;
}

.logo-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.logo-icon img {
  width: 60px;
  height: 60px;
  object-fit: contain;
}

.title {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 8px;
}

.subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

/* 身份选择区域 */
.role-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 14px;
  color: #606266;
  margin: 0 0 12px;
  text-align: center;
}

.role-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.role-card {
  position: relative;
  background: #f5f7fa;
  border: 2px solid #e4e7ed;
  border-radius: 10px;
  padding: 12px 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.role-card:hover {
  border-color: #667eea;
  background: #ecf5ff;
}

.role-card.active {
  border-color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
}

.role-icon {
  font-size: 28px;
  margin-bottom: 6px;
}

.role-name {
  font-size: 12px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.role-desc {
  font-size: 10px;
  color: #909399;
  line-height: 1.3;
  display: none;
}

.role-check {
  position: absolute;
  top: -6px;
  right: -6px;
  width: 20px;
  height: 20px;
  background: #667eea;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
}

/* 登录表单 */
.login-form {
  margin-top: 10px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.login-button:hover {
  background: linear-gradient(135deg, #5a6fd6, #6a4190);
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.register-link {
  text-align: center;
  margin-top: 16px;
  font-size: 14px;
  color: #909399;
}

/* 当前身份提示 */
.current-role-tip {
  text-align: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

@media (max-width: 600px) {
  .role-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .role-desc {
    display: block;
  }
}
</style>
