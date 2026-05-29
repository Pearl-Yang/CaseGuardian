<template>
  <div class="app-layout">
    <!-- 微信风格预警弹窗 -->
    <transition name="popup">
      <div v-if="showWarningPopup" class="warning-popup" :class="currentWarning?.level">
        <div class="popup-header">
          <div class="popup-title">
            <el-icon v-if="currentWarning?.level === 'high'" class="warning-icon"><WarningFilled /></el-icon>
            <el-icon v-else-if="currentWarning?.level === 'medium'" class="info-icon"><InfoFilled /></el-icon>
            <el-icon v-else class="success-icon"><CircleCheck /></el-icon>
            <span>{{ getWarningTypeName(currentWarning?.type) }}</span>
          </div>
          <el-button link class="close-btn" @click="closeWarningPopup">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
        <div class="popup-body">
          <div class="popup-content">{{ currentWarning?.content }}</div>
          <div class="popup-meta">
            <span class="popup-time">{{ currentWarning?.time }}</span>
            <el-tag :type="getLevelTagType(currentWarning?.level)" size="small">
              {{ getLevelName(currentWarning?.level) }}
            </el-tag>
          </div>
        </div>
        <div class="popup-footer">
          <el-button size="small" @click="viewWarningDetail">查看详情</el-button>
          <el-button size="small" type="primary" @click="handleWarningAction(currentWarning)">
            {{ getActionText(currentWarning?.level) }}
          </el-button>
        </div>
      </div>
    </transition>

    <!-- 顶部导航栏 -->
    <header class="app-header">
      <div class="header-left">
        <div class="logo" @click="goHome">
          <img src="@/assets/logo.svg" alt="logo" class="logo-img" @error="handleLogoError" />
          <span class="logo-text">检管家</span>
        </div>
        <el-button :icon="sidebarCollapsed ? 'Expand' : 'Fold'" text @click="toggleSidebar" class="sidebar-toggle" />
      </div>

      <!-- 顶部搜索 -->
      <div class="header-search" ref="searchWrapperRef">
        <el-input
          v-model="globalSearch"
          placeholder="搜索案件、文书、人员..."
          :prefix-icon="Search"
          clearable
          @focus="handleSearchFocus"
          @keyup.enter="handleGlobalSearch"
          class="global-search-input"
        >
          <template #append>
            <el-button :icon="Search" @click="handleGlobalSearch" />
          </template>
        </el-input>
        <span class="search-shortcut">Ctrl+K</span>

        <!-- 全局搜索下拉 -->
        <GlobalSearchDropdown
          ref="searchDropdownRef"
          :visible="showSearchDropdown"
          placeholder="搜索案件、文书、人员..."
          @search="handleGlobalSearch"
          @close="closeSearchDropdown"
          @advanced-search="openAdvancedSearchPanel"
          @select="handleSearchSelect"
        />
      </div>

      <div class="header-right">
        <!-- 快捷操作 -->
        <div class="quick-actions">
          <el-tooltip content="新建案件" placement="bottom">
            <el-button :icon="Plus" circle @click="quickCreateCase" />
          </el-tooltip>
          <el-tooltip content="刷新数据" placement="bottom">
            <el-button :icon="Refresh" circle @click="refreshData" :loading="refreshing" />
          </el-tooltip>
          <el-tooltip content="全屏" placement="bottom">
            <el-button :icon="FullScreen" circle @click="toggleFullScreen" />
          </el-tooltip>
        </div>

        <!-- 通知中心 -->
        <div class="notification-wrapper">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
            <el-button :icon="Bell" circle @click="showNotificationPanel = true" />
          </el-badge>
        </div>

        <!-- 用户信息 -->
        <el-dropdown @command="handleUserCommand" trigger="click">
          <div class="user-info">
            <el-avatar :size="32" :src="userStore.userInfo?.avatar">
              {{ userStore.userInfo?.realName?.charAt(0) || 'U' }}
            </el-avatar>
            <div class="user-details">
              <span class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.username || '用户' }}</span>
              <span class="user-role">{{ getRoleDisplayName(getUserRole()) }}</span>
            </div>
            <el-icon class="el-icon--right"><arrow-down /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="settings">
                <el-icon><Setting /></el-icon>
                账号设置
              </el-dropdown-item>
              <el-dropdown-item divided command="help">
                <el-icon><QuestionFilled /></el-icon>
                使用帮助
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <!-- 主容器 -->
    <div class="app-container">
      <!-- 侧边栏 -->
      <aside class="app-sidebar" :class="{ collapsed: sidebarCollapsed }">
        <el-menu
          :default-active="activeMenu"
          :collapse="sidebarCollapsed"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          :collapse-transition="false"
        >
          <template v-for="item in visibleMenuList" :key="item.path">
            <!-- 有子菜单的父菜单 -->
            <el-sub-menu v-if="item.children && item.children.length > 0" :index="'/app/' + item.path">
              <template #title>
                <el-icon><component :is="item.meta?.icon || 'Document'" /></el-icon>
                <span>{{ item.meta?.title }}</span>
              </template>
              <el-menu-item
                v-for="child in item.children"
                :key="child.path"
                :index="'/app/' + child.path"
              >
                <el-icon><component :is="child.meta?.icon || 'Document'" /></el-icon>
                <span>{{ child.meta?.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 普通菜单项（没有子菜单的父菜单） -->
            <el-menu-item
              v-else
              :index="'/app/' + item.path"
            >
              <el-icon><component :is="item.meta?.icon || 'Document'" /></el-icon>
              <template #title>
                <span>{{ item.meta?.title }}</span>
                <el-badge v-if="item.meta?.badge" :value="item.meta.badge" type="danger" class="menu-badge" />
              </template>
            </el-menu-item>
          </template>
        </el-menu>

        <!-- 侧边栏底部 -->
        <div class="sidebar-footer">
          <div class="collapse-trigger" @click="toggleSidebar">
            <el-icon>
              <ArrowLeft v-if="!sidebarCollapsed" />
              <ArrowRight v-else />
            </el-icon>
            <span v-if="!sidebarCollapsed">收起</span>
          </div>
        </div>
      </aside>

      <!-- 主内容区 -->
      <main class="app-main">
        <!-- 面包屑导航 -->
        <div class="breadcrumb-wrapper" v-if="showBreadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">
              <el-icon><HomeFilled /></el-icon>
              首页
            </el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbList" :key="item.path" :to="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <!-- 页面内容 -->
        <div class="page-content" :class="{ 'no-breadcrumb': !showBreadcrumb }">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </main>
    </div>

    <!-- 通知面板 -->
    <el-drawer
      v-model="showNotificationPanel"
      title="通知中心"
      direction="rtl"
      size="400px"
    >
      <div class="notification-panel">
        <el-tabs v-model="notificationTab">
          <el-tab-pane label="全部通知" name="all">
            <div v-if="notifications.length === 0" class="empty-notification">
              <el-icon size="48"><Bell /></el-icon>
              <span>暂无通知</span>
            </div>
            <div v-else class="notification-list">
              <div 
                v-for="item in notifications" 
                :key="item.id" 
                class="notification-item"
                :class="{ unread: !item.read }"
                @click="handleNotificationClick(item)"
              >
                <div class="notification-icon" :class="item.type">
                  <el-icon><component :is="getNotificationIcon(item.type)" /></el-icon>
                </div>
                <div class="notification-content">
                  <div class="notification-title">{{ item.title }}</div>
                  <div class="notification-desc">{{ item.content }}</div>
                  <div class="notification-time">{{ formatTime(item.time) }}</div>
                </div>
                <el-badge is-dot v-if="!item.read" />
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="案件预警" name="warning">
            <div v-if="warningNotifications.length === 0" class="empty-notification">
              <el-icon size="48"><CircleCheck /></el-icon>
              <span>暂无预警</span>
            </div>
            <div v-else class="notification-list">
              <div 
                v-for="item in warningNotifications" 
                :key="item.id" 
                class="notification-item warning"
                @click="handleNotificationClick(item)"
              >
                <div class="notification-icon warning">
                  <el-icon><Warning /></el-icon>
                </div>
                <div class="notification-content">
                  <div class="notification-title">{{ item.title }}</div>
                  <div class="notification-desc">{{ item.content }}</div>
                  <div class="notification-time">{{ formatTime(item.time) }}</div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="系统消息" name="system">
            <div v-if="systemNotifications.length === 0" class="empty-notification">
              <el-icon size="48"><InfoFilled /></el-icon>
              <span>暂无消息</span>
            </div>
            <div v-else class="notification-list">
              <div 
                v-for="item in systemNotifications" 
                :key="item.id" 
                class="notification-item"
                @click="handleNotificationClick(item)"
              >
                <div class="notification-icon system">
                  <el-icon><InfoFilled /></el-icon>
                </div>
                <div class="notification-content">
                  <div class="notification-title">{{ item.title }}</div>
                  <div class="notification-desc">{{ item.content }}</div>
                  <div class="notification-time">{{ formatTime(item.time) }}</div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      <template #footer>
        <div class="notification-footer">
          <el-button text @click="markAllAsRead">全部标为已读</el-button>
          <el-button text @click="clearNotifications">清空通知</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 全局搜索结果弹窗 -->
    <el-dialog
      v-model="showSearchDialog"
      title="搜索结果"
      width="700px"
      class="search-result-dialog"
      :close-on-click-modal="false"
    >
      <div class="search-result-header">
        <div class="result-summary">
          <span class="keyword-highlight">"{{ searchKeyword }}"</span>
          <span class="result-count">找到 {{ searchResults.length }} 个相关结果</span>
        </div>
        <div class="result-filters">
          <el-radio-group v-model="searchResultFilter" size="small">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button value="case">案件</el-radio-button>
            <el-radio-button value="document">文书</el-radio-button>
            <el-radio-button value="person">人员</el-radio-button>
          </el-radio-group>
        </div>
      </div>

      <div v-if="filteredSearchResults.length === 0" class="empty-search">
        <el-icon size="64"><Search /></el-icon>
        <div class="empty-title">未找到相关结果</div>
        <div class="empty-desc">请尝试其他关键词或使用高级搜索</div>
        <el-button type="primary" @click="openAdvancedSearchPanel">高级搜索</el-button>
      </div>

      <div v-else class="search-results">
        <div
          v-for="item in filteredSearchResults"
          :key="item.id"
          class="search-result-item"
          @click="goToResult(item)"
        >
          <div class="result-icon" :class="item.type">
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <div class="result-content">
            <div class="result-title" v-html="highlightResultText(item.title)" />
            <div class="result-desc" v-html="highlightResultText(item.description)" />
            <div class="result-meta">
              <el-tag v-if="item.stage" size="small">{{ item.stage }}</el-tag>
              <span v-if="item.department" class="meta-item">
                <el-icon><OfficeBuildingBuilding /></el-icon>
                {{ item.department }}
              </span>
              <span v-if="item.updateTime" class="meta-item">
                <el-icon><Clock /></el-icon>
                {{ item.updateTime }}
              </span>
            </div>
          </div>
          <div class="result-actions">
            <el-tag size="small" :type="getResultTypeTag(item.type)">{{ item.type }}</el-tag>
            <el-icon class="arrow-icon"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <div class="footer-left">
            <el-button link @click="clearSearchHistory">清空搜索历史</el-button>
          </div>
          <div class="footer-right">
            <el-button @click="showSearchDialog = false">关闭</el-button>
            <el-button type="primary" @click="openAdvancedSearchPanel">高级搜索</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <!-- 高级搜索面板 -->
    <AdvancedSearch
      :visible="advancedSearchPanelVisible"
      search-type="all"
      @search="handleAdvancedSearchResult"
      @close="advancedSearchPanelVisible = false"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, reactive, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import {
  Search,
  Plus,
  Refresh,
  FullScreen,
  Bell,
  User,
  Setting,
  QuestionFilled,
  SwitchButton,
  ArrowLeft,
  ArrowRight,
  HomeFilled,
  Warning,
  CircleCheck,
  InfoFilled,
  Document,
  FolderOpened,
  ChatDotRound,
  Timer,
  Files,
  BellFilled,
  Promotion,
  Message,
  Close,
  WarningFilled,
  OfficeBuilding,
  Clock
} from '@element-plus/icons-vue'
import GlobalSearchDropdown from './GlobalSearchDropdown.vue'
import AdvancedSearch from './AdvancedSearch.vue'
import { searchApi } from '@/api/search'
import { useWebSocketStore } from '@/store/websocket'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const websocketStore = useWebSocketStore()

// 侧边栏折叠状态
const sidebarCollapsed = ref(false)
const refreshing = ref(false)

// 全局搜索
const globalSearch = ref('')
const showSearchDialog = ref(false)
const searchResults = ref([])
const searchKeyword = ref('')
const searchResultFilter = ref('all')
const showSearchDropdown = ref(false)
const searchDropdownRef = ref(null)
const searchWrapperRef = ref(null)
const advancedSearchPanelVisible = ref(false)

// 搜索结果筛选
const filteredSearchResults = computed(() => {
  if (searchResultFilter.value === 'all') {
    return searchResults.value
  }
  return searchResults.value.filter(item => item.type === searchResultFilter.value)
})

// 处理搜索框聚焦
const handleSearchFocus = () => {
  showSearchDropdown.value = true
}

// 关闭搜索下拉
const closeSearchDropdown = () => {
  showSearchDropdown.value = false
}

// 处理搜索选择
const handleSearchSelect = (item) => {
  searchKeyword.value = item.text || globalSearch.value
}

// 打开高级搜索面板
const openAdvancedSearchPanel = () => {
  showSearchDropdown.value = false
  showSearchDialog.value = false
  advancedSearchPanelVisible.value = true
}

// 处理高级搜索结果
const handleAdvancedSearchResult = (params) => {
  console.log('高级搜索参数:', params)
  ElMessage.success('高级搜索完成')
  advancedSearchPanelVisible.value = false
}

// 高亮搜索结果文本
const highlightResultText = (text) => {
  if (!searchKeyword.value || !text) return text
  const regex = new RegExp(`(${searchKeyword.value})`, 'gi')
  return text.replace(regex, '<mark class="result-highlight">$1</mark>')
}

// 获取结果类型标签
const getResultTypeTag = (type) => {
  const types = {
    '案件': 'primary',
    '文书': 'success',
    '人员': 'warning'
  }
  return types[type] || 'info'
}

// 通知相关
const showNotificationPanel = ref(false)
const notificationTab = ref('all')

// 预警弹窗相关
const showWarningPopup = ref(false)
const currentWarning = ref(null)
const warningQueue = ref([])

// 通知列表
const notifications = ref([
  { id: 1, title: '案件即将超期提醒', content: '张三盗窃案距离超期还有3天', time: new Date(Date.now() - 1000 * 60 * 30), type: 'warning', read: false },
  { id: 2, title: '新案件分配', content: '李四故意伤害案已分配给您', time: new Date(Date.now() - 1000 * 60 * 60 * 2), type: 'info', read: false },
  { id: 3, title: '评查完成通知', content: '王五诈骗案已完成质量评查，评分92分', time: new Date(Date.now() - 1000 * 60 * 60 * 24), type: 'success', read: true },
  { id: 4, title: '系统更新', content: '系统将于本周六进行版本更新', time: new Date(Date.now() - 1000 * 60 * 60 * 48), type: 'system', read: true }
])

// 计算属性
const unreadCount = computed(() => notifications.value.filter(n => !n.read).length)
const warningNotifications = computed(() => notifications.value.filter(n => n.type === 'warning'))
const systemNotifications = computed(() => notifications.value.filter(n => n.type === 'system'))

// 角色权限映射 - 根据角色决定可以访问哪些子角色权限的菜单
const rolePermissionMap = {
  'ADMIN': ['CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER', 'SUPERVISOR'],
  'CASE_MANAGER': ['CASE_MANAGER'],
  'DEPT_HEAD': ['DEPT_HEAD'],
  'CASE_HANDLER': ['CASE_HANDLER'],
  'SUPERVISOR': ['SUPERVISOR']
}

// 角色对应的菜单项权限配置
const roleMenuConfig = {
  'ADMIN': {
    // 管理员拥有所有菜单权限
    allowedPaths: []
  },
  'CASE_MANAGER': {
    // 案件管理部门可访问的菜单路径
    allowedPaths: [
      '/app/case', '/app/case/list', '/app/case/card-fill-triple', '/app/case-detail-new', '/app/dashboard', '/app/warning', '/app/assessment',
      '/app/assessment/statistics', '/app/assessment/self', '/app/assessment/intelligent',
      '/app/asset', '/app/asset-lifecycle', '/app/asset-deadline-warning', '/app/fund-matching',
      '/app/document', '/app/document-auto', '/app/document-verify',
      '/app/cross-dept-message', '/app/supervision-dashboard', '/app/case-dashboard/admin'
    ]
  },
  'DEPT_HEAD': {
    // 部门负责人可访问的菜单路径
    allowedPaths: [
      '/app/case', '/app/case/list', '/app/case/card-fill-triple', '/app/case-detail-new', '/app/dashboard', '/app/warning', '/app/assessment',
      '/app/assessment/statistics', '/app/assessment/self', '/app/assessment/intelligent',
      '/app/asset', '/app/asset-lifecycle', '/app/asset-deadline-warning', '/app/fund-matching',
      '/app/document', '/app/document-auto', '/app/document-verify',
      '/app/cross-dept-message', '/app/supervision-dashboard', '/app/case-dashboard/admin'
    ]
  },
  'CASE_HANDLER': {
    // 承办人可访问的菜单路径
    allowedPaths: [
      '/app/case', '/app/case/list', '/app/case/card-fill-triple', '/app/case-detail-new', '/app/dashboard', '/app/assessment', '/app/assessment/self',
      '/app/assessment/statistics', '/app/assessment/intelligent',
      '/app/asset', '/app/asset-lifecycle', '/app/asset-deadline-warning', '/app/fund-matching',
      '/app/frequent-issues', '/app/document', '/app/document-auto', '/app/document-verify',
      '/app/cross-dept-message', '/app/case-dashboard/personal'
    ]
  },
  'SUPERVISOR': {
    // 监管人员可访问的菜单路径
    allowedPaths: [
      '/app/dashboard', '/app/supervision-dashboard'
    ]
  }
}

// 角色名称映射
const roleNameMap = {
  'ADMIN': '系统管理员',
  'CASE_MANAGER': '案件管理部门',
  'DEPT_HEAD': '部门负责人',
  'CASE_HANDLER': '承办人',
  'SUPERVISOR': '监管人员'
}

// 获取用户角色
const getUserRole = () => {
  const userInfo = userStore.userInfo || JSON.parse(localStorage.getItem('userInfo') || '{}')
  return userInfo.role || 'CASE_HANDLER'
}

// 获取角色显示名称
const getRoleDisplayName = (role) => {
  return roleNameMap[role] || role || ''
}

const visibleMenuList = computed(() => {
  const routes = router.getRoutes()
  const appRoute = routes.find(r => r.path === '/app')
  if (!appRoute) return []

  const userRole = getUserRole()
  const menuConfig = roleMenuConfig[userRole] || roleMenuConfig['CASE_HANDLER']

  const allChildren = appRoute.children.filter(child => {
    // 隐藏的菜单不显示
    if (child.meta?.hidden) return false
    // ADMIN 拥有所有菜单权限
    if (userRole === 'ADMIN') return true
    // 使用完整路径进行匹配（处理带参数的路由）
    const fullPath = '/app/' + child.path
    // 如果配置了 allowedPaths，则检查是否在允许列表中
    if (menuConfig.allowedPaths.length > 0) {
      // 支持带参数的路径匹配，如 /app/case-detail-new/:id 匹配 /app/case-detail-new
      const matched = menuConfig.allowedPaths.some(allowedPath => {
        if (fullPath.startsWith(allowedPath)) return true
        // 去掉路径参数后匹配
        const pathWithoutParams = fullPath.replace(/:[^/]+/g, '')
        const allowedWithoutParams = allowedPath.replace(/:[^/]+/g, '')
        if (pathWithoutParams.startsWith(allowedWithoutParams)) return true
        return false
      })
      return matched
    }
    // 默认检查 meta.roles
    if (!child.meta?.roles || child.meta.roles.length === 0) return true
    if (child.meta.roles.includes(userRole)) {
      return true
    }
    return false
  })

  // 构建嵌套菜单结构
  const parentMap = new Map()
  const result = []

  // 首先，将所有没有 parentPath 的项作为父菜单
  allChildren.forEach(child => {
    if (!child.meta?.parentPath) {
      // 添加 children 数组用于存放子菜单
      parentMap.set(child.path, { ...child, children: [] })
    }
  })

  // 然后，将有 parentPath 的项添加到对应的父菜单下
  allChildren.forEach(child => {
    if (child.meta?.parentPath) {
      // 从 parentPath 中提取父菜单的 path，例如 '/app/asset' -> 'asset'
      const parentPath = child.meta.parentPath.replace('/app/', '')
      if (parentMap.has(parentPath)) {
        parentMap.get(parentPath).children.push(child)
      }
    }
  })

  // 转换为数组，只返回父菜单（有子菜单的会被包含子菜单）
  result.push(...parentMap.values())

  return result
})

// 扁平化菜单列表（用于没有子菜单的父菜单项）
const flatMenuList = computed(() => {
  return visibleMenuList.value.filter(item => !item.children || item.children.length === 0)
})

// 有子菜单的父菜单
const parentMenuList = computed(() => {
  return visibleMenuList.value.filter(item => item.children && item.children.length > 0)
})

// 激活菜单
const activeMenu = computed(() => {
  return route.path
})

// 面包屑导航
const breadcrumbList = computed(() => {
  const matched = route.matched.filter(item => item.meta?.title && !item.meta?.hidden)
  return matched.slice(1).map(item => ({
    path: item.path,
    title: item.meta.title
  }))
})

const showBreadcrumb = computed(() => breadcrumbList.value.length > 0)

// 切换侧边栏
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
  localStorage.setItem('sidebar_collapsed', sidebarCollapsed.value)
}

// 回到首页
const goHome = () => {
  router.push('/')
}

// 全局搜索
const handleGlobalSearch = async () => {
  if (!globalSearch.value.trim()) return

  searchKeyword.value = globalSearch.value
  showSearchDropdown.value = false
  showSearchDialog.value = true

  try {
    // 调用真实API
    const response = await searchApi.globalSearch({
      keyword: globalSearch.value,
      type: searchResultFilter.value === 'all' ? undefined : searchResultFilter.value,
      page: 1,
      size: 20
    })

    if (response.data && response.data.results) {
      searchResults.value = response.data.results.map(item => ({
        ...item,
        icon: getIconForType(item.type)
      }))
    }
  } catch (error) {
    console.error('搜索失败:', error)
    // 降级到模拟数据
    searchResults.value = getMockSearchResults(globalSearch.value)
  }
}

// 根据类型获取图标组件
const getIconForType = (type) => {
  const icons = {
    '案件': FolderOpened,
    '文书': Document,
    '人员': User
  }
  return icons[type] || Document
}

// 获取模拟搜索结果
const getMockSearchResults = (keyword) => {
  const iconMap = {
    '案件': FolderOpened,
    '文书': Document,
    '人员': User
  }

  return [
    {
      id: 'case-1',
      title: `${keyword}盗窃案`,
      description: '〔2026〕J15号 - 审理阶段 - 第一检察部',
      type: '案件',
      icon: FolderOpened,
      path: '/app/case-detail-new/20260415-001',
      stage: '审理阶段',
      department: '第一检察部',
      updateTime: '2小时前'
    },
    {
      id: 'case-2',
      title: `${keyword}故意伤害案`,
      description: '〔2026〕J14号 - 受理阶段 - 第二检察部',
      type: '案件',
      icon: FolderOpened,
      path: '/app/case-detail-new/20260414-023',
      stage: '受理阶段',
      department: '第二检察部',
      updateTime: '5小时前'
    },
    {
      id: 'doc-1',
      title: `${keyword}起诉书（模板）`,
      description: '刑事案件起诉书标准模板，适用于盗窃、诈骗等案件',
      type: '文书',
      icon: Document,
      path: '/app/document',
      updateTime: '1天前'
    },
    {
      id: 'user-1',
      title: `${keyword}检察官`,
      description: '第一检察部 - 主办检察官',
      type: '人员',
      icon: User,
      path: '/app/user',
      department: '第一检察部',
      updateTime: ''
    }
  ].filter(item => {
    const kw = keyword.toLowerCase()
    return item.title.toLowerCase().includes(kw) ||
           item.description.toLowerCase().includes(kw)
  })
}

const goToResult = (item) => {
  showSearchDialog.value = false
  globalSearch.value = ''
  if (item.path) {
    router.push(item.path)
  }
}

// 清空搜索历史
const clearSearchHistory = () => {
  localStorage.removeItem('globalSearchHistory')
  ElMessage.success('搜索历史已清空')
}

// 刷新数据
const refreshData = async () => {
  refreshing.value = true
  ElMessage.success('数据已刷新')
  setTimeout(() => {
    refreshing.value = false
  }, 1000)
}

// 全屏
const toggleFullScreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

// 用户操作
const handleUserCommand = async (command) => {
  switch (command) {
    case 'logout':
      // 断开 WebSocket 连接
      websocketStore.disconnect()
      await userStore.logoutAction()
      router.push('/login')
      break
    case 'profile':
      router.push('/app/profile')
      break
    case 'settings':
      ElMessage.info('账号设置功能开发中')
      break
    case 'help':
      ElMessage.info('查看使用帮助')
      break
  }
}

// 快捷创建案件
const quickCreateCase = () => {
  ElMessage.info('新建案件功能开发中')
}

// 通知相关
const getNotificationIcon = (type) => {
  const icons = {
    warning: Warning,
    info: Message,
    success: CircleCheck,
    system: InfoFilled,
    promotion: Promotion
  }
  return icons[type] || BellFilled
}

const formatTime = (time) => {
  return dayjs(time).fromNow()
}

const handleNotificationClick = (item) => {
  item.read = true
  if (item.path) {
    router.push(item.path)
    showNotificationPanel.value = false
  }
}

const markAllAsRead = () => {
  notifications.value.forEach(n => n.read = true)
  ElMessage.success('已全部标为已读')
}

const clearNotifications = () => {
  notifications.value = []
  ElMessage.success('通知已清空')
}

// Logo 错误处理
const handleLogoError = (e) => {
  e.target.style.display = 'none'
}

// =============== 预警弹窗功能 ===============

// 预警类型名称
const getWarningTypeName = (type) => {
  const names = {
    deadline: '期限预警',
    document: '文书预警',
    property: '财物预警',
    procedure: '程序预警',
    quality: '质量预警',
    system: '系统通知'
  }
  return names[type] || '预警通知'
}

// 获取风险等级名称
const getLevelName = (level) => {
  const names = {
    high: '高风险',
    medium: '中风险',
    low: '低风险'
  }
  return names[level] || '提醒'
}

// 获取风险等级标签类型
const getLevelTagType = (level) => {
  const types = {
    high: 'danger',
    medium: 'warning',
    low: 'success'
  }
  return types[level] || 'info'
}

// 获取操作按钮文本
const getActionText = (level) => {
  const texts = {
    high: '立即处理',
    medium: '查看处理',
    low: '知道了'
  }
  return texts[level] || '查看'
}

// 关闭预警弹窗
const closeWarningPopup = () => {
  showWarningPopup.value = false
  // 延迟处理下一个预警
  setTimeout(() => {
    if (warningQueue.value.length > 0) {
      const next = warningQueue.value.shift()
      showWarning(next)
    }
  }, 300)
}

// 查看预警详情
const viewWarningDetail = () => {
  if (currentWarning.value?.path) {
    router.push(currentWarning.value.path)
  }
  closeWarningPopup()
}

// 处理预警
const handleWarningAction = (warning) => {
  if (warning.level === 'high') {
    // 高风险直接跳转处理
    if (warning.path) {
      router.push(warning.path)
    }
  }
  closeWarningPopup()
}

// 显示预警弹窗
const showWarning = (warning) => {
  currentWarning.value = warning
  showWarningPopup.value = true
}

// 添加预警到队列
const addWarning = (warning) => {
  warningQueue.value.push(warning)
  // 如果当前没有显示预警，立即显示
  if (!showWarningPopup.value) {
    const w = warningQueue.value.shift()
    showWarning(w)
  }
}

// 模拟推送预警（实际项目中应从WebSocket或轮询获取）
const simulateWarning = () => {
  const warningTypes = [
    { type: 'deadline', content: '张三盗窃案距离超期还有3天，请及时处理！', level: 'high' },
    { type: 'document', content: '李四案起诉书格式不规范，建议检查。', level: 'medium' },
    { type: 'property', content: '王五案涉案财物标签缺失，请补充。', level: 'medium' },
    { type: 'procedure', content: '陈某案缺少重要程序步骤记录。', level: 'low' }
  ]
  
  const randomWarning = warningTypes[Math.floor(Math.random() * warningTypes.length)]
  addWarning({
    ...randomWarning,
    time: dayjs().format('YYYY-MM-DD HH:mm'),
    id: Date.now(),
    path: '/app/warning'
  })
}

// 监听路由变化关闭通知面板
watch(() => route.path, () => {
  showNotificationPanel.value = false
})

// 快捷键支持
const handleKeydown = (e) => {
  // Ctrl+K 或 Cmd+K 打开搜索
  if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
    e.preventDefault()
    showSearchDropdown.value = true
    nextTick(() => {
      searchDropdownRef.value?.focus()
    })
  }
  if (e.key === 'Escape') {
    showSearchDialog.value = false
    showNotificationPanel.value = false
    showSearchDropdown.value = false
  }
}

// 点击外部关闭搜索下拉
const handleClickOutside = (e) => {
  if (searchWrapperRef.value && !searchWrapperRef.value.contains(e.target)) {
    showSearchDropdown.value = false
  }
}

onMounted(() => {
  // 恢复侧边栏状态
  const saved = localStorage.getItem('sidebar_collapsed')
  if (saved !== null) {
    sidebarCollapsed.value = saved === 'true'
  }

  // 获取用户信息
  if (userStore.token && !userStore.userInfo?.id) {
    userStore.getUserInfo().catch(() => {})
  }

  // 连接 WebSocket
  if (userStore.token) {
    websocketStore.connect()
  }

  // 添加键盘监听
  document.addEventListener('keydown', handleKeydown)

  // 添加点击外部关闭监听
  document.addEventListener('click', handleClickOutside)

  // 模拟定时推送预警（实际项目中移除）
  // setInterval(simulateWarning, 30000) // 每30秒模拟一次预警
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown)
  document.removeEventListener('click', handleClickOutside)
})

// 暴露方法供外部调用（如WebSocket推送）
defineExpose({
  addWarning,
  showWarning
})
</script>

<style scoped>
.app-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
  position: relative;
}

/* 顶部导航栏 */
.app-header {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 20px;
  flex-shrink: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.logo:hover {
  opacity: 0.8;
}

.logo-img {
  width: 32px;
  height: 32px;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #303133;
  letter-spacing: 2px;
}

.sidebar-toggle {
  font-size: 18px;
  padding: 8px;
}

.header-search {
  flex: 1;
  max-width: 500px;
  position: relative;
}

.header-search .search-shortcut {
  position: absolute;
  right: 80px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 11px;
  color: #909399;
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
  pointer-events: none;
}

.header-search:hover .search-shortcut {
  opacity: 0;
}

.global-search-input {
  width: 100%;
}

.global-search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  transition: all 0.3s;
}

.global-search-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.quick-actions {
  display: flex;
  gap: 8px;
}

.notification-wrapper {
  margin-left: 8px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #f5f7fa;
}

.user-details {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  line-height: 1.3;
}

.user-name {
  font-size: 14px;
  color: #303133;
}

.user-role {
  font-size: 11px;
  color: #909399;
}

/* 主容器 */
.app-container {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* 侧边栏 */
.app-sidebar {
  width: 200px;
  background: #304156;
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
  flex-shrink: 0;
  overflow: hidden;
}

.app-sidebar.collapsed {
  width: 64px;
}

.app-sidebar :deep(.el-menu) {
  border-right: none;
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

.app-sidebar :deep(.el-menu:not(.el-menu--collapse) ) {
  width: 200px;
}

.app-sidebar :deep(.el-menu-item) {
  height: 56px;
  line-height: 56px;
}

.app-sidebar :deep(.el-menu-item span) {
  margin-left: 10px;
}

.menu-badge {
  margin-left: 8px;
}

/* 子菜单样式 */
.sub-menu-item {
  padding-left: 52px !important;
  font-size: 13px;
}

.sub-menu-item::before {
  content: '';
  position: absolute;
  left: 32px;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: #bfcbd9;
}

.app-sidebar:not(.collapsed) .sub-menu-item {
  padding-left: 64px !important;
}

.app-sidebar:not(.collapsed) .sub-menu-item::before {
  left: 44px;
}

/* 侧边栏折叠时隐藏子菜单 */
.app-sidebar.collapsed .sub-menu-item {
  display: none;
}

.sidebar-footer {
  padding: 12px;
  border-top: 1px solid #1f2d3d;
  flex-shrink: 0;
}

.collapse-trigger {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 8px;
  color: #bfcbd9;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
}

.collapse-trigger:hover {
  background: #263445;
  color: #fff;
}

/* 主内容区 */
.app-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #f0f2f5;
}

.breadcrumb-wrapper {
  padding: 12px 20px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
}

.breadcrumb-wrapper :deep(.el-breadcrumb__item) {
  display: flex;
  align-items: center;
}

.breadcrumb-wrapper :deep(.el-breadcrumb__inner) {
  display: flex;
  align-items: center;
  gap: 4px;
}

.page-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.page-content.no-breadcrumb {
  padding-top: 0;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 微信风格预警弹窗 */
.warning-popup {
  position: fixed;
  top: 80px;
  right: 20px;
  width: 360px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  z-index: 2000;
  overflow: hidden;
  border: 1px solid #e4e7ed;
}

.warning-popup.high {
  border-top: 4px solid #f56c6c;
}

.warning-popup.medium {
  border-top: 4px solid #e6a23c;
}

.warning-popup.low {
  border-top: 4px solid #67c23a;
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.popup-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.warning-icon {
  color: #f56c6c;
  font-size: 18px;
}

.info-icon {
  color: #e6a23c;
  font-size: 18px;
}

.success-icon {
  color: #67c23a;
  font-size: 18px;
}

.close-btn {
  padding: 4px;
  color: #909399;
}

.close-btn:hover {
  color: #303133;
}

.popup-body {
  padding: 16px;
}

.popup-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 12px;
}

.popup-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.popup-time {
  font-size: 12px;
  color: #909399;
}

.popup-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 12px 16px;
  background: #fafafa;
  border-top: 1px solid #ebeef5;
}

/* 弹窗动画 */
.popup-enter-active {
  animation: slideIn 0.3s ease-out;
}

.popup-leave-active {
  animation: slideOut 0.2s ease-in;
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@keyframes slideOut {
  from {
    transform: translateX(0);
    opacity: 1;
  }
  to {
    transform: translateX(100%);
    opacity: 0;
  }
}

/* 通知面板 */
.notification-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.notification-panel :deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
}

.empty-notification {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #909399;
  gap: 12px;
}

.notification-list {
  display: flex;
  flex-direction: column;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.notification-item:hover {
  background: #f5f7fa;
}

.notification-item.unread {
  background: #f0f9ff;
}

.notification-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.notification-icon.warning {
  background: linear-gradient(135deg, #e6a23c, #f56c6c);
}

.notification-icon.info {
  background: linear-gradient(135deg, #409eff, #67c23a);
}

.notification-icon.success {
  background: linear-gradient(135deg, #67c23a, #95d475);
}

.notification-icon.system {
  background: linear-gradient(135deg, #909399, #c0c4cc);
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.notification-desc {
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}

.notification-footer {
  display: flex;
  justify-content: space-between;
  padding: 12px 20px;
  border-top: 1px solid #e4e7ed;
}

/* 搜索结果 */
.empty-search {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #909399;
  gap: 12px;
}

.search-results {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 500px;
  overflow-y: auto;
}

.search-result-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  background: #fafafa;
}

.search-result-item:hover {
  background: #f0f7ff;
  transform: translateX(4px);
}

.result-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.result-icon.case {
  background: linear-gradient(135deg, #409eff, #67c23a);
  color: #fff;
}

.result-icon.document {
  background: linear-gradient(135deg, #67c23a, #95d475);
  color: #fff;
}

.result-icon.person {
  background: linear-gradient(135deg, #e6a23c, #f56c6c);
  color: #fff;
}

.result-icon .el-icon {
  font-size: 24px;
}

.result-content {
  flex: 1;
  min-width: 0;
}

.result-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.result-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:deep(.result-highlight) {
  color: #409eff;
  font-weight: 600;
  background: transparent;
}

.result-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.result-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.arrow-icon {
  font-size: 16px;
  color: #c0c4cc;
  transition: all 0.2s;
}

.search-result-item:hover .arrow-icon {
  color: #409eff;
  transform: translateX(4px);
}

/* 搜索结果对话框样式 */
.search-result-dialog :deep(.el-dialog__body) {
  padding: 0 20px 20px;
}

.search-result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 16px;
}

.result-summary {
  display: flex;
  align-items: center;
  gap: 8px;
}

.keyword-highlight {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.result-count {
  font-size: 14px;
  color: #909399;
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  width: 100%;
}

.footer-left, .footer-right {
  display: flex;
  gap: 12px;
}

/* 高级搜索抽屉 */
.advanced-search-drawer .el-drawer__body {
  padding: 0;
}
</style>
