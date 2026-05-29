import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/components/Layout.vue'
import { ElMessage } from 'element-plus'

// 路由守卫 - 检查用户权限
const checkAuth = (to, from, next) => {
  // 跳过认证页面的检查（不需要Layout的页面）
  const publicPaths = ['/login', '/register', '/forgot-password', '/']
  if (publicPaths.includes(to.path) || to.path === '/') {
    next()
    return
  }

  // 演示模式：允许访问示例页面无需登录（硬编码路径）
  if (to.path === '/app/case-dashboard/dept-head') {
    next()
    return
  }

  // 直接从 localStorage 读取用户信息
  const userInfo = localStorage.getItem('userInfo')
  if (!userInfo) {
    next('/login')
    return
  }

  try {
    const user = JSON.parse(userInfo)
    
    // 临时方案：所有已登录用户都可以访问 /app 下的页面
    // 后续可以根据需要添加更细粒度的权限控制
    if (to.path.startsWith('/app')) {
      next()
      return
    }

    const requiredRoles = to.meta.roles

    // 如果没有配置角色要求，则允许访问
    if (!requiredRoles || requiredRoles.length === 0) {
      next()
      return
    }

    // 检查用户角色是否在允许列表中
    if (requiredRoles.includes(user.role)) {
      next()
    } else {
      ElMessage.warning('您没有权限访问该页面')
      next('/app/dashboard')
    }
  } catch (e) {
    console.error('解析用户信息失败', e)
    next('/login')
  }
}

// 角色说明：
// CASE_MANAGER: 案件管理部门（管理全院）
// DEPT_HEAD: 部门负责人（管理本部门）
// CASE_HANDLER: 承办人（办理本人案件）
// ADMIN: 系统管理员（拥有所有权限）
// SUPERVISOR: 监管人员

const routes = [
  // ========== 登录注册相关页面（不需要Layout） ==========
  {
    path: '/',
    name: 'Landing',
    component: () => import('@/views/landing/index.vue'),
    meta: { title: '检管家 - 政法智慧平台', guest: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录', guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册', guest: true }
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('@/views/auth/ForgotPassword.vue'),
    meta: { title: '忘记密码', guest: true }
  },
  // ========== 主应用页面（需要Layout） ==========
  {
    path: '/app',
    component: Layout,
    redirect: '/app/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据看板', icon: 'Odometer' }
      },
      {
        path: 'case',
        name: 'Case',
        component: () => import('@/views/case/index.vue'),
        meta: {
          title: '案件管理',
          icon: 'FolderOpened',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'case/list',
        name: 'CaseList',
        component: () => import('@/views/case/index.vue'),
        meta: {
          title: '案件列表',
          icon: 'List',
          parentPath: '/app/case',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'case/detail/:id',
        name: 'CaseDetail',
        component: () => import('@/views/case/detail.vue'),
        meta: {
          title: '案件详情',
          hidden: true,
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'case-detail-new/:id',
        name: 'CaseDetailNew',
        component: () => import('@/views/case/CaseDetailNew.vue'),
        meta: {
          title: '案件详情',
          icon: 'Document',
          parentPath: '/app/case',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'case/:id/card-fill',
        name: 'CardFillConfirm',
        component: () => import('@/views/cardfill/CardFillConfirm.vue'),
        meta: {
          title: '案卡回填确认',
          hidden: true,
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'case/card-fill-triple',
        name: 'CardFillTriple',
        component: () => import('@/views/cardfill/CardFillTripleLayout.vue'),
        meta: {
          title: '案卡回填',
          icon: 'Edit',
          parentPath: '/app/case',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'warning',
        name: 'Warning',
        component: () => import('@/views/warning/index.vue'),
        meta: {
          title: '风险预警',
          icon: 'Warning',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'ADMIN']
        }
      },
      {
        path: 'rule',
        name: 'Rule',
        component: () => import('@/views/rule/index.vue'),
        meta: {
          title: '规则引擎',
          icon: 'SetUp',
          roles: ['ADMIN']
        }
      },
      {
        path: 'assessment',
        name: 'Assessment',
        component: () => import('@/views/assessment/index.vue'),
        meta: {
          title: '质量评查',
          icon: 'DocumentChecked',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'assessment/detail/:id',
        name: 'AssessmentDetail',
        component: () => import('@/views/assessment/detail.vue'),
        meta: {
          title: '评查详情',
          hidden: true,
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'assessment/statistics',
        name: 'AssessmentStatistics',
        component: () => import('@/views/assessment/statistics.vue'),
        meta: {
          title: '评查统计',
          icon: 'DataAnalysis',
          parentPath: '/app/assessment',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'assessment/self',
        name: 'SelfAssessment',
        component: () => import('@/views/assessment/SelfAssessment.vue'),
        meta: {
          title: '案件自查',
          icon: 'Edit',
          parentPath: '/app/assessment',
          roles: ['CASE_HANDLER', 'DEPT_HEAD', 'CASE_MANAGER', 'ADMIN']
        }
      },
      {
        path: 'assessment/intelligent',
        name: 'IntelligentAssessment',
        component: () => import('@/views/assessment/IntelligentAssessment.vue'),
        meta: {
          title: '智能评查',
          icon: 'Cpu',
          parentPath: '/app/assessment',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'frequent-issues',
        name: 'FrequentIssues',
        component: () => import('@/views/quality/FrequentIssues.vue'),
        meta: {
          title: '多发问题',
          icon: 'WarningFilled',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'document',
        name: 'Document',
        component: () => import('@/views/document/DocumentManagement.vue'),
        meta: {
          title: '文书管理',
          icon: 'Document',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'document-auto',
        name: 'DocumentAuto',
        component: () => import('@/views/document-auto/DocumentAutoGenerate.vue'),
        meta: {
          title: '文书生成',
          icon: 'DocumentAdd',
          parentPath: '/app/document',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'document-verify',
        name: 'DocumentVerify',
        component: () => import('@/views/document/DocumentVerifyV2.vue'),
        meta: {
          title: '文书校验',
          icon: 'MagicStick',
          parentPath: '/app/document',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'asset',
        name: 'Asset',
        component: () => import('@/views/asset/index.vue'),
        meta: {
          title: '财务管理',
          icon: 'Wallet',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'asset-deadline-warning',
        name: 'AssetDeadlineWarning',
        component: () => import('@/views/assetDeadlineWarning/index.vue'),
        meta: {
          title: '期限预警',
          icon: 'Clock',
          parentPath: '/app/asset',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/userManagement/index.vue'),
        meta: {
          title: '用户管理',
          icon: 'User',
          roles: ['ADMIN']
        }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: {
          title: '个人中心',
          icon: 'UserFilled',
          hidden: true
        }
      },
      {
        path: 'dashboard/cockpit',
        name: 'DataCockpit',
        component: () => import('@/views/dashboard/DataCockpit.vue'),
        meta: {
          title: '数据驾驶舱',
          icon: 'DataLine',
          hidden: true
        }
      },
      {
        path: 'cross-dept-message',
        name: 'CrossDeptMessage',
        component: () => import('@/views/cross-dept/CrossDeptMessage.vue'),
        meta: {
          title: '跨部门消息',
          icon: 'Message',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'supervision-dashboard',
        name: 'SupervisionDashboard',
        component: () => import('@/views/supervision/SupervisionDashboard.vue'),
        meta: {
          title: '协同监督',
          icon: 'DataLine',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'ADMIN']
        }
      },
      {
        path: 'fund-matching',
        name: 'FundMatching',
        component: () => import('@/views/fund-matching/FundMatching.vue'),
        meta: {
          title: '款项匹配',
          icon: 'Money',
          parentPath: '/app/asset',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      {
        path: 'asset-lifecycle',
        name: 'AssetLifecycle',
        component: () => import('@/views/asset-lifecycle/AssetLifecycle.vue'),
        meta: {
          title: '财物全流程',
          icon: 'Box',
          parentPath: '/app/asset',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'ADMIN']
        }
      },
      // ========== 案件可视化看板 ==========
      {
        path: 'case-dashboard/admin',
        name: 'AdminCaseDashboard',
        component: () => import('@/views/dashboard/AdminCaseDashboard.vue'),
        meta: {
          title: '管理端看板',
          icon: 'DataLine',
          roles: ['CASE_MANAGER', 'DEPT_HEAD', 'ADMIN'],
          description: '案件管理部门及业务部门负责人使用'
        }
      },
      {
        path: 'case-dashboard/personal',
        name: 'PersonalCaseDashboard',
        component: () => import('@/views/dashboard/PersonalCaseDashboard.vue'),
        meta: {
          title: '个人工作台',
          icon: 'User',
          roles: ['CASE_HANDLER', 'DEPT_HEAD', 'CASE_MANAGER', 'ADMIN'],
          description: '案件承办人使用'
        }
      },
      {
        path: 'case-dashboard/dept-head',
        name: 'DeptHeadDashboard',
        component: () => import('@/views/dashboard/deptHead.vue'),
        meta: {
          title: '部门负责人看板',
          icon: 'UserFilled',
          roles: ['DEPT_HEAD', 'ADMIN'],
          description: '部门负责人使用'
        }
      },
      {
        path: 'case-dashboard/case-handler',
        name: 'CaseHandlerDashboard',
        component: () => import('@/views/dashboard/caseHandler.vue'),
        meta: {
          title: '承办人看板',
          icon: 'Briefcase',
          roles: ['CASE_HANDLER', 'ADMIN'],
          description: '承办人使用'
        }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 添加路由守卫
router.beforeEach(checkAuth)

export default router
