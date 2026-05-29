<template>
  <div class="profile-container">
    <!-- 左侧用户信息卡片 -->
    <div class="profile-sidebar">
      <el-card class="user-card" shadow="never">
        <div class="user-header">
          <div class="avatar-upload" @click="triggerAvatarUpload">
            <el-avatar :size="100" :src="userInfo.avatar" class="user-avatar">
              {{ userInfo.realName?.charAt(0) || userInfo.username?.charAt(0) || '?' }}
            </el-avatar>
            <div class="avatar-overlay">
              <el-icon><Camera /></el-icon>
              <span>更换头像</span>
            </div>
          </div>
          <input type="file" ref="avatarInput" @change="handleAvatarChange" accept="image/*" style="display: none" />
          
          <h2 class="user-name">{{ userInfo.realName || userInfo.username }}</h2>
          <div class="user-role-tag">
            <el-tag :type="getRoleTagType(userInfo.role)" size="small" effect="dark">
              {{ getRoleDisplayName(userInfo.role) }}
            </el-tag>
          </div>
        </div>
        
        <div class="user-stats">
          <div class="stat-item">
            <div class="stat-value">{{ stats.processing }}</div>
            <div class="stat-label">办理中</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value">{{ stats.completed }}</div>
            <div class="stat-label">已完成</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value">{{ stats.monthly }}</div>
            <div class="stat-label">本月结案</div>
          </div>
        </div>
        
        <div class="user-quick-info">
          <div class="info-item">
            <el-icon><OfficeBuilding /></el-icon>
            <span>{{ userInfo.department || '未设置部门' }}</span>
          </div>
          <div class="info-item">
            <el-icon><Calendar /></el-icon>
            <span>入职 {{ userInfo.joinDays || 365 }} 天</span>
          </div>
        </div>
      </el-card>
      
      <!-- 快捷操作 -->
      <el-card class="quick-action-card" shadow="never">
        <template #header>
          <span class="card-title">快捷操作</span>
        </template>
        <div class="quick-actions">
          <div class="action-item" @click="activeTab = 'profile'">
            <el-icon><User /></el-icon>
            <span>编辑资料</span>
          </div>
          <div class="action-item" @click="activeTab = 'security'">
            <el-icon><Lock /></el-icon>
            <span>修改密码</span>
          </div>
          <div class="action-item" @click="activeTab = 'notifications'">
            <el-icon><Bell /></el-icon>
            <span>通知设置</span>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 右侧内容区域 -->
    <div class="profile-content">
      <el-card class="content-card" shadow="never">
        <!-- 标签页导航 -->
        <div class="tabs-header">
          <div 
            v-for="tab in tabs" 
            :key="tab.key"
            class="tab-item"
            :class="{ active: activeTab === tab.key }"
            @click="activeTab = tab.key"
          >
            <el-icon><component :is="tab.icon" /></el-icon>
            <span>{{ tab.label }}</span>
          </div>
        </div>

        <!-- 个人信息Tab -->
        <div v-show="activeTab === 'profile'" class="tab-content">
          <el-form 
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="100px"
            class="profile-form"
          >
            <div class="form-section">
              <h4 class="section-title">基本信息</h4>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="用户账号" prop="username">
                    <el-input v-model="profileForm.username" disabled placeholder="用户账号不可修改" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="真实姓名" prop="realName">
                    <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="手机号码" prop="phone">
                    <el-input v-model="profileForm.phone" placeholder="请输入手机号码">
                      <template #append>
                        <el-button @click="handleVerifyPhone" :disabled="isPhoneVerified">
                          {{ isPhoneVerified ? '已验证' : '验证' }}
                        </el-button>
                      </template>
                    </el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="电子邮箱" prop="email">
                    <el-input v-model="profileForm.email" placeholder="请输入电子邮箱" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="性别">
                    <el-radio-group v-model="profileForm.gender">
                      <el-radio label="male">男</el-radio>
                      <el-radio label="female">女</el-radio>
                      <el-radio label="secret">保密</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="出生日期">
                    <el-date-picker
                      v-model="profileForm.birthday"
                      type="date"
                      placeholder="选择出生日期"
                      style="width: 100%"
                      format="YYYY-MM-DD"
                    />
                  </el-form-item>
                </el-col>
              </el-row>
            </div>

            <div class="form-section">
              <h4 class="section-title">工作信息</h4>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="所属部门">
                    <el-input v-model="profileForm.department" placeholder="所属部门" disabled />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="职位">
                    <el-input v-model="profileForm.position" placeholder="请输入职位" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="个人简介">
                <el-input
                  v-model="profileForm.bio"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入个人简介..."
                  maxlength="200"
                  show-word-limit
                />
              </el-form-item>
            </div>

            <div class="form-actions">
              <el-button @click="resetProfileForm">重置</el-button>
              <el-button type="primary" @click="submitProfileForm">保存修改</el-button>
            </div>
          </el-form>
        </div>

        <!-- 账号安全Tab -->
        <div v-show="activeTab === 'security'" class="tab-content">
          <div class="security-section">
            <h4 class="section-title">密码安全</h4>
            <div class="security-item">
              <div class="security-info">
                <div class="security-icon-wrapper password">
                  <el-icon><Lock /></el-icon>
                </div>
                <div class="security-detail">
                  <h5>登录密码</h5>
                  <p>定期更换密码可以提高账户安全性，建议每3个月更换一次</p>
                </div>
              </div>
              <el-button @click="showPasswordDialog">修改密码</el-button>
            </div>

            <div class="security-item">
              <div class="security-info">
                <div class="security-icon-wrapper phone">
                  <el-icon><Iphone /></el-icon>
                </div>
                <div class="security-detail">
                  <h5>手机绑定</h5>
                  <p>已绑定手机：{{ profileForm.phone ? maskPhone(profileForm.phone) : '未绑定' }}</p>
                </div>
              </div>
              <el-button @click="showBindPhoneDialog">更换手机</el-button>
            </div>

            <div class="security-item">
              <div class="security-info">
                <div class="security-icon-wrapper email">
                  <el-icon><Message /></el-icon>
                </div>
                <div class="security-detail">
                  <h5>邮箱绑定</h5>
                  <p>已绑定邮箱：{{ profileForm.email ? maskEmail(profileForm.email) : '未绑定' }}</p>
                </div>
              </div>
              <el-button @click="showBindEmailDialog">更换邮箱</el-button>
            </div>
          </div>

          <div class="security-section">
            <h4 class="section-title">安全设置</h4>
            <div class="security-item">
              <div class="security-info">
                <div class="security-icon-wrapper verify">
                  <el-icon><Key /></el-icon>
                </div>
                <div class="security-detail">
                  <h5>两步验证</h5>
                  <p>开启后登录时需要输入手机验证码，提升账户安全等级</p>
                </div>
              </div>
              <el-switch v-model="securitySettings.twoFactor" />
            </div>

            <div class="security-item">
              <div class="security-info">
                <div class="security-icon-wrapper login">
                  <el-icon><Monitor /></el-icon>
                </div>
                <div class="security-detail">
                  <h5>登录设备管理</h5>
                  <p>查看并管理登录这台设备的记录</p>
                </div>
              </div>
              <el-button plain @click="showDeviceManager">管理设备</el-button>
            </div>

            <div class="security-item">
              <div class="security-info">
                <div class="security-icon-wrapper history">
                  <el-icon><Clock /></el-icon>
                </div>
                <div class="security-detail">
                  <h5>登录日志</h5>
                  <p>查看账号的登录历史记录</p>
                </div>
              </div>
              <el-button plain @click="showLoginHistory">查看记录</el-button>
            </div>
          </div>
        </div>

        <!-- 通知设置Tab -->
        <div v-show="activeTab === 'notifications'" class="tab-content">
          <div class="notification-section">
            <h4 class="section-title">消息通知</h4>
            <div class="notification-group">
              <div class="notification-item">
                <div class="notification-info">
                  <h5>系统通知</h5>
                  <p>接收系统更新、维护公告等官方消息</p>
                </div>
                <el-switch v-model="notificationSettings.system" />
              </div>
              <div class="notification-item">
                <div class="notification-info">
                  <h5>案件提醒</h5>
                  <p>案件进度更新、待办事项提醒</p>
                </div>
                <el-switch v-model="notificationSettings.case" />
              </div>
              <div class="notification-item">
                <div class="notification-info">
                  <h5>风险预警</h5>
                  <p>接收风险预警和紧急通知</p>
                </div>
                <el-switch v-model="notificationSettings.warning" />
              </div>
              <div class="notification-item">
                <div class="notification-info">
                  <h5>协作通知</h5>
                  <p>案件协作、@提及等消息通知</p>
                </div>
                <el-switch v-model="notificationSettings.collaboration" />
              </div>
            </div>

            <div class="notification-channel">
              <h4 class="section-title">通知方式</h4>
              <div class="channel-item">
                <el-icon><Bell /></el-icon>
                <span>站内消息</span>
                <el-switch v-model="notificationChannels.inApp" size="small" />
              </div>
              <div class="channel-item">
                <el-icon><Message /></el-icon>
                <span>短信通知</span>
                <el-switch v-model="notificationChannels.sms" size="small" />
              </div>
              <div class="channel-item">
                <el-icon><Mails /></el-icon>
                <span>邮件通知</span>
                <el-switch v-model="notificationChannels.email" size="small" />
              </div>
            </div>

            <div class="form-actions">
              <el-button @click="resetNotificationSettings">恢复默认</el-button>
              <el-button type="primary" @click="saveNotificationSettings">保存设置</el-button>
            </div>
          </div>
        </div>

        <!-- 关于我们Tab -->
        <div v-show="activeTab === 'about'" class="tab-content">
          <div class="about-section">
            <div class="about-header">
              <div class="about-logo">
                <img src="@/assets/logo.png" alt="检管家" @error="handleLogoError" />
              </div>
              <h2>检管家 智慧法治平台</h2>
              <p class="version">版本 v1.0.0</p>
            </div>

            <div class="about-intro">
              <p>检管家是面向政法单位的智能法律服务平台，致力于提供高效的案件全流程管理和风险智能预警服务。</p>
            </div>

            <div class="about-features">
              <div class="feature-item">
                <el-icon><FolderOpened /></el-icon>
                <span>案件管理</span>
              </div>
              <div class="feature-item">
                <el-icon><Warning /></el-icon>
                <span>风险预警</span>
              </div>
              <div class="feature-item">
                <el-icon><DataAnalysis /></el-icon>
                <span>数据分析</span>
              </div>
              <div class="feature-item">
                <el-icon><Document /></el-icon>
                <span>文书生成</span>
              </div>
            </div>

            <div class="about-links">
              <el-button link type="primary" @click="openUserGuide">用户指南</el-button>
              <el-divider direction="vertical" />
              <el-button link type="primary" @click="openFeedback">意见反馈</el-button>
              <el-divider direction="vertical" />
              <el-button link type="primary" @click="openPrivacy">隐私政策</el-button>
              <el-divider direction="vertical" />
              <el-button link type="primary" @click="openTerms">服务条款</el-button>
            </div>

            <div class="about-contact">
              <p>技术支持邮箱: support@jianguanjia.gov.cn</p>
              <p>服务热线: 400-888-6666 (工作日 9:00-18:00)</p>
            </div>

            <div class="about-copyright">
              <p>© 2026 检管家团队 版权所有</p>
              <p>京ICP备XXXXXXXX号-1</p>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="500px" @closed="resetPasswordForm">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="passwordForm.newPassword" 
            type="password" 
            placeholder="请输入新密码（8-20位，包含大小写字母和数字）" 
            show-password 
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
        <div class="password-tips">
          <p><el-icon><InfoFilled /></el-icon> 密码强度要求：</p>
          <ul>
            <li :class="{ active: passwordForm.newPassword.length >= 8 }">长度8-20位</li>
            <li :class="{ active: /[a-z]/.test(passwordForm.newPassword) }">包含小写字母</li>
            <li :class="{ active: /[A-Z]/.test(passwordForm.newPassword) }">包含大写字母</li>
            <li :class="{ active: /\d/.test(passwordForm.newPassword) }">包含数字</li>
          </ul>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确认修改</el-button>
      </template>
    </el-dialog>

    <!-- 设备管理对话框 -->
    <el-dialog v-model="deviceDialogVisible" title="登录设备管理" width="600px">
      <div class="device-list">
        <div v-for="device in loginDevices" :key="device.id" class="device-item">
          <div class="device-icon">
            <el-icon><Monitor v-if="device.type === 'desktop'" /><Cellphone v-else /></el-icon>
          </div>
          <div class="device-info">
            <div class="device-name">{{ device.name }}</div>
            <div class="device-meta">
              <span>{{ device.location }}</span>
              <span>{{ device.time }}</span>
              <el-tag v-if="device.current" size="small" type="success">当前设备</el-tag>
            </div>
          </div>
          <el-button v-if="!device.current" type="danger" plain size="small" @click="handleLogoutDevice(device)">
            退出登录
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 登录历史对话框 -->
    <el-dialog v-model="historyDialogVisible" title="登录历史" width="700px">
      <el-table :data="loginHistory" stripe>
        <el-table-column prop="time" label="登录时间" width="180" />
        <el-table-column prop="device" label="设备" />
        <el-table-column prop="location" label="地点" />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '成功' ? 'success' : 'danger'" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Camera, User, Lock, Bell, Key, Monitor, Clock, Iphone, Message,
  OfficeBuilding, Calendar, FolderOpened, Warning, DataAnalysis, Document, Mails, InfoFilled
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 当前激活的标签页
const activeTab = ref('profile')

// 标签页配置
const tabs = [
  { key: 'profile', label: '个人信息', icon: 'User' },
  { key: 'security', label: '账号安全', icon: 'Lock' },
  { key: 'notifications', label: '通知设置', icon: 'Bell' },
  { key: 'about', label: '关于我们', icon: 'InfoFilled' }
]

// 用户信息
const userInfo = reactive({
  id: null,
  username: '',
  realName: '',
  avatar: '',
  department: '',
  role: '',
  phone: '',
  email: '',
  joinDays: 365
})

// 统计数据
const stats = reactive({
  processing: 5,
  completed: 23,
  monthly: 8
})

// 个人信息表单
const profileFormRef = ref(null)
const profileForm = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  gender: 'secret',
  birthday: '',
  department: '',
  position: '',
  bio: ''
})

const isPhoneVerified = ref(false)

const profileRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度为2-20个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 安全设置
const securitySettings = reactive({
  twoFactor: false
})

// 通知设置
const notificationSettings = reactive({
  system: true,
  case: true,
  warning: true,
  collaboration: true
})

const notificationChannels = reactive({
  inApp: true,
  sms: false,
  email: true
})

// 登录设备
const loginDevices = ref([
  { id: 1, name: 'Windows PC - Chrome', type: 'desktop', location: '北京市海淀区', time: '2026-04-24 09:30', current: true },
  { id: 2, name: 'iPhone 15 Pro', type: 'mobile', location: '北京市朝阳区', time: '2026-04-23 18:20', current: false },
  { id: 3, name: 'MacBook Pro - Safari', type: 'desktop', location: '北京市海淀区', time: '2026-04-22 14:15', current: false }
])

// 登录历史
const loginHistory = ref([
  { time: '2026-04-24 09:30:15', device: 'Chrome on Windows', location: '北京市海淀区', ip: '110.242.68.xxx', status: '成功' },
  { time: '2026-04-23 18:20:33', device: 'Safari on iOS', location: '北京市朝阳区', ip: '110.242.68.xxx', status: '成功' },
  { time: '2026-04-22 14:15:08', device: 'Safari on macOS', location: '北京市海淀区', ip: '110.242.68.xxx', status: '成功' },
  { time: '2026-04-21 10:05:22', device: 'Chrome on Windows', location: '北京市海淀区', ip: '110.242.68.xxx', status: '成功' },
  { time: '2026-04-20 16:42:51', device: 'Chrome on Windows', location: '北京市海淀区', ip: '110.242.68.xxx', status: '失败' }
])

// 对话框
const passwordDialogVisible = ref(false)
const deviceDialogVisible = ref(false)
const historyDialogVisible = ref(false)

const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, max: 20, message: '密码长度为8-20位', trigger: 'blur' },
    { pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/, message: '密码需包含大小写字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 头像上传
const avatarInput = ref(null)

// 角色名称映射
const roleNameMap = {
  'ADMIN': '系统管理员',
  'CASE_MANAGER': '案件管理部门',
  'DEPT_HEAD': '部门负责人',
  'CASE_HANDLER': '承办人',
  'SUPERVISOR': '监管人员'
}

const getRoleDisplayName = (role) => {
  return roleNameMap[role] || role || ''
}

const getRoleTagType = (role) => {
  const typeMap = {
    'ADMIN': 'danger',
    'CASE_MANAGER': 'warning',
    'DEPT_HEAD': 'success',
    'CASE_HANDLER': '',
    'SUPERVISOR': 'info'
  }
  return typeMap[role] || ''
}

// 手机号脱敏
const maskPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 邮箱脱敏
const maskEmail = (email) => {
  if (!email) return ''
  const [name, domain] = email.split('@')
  if (name.length <= 2) return `**@${domain}`
  return `${name.slice(0, 2)}***@${domain}`
}

// 加载用户信息
const loadUserInfo = () => {
  const storedUser = localStorage.getItem('userInfo')
  if (storedUser) {
    try {
      const user = JSON.parse(storedUser)
      Object.assign(userInfo, user)
      Object.assign(profileForm, {
        username: user.username || '',
        realName: user.realName || user.username || '',
        phone: user.phone || '',
        email: user.email || '',
        department: user.department || '',
        position: user.position || '',
        bio: user.bio || ''
      })
    } catch (e) {
      console.error('解析用户信息失败', e)
    }
  }
}

// 头像上传
const triggerAvatarUpload = () => {
  avatarInput.value?.click()
}

const handleAvatarChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请上传图片文件')
    return
  }
  
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过2MB')
    return
  }
  
  const reader = new FileReader()
  reader.onload = (event) => {
    userInfo.avatar = event.target.result
    ElMessage.success('头像上传成功')
  }
  reader.readAsDataURL(file)
}

// 验证手机号
const handleVerifyPhone = () => {
  if (!profileForm.phone) {
    ElMessage.warning('请先输入手机号码')
    return
  }
  ElMessage.success('验证码已发送，请注意查收')
}

// 个人信息表单提交
const submitProfileForm = async () => {
  if (!profileFormRef.value) return
  
  await profileFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('个人信息保存成功')
    }
  })
}

const resetProfileForm = () => {
  profileFormRef.value?.resetFields()
}

// 修改密码
const showPasswordDialog = () => {
  passwordDialogVisible.value = true
}

const resetPasswordForm = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('密码修改成功，请重新登录')
      passwordDialogVisible.value = false
      setTimeout(() => {
        userStore.logoutAction()
        router.push('/login')
      }, 1000)
    }
  })
}

// 更换手机/邮箱
const showBindPhoneDialog = () => {
  ElMessage.info('手机绑定功能开发中')
}

const showBindEmailDialog = () => {
  ElMessage.info('邮箱绑定功能开发中')
}

// 设备管理
const showDeviceManager = () => {
  deviceDialogVisible.value = true
}

const handleLogoutDevice = async (device) => {
  try {
    await ElMessageBox.confirm(`确定要退出该设备的登录吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    loginDevices.value = loginDevices.value.filter(d => d.id !== device.id)
    ElMessage.success('已退出该设备登录')
  } catch {}
}

// 登录历史
const showLoginHistory = () => {
  historyDialogVisible.value = true
}

// 通知设置
const resetNotificationSettings = () => {
  notificationSettings.system = true
  notificationSettings.case = true
  notificationSettings.warning = true
  notificationSettings.collaboration = true
  notificationChannels.inApp = true
  notificationChannels.sms = false
  notificationChannels.email = true
  ElMessage.success('已恢复默认设置')
}

const saveNotificationSettings = () => {
  ElMessage.success('通知设置已保存')
}

// 关于我们
const handleLogoError = (e) => {
  e.target.style.display = 'none'
}

const openUserGuide = () => {
  ElMessage.info('用户指南页面开发中')
}

const openFeedback = () => {
  ElMessage.info('意见反馈功能开发中')
}

const openPrivacy = () => {
  ElMessageBox.alert(
    '隐私政策内容详情...',
    '隐私政策',
    { confirmButtonText: '我已阅读' }
  )
}

const openTerms = () => {
  ElMessageBox.alert(
    '服务条款内容详情...',
    '服务条款',
    { confirmButtonText: '我已阅读' }
  )
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    userStore.logoutAction()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {}
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  display: flex;
  gap: 20px;
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  min-height: calc(100vh - 84px);
}

/* 左侧边栏 */
.profile-sidebar {
  width: 320px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.user-card {
  border-radius: 16px;
  overflow: hidden;
}

.user-header {
  text-align: center;
  padding: 24px 20px;
  background: linear-gradient(135deg, #1a365d 0%, #2563eb 100%);
  margin: -20px -20px 0;
  padding-top: 44px;
}

.avatar-upload {
  position: relative;
  width: 100px;
  height: 100px;
  margin: 0 auto 16px;
  border-radius: 50%;
  cursor: pointer;
}

.avatar-upload .user-avatar {
  width: 100%;
  height: 100%;
  font-size: 36px;
  background: rgba(255, 255, 255, 0.2);
  border: 3px solid rgba(255, 255, 255, 0.5);
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-upload:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.user-name {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 8px;
}

.user-role-tag {
  margin-bottom: 0;
}

.user-stats {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1a365d;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  background: #f0f0f0;
}

.user-quick-info {
  padding: 16px 20px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  color: #606266;
  font-size: 14px;
}

.info-item .el-icon {
  color: #909399;
}

/* 快捷操作卡片 */
.quick-action-card {
  border-radius: 16px;
}

.quick-action-card .card-title {
  font-weight: 600;
  font-size: 15px;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  color: #606266;
}

.action-item:hover {
  background: #f5f7fa;
  color: #2563eb;
}

.action-item .el-icon {
  font-size: 18px;
}

/* 右侧内容 */
.profile-content {
  flex: 1;
  min-width: 0;
}

.content-card {
  border-radius: 16px;
  min-height: 600px;
}

/* 标签页头部 */
.tabs-header {
  display: flex;
  gap: 8px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 24px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 8px;
  cursor: pointer;
  color: #606266;
  font-size: 14px;
  transition: all 0.2s;
}

.tab-item:hover {
  background: #f5f7fa;
  color: #2563eb;
}

.tab-item.active {
  background: linear-gradient(135deg, #1a365d 0%, #2563eb 100%);
  color: #fff;
}

.tab-item .el-icon {
  font-size: 18px;
}

/* Tab内容区 */
.tab-content {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 表单样式 */
.form-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px;
  padding-left: 12px;
  border-left: 3px solid #2563eb;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
  margin-top: 24px;
}

/* 安全设置 */
.security-section {
  margin-bottom: 32px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  margin-bottom: 16px;
}

.security-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.security-icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.security-icon-wrapper.password { background: linear-gradient(135deg, #f59e0b, #fbbf24); }
.security-icon-wrapper.phone { background: linear-gradient(135deg, #10b981, #34d399); }
.security-icon-wrapper.email { background: linear-gradient(135deg, #3b82f6, #60a5fa); }
.security-icon-wrapper.verify { background: linear-gradient(135deg, #8b5cf6, #a78bfa); }
.security-icon-wrapper.login { background: linear-gradient(135deg, #06b6d4, #22d3ee); }
.security-icon-wrapper.history { background: linear-gradient(135deg, #ec4899, #f472b6); }

.security-detail h5 {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px;
}

.security-detail p {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

/* 通知设置 */
.notification-section {
  max-width: 700px;
}

.notification-group {
  margin-bottom: 32px;
}

.notification-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #f8fafc;
  border-radius: 12px;
  margin-bottom: 12px;
}

.notification-info h5 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px;
}

.notification-info p {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.notification-channel {
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
}

.channel-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  color: #606266;
}

.channel-item .el-icon {
  font-size: 18px;
  color: #909399;
}

/* 关于我们 */
.about-section {
  text-align: center;
  max-width: 600px;
  margin: 0 auto;
  padding: 20px 0;
}

.about-header {
  margin-bottom: 32px;
}

.about-logo {
  width: 80px;
  height: 80px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #1a365d 0%, #2563eb 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.about-logo img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.about-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 8px;
}

.version {
  color: #909399;
  font-size: 14px;
}

.about-intro {
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  margin-bottom: 24px;
}

.about-intro p {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
  margin: 0;
}

.about-features {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 32px;
  flex-wrap: wrap;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 24px;
  background: #f8fafc;
  border-radius: 12px;
}

.feature-item .el-icon {
  font-size: 28px;
  color: #2563eb;
}

.feature-item span {
  font-size: 13px;
  color: #606266;
}

.about-links {
  margin-bottom: 24px;
}

.about-contact {
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  margin-bottom: 24px;
}

.about-contact p {
  color: #606266;
  font-size: 13px;
  margin: 8px 0;
}

.about-copyright {
  color: #c0c4cc;
  font-size: 12px;
}

.about-copyright p {
  margin: 4px 0;
}

/* 密码提示 */
.password-tips {
  margin-top: 16px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
  font-size: 13px;
}

.password-tips p {
  color: #606266;
  margin: 0 0 8px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.password-tips ul {
  margin: 0;
  padding-left: 20px;
  color: #909399;
}

.password-tips li {
  margin: 4px 0;
  list-style: none;
  position: relative;
  padding-left: 16px;
}

.password-tips li::before {
  content: '○';
  position: absolute;
  left: 0;
}

.password-tips li.active {
  color: #10b981;
}

.password-tips li.active::before {
  content: '●';
  color: #10b981;
}

/* 设备列表 */
.device-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.device-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 12px;
}

.device-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
}

.device-info {
  flex: 1;
}

.device-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.device-meta {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 响应式 */
@media (max-width: 1024px) {
  .profile-container {
    flex-direction: column;
  }
  
  .profile-sidebar {
    width: 100%;
    flex-direction: row;
  }
  
  .user-card {
    flex: 1;
  }
  
  .quick-action-card {
    flex: 1;
  }
}

@media (max-width: 768px) {
  .profile-sidebar {
    flex-direction: column;
  }
  
  .tabs-header {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }
  
  .tab-item {
    white-space: nowrap;
  }
}
</style>
