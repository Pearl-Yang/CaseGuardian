<template>
  <div class="dashboard-page">
    <!-- 轮播图区域 -->
    <div class="carousel-section">
      <el-carousel :interval="5000" trigger="click" height="280px" indicator-position="outside" arrow="hover">
        <el-carousel-item v-for="(slide, index) in carouselSlides" :key="index">
          <div class="carousel-slide">
            <div class="slide-bg">
              <img :src="slide.image" :alt="slide.title" />
              <div class="slide-overlay" :style="{ background: slide.overlayGradient }"></div>
            </div>
            <div class="slide-content">
              <div class="slide-text">
                <div class="slide-badge">{{ slide.badge }}</div>
                <h2 class="slide-title">{{ slide.title }}</h2>
                <p class="slide-desc">{{ slide.desc }}</p>
                <div class="slide-actions">
                  <el-button type="primary" @click="handleSlideAction(slide.action)">
                    {{ slide.actionText }}
                  </el-button>
                </div>
              </div>
              <div class="slide-stats">
                <div v-for="stat in slide.stats" :key="stat.label" class="slide-stat-item">
                  <div class="stat-value">{{ stat.value }}</div>
                  <div class="stat-label">{{ stat.label }}</div>
                </div>
              </div>
            </div>
            <div class="slide-decoration">
              <div class="decoration-circle circle-1"></div>
              <div class="decoration-circle circle-2"></div>
              <div class="decoration-circle circle-3"></div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 快捷入口 -->
    <div class="quick-entry-section">
      <div class="section-header">
        <h3 class="section-title">
          <el-icon><Grid /></el-icon>
          快捷入口
        </h3>
      </div>
      <div class="quick-entry-grid">
        <div 
          v-for="entry in quickEntries" 
          :key="entry.id" 
          class="quick-entry-card"
          :style="{ '--entry-color': entry.color }"
          @click="handleQuickEntry(entry)"
        >
          <div class="entry-icon">
            <el-icon><component :is="entry.icon" /></el-icon>
          </div>
          <div class="entry-info">
            <span class="entry-name">{{ entry.name }}</span>
            <span class="entry-desc">{{ entry.desc }}</span>
          </div>
          <el-badge v-if="entry.badge" :value="entry.badge" type="danger" class="entry-badge" />
        </div>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="main-dashboard-grid">
      <!-- 我的案件 -->
      <el-card class="dashboard-card my-cases-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <div class="card-title">
              <el-icon><FolderOpened /></el-icon>
              <span>{{ getCaseListTitle() }}</span>
            </div>
            <div class="card-actions">
              <el-radio-group v-model="caseFilter" size="small">
                <el-radio-button label="all">全部</el-radio-button>
                <el-radio-button label="processing">办理中</el-radio-button>
                <el-radio-button label="pending">待处理</el-radio-button>
              </el-radio-group>
              <el-button link type="primary" @click="goTo('/app/case')">查看全部</el-button>
            </div>
          </div>
        </template>
        <div v-if="loadingCases" class="card-loading">
          <el-skeleton :rows="4" animated />
        </div>
        <div v-else-if="myCases.length === 0" class="card-empty">
          <el-icon size="48"><FolderOpened /></el-icon>
          <span>暂无案件</span>
          <el-button type="primary" @click="quickCreate">创建第一个案件</el-button>
        </div>
        <div v-else class="case-list">
          <div 
            v-for="caseItem in filteredMyCases" 
            :key="caseItem.id" 
            class="case-item"
            @click="goToCaseDetail(caseItem)"
          >
            <div class="case-main">
              <div class="case-type-badge" :class="caseItem.caseType">
                {{ getCaseTypeName(caseItem.caseType) }}
              </div>
              <div class="case-info">
                <div class="case-name">{{ caseItem.caseName }}</div>
                <div class="case-meta">
                  <span class="case-no">{{ caseItem.caseNo }}</span>
                  <span class="case-stage">{{ getStageName(caseItem.stage) }}</span>
                </div>
              </div>
            </div>
            <div class="case-right">
              <div class="case-progress">
                <el-progress 
                  type="circle" 
                  :percentage="caseItem.progress" 
                  :width="50"
                  :stroke-width="4"
                  :color="getProgressColor(caseItem.progress)"
                />
              </div>
              <div class="case-days" :class="{ warning: caseItem.daysLeft <= 3, danger: caseItem.daysLeft < 0 }">
                <template v-if="caseItem.daysLeft >= 0">
                  剩余 <strong>{{ caseItem.daysLeft }}</strong> 天
                </template>
                <template v-else>
                  已超期 <strong>{{ Math.abs(caseItem.daysLeft) }}</strong> 天
                </template>
              </div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 待办任务 -->
      <el-card class="dashboard-card todo-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <div class="card-title">
              <el-icon><Tickets /></el-icon>
              <span>待办任务</span>
              <el-badge :value="pendingTasks.length" type="danger" />
            </div>
            <el-button link type="primary">查看全部</el-button>
          </div>
        </template>
        <div v-if="pendingTasks.length === 0" class="card-empty">
          <el-icon size="48"><CircleCheck /></el-icon>
          <span>暂无待办任务</span>
        </div>
        <div v-else class="todo-list">
          <div 
            v-for="task in pendingTasks.slice(0, 5)" 
            :key="task.id" 
            class="todo-item"
            :class="{ urgent: task.urgent }"
          >
            <div class="todo-checkbox">
              <el-checkbox @change="handleTaskComplete(task)" />
            </div>
            <div class="todo-content">
              <div class="todo-title">{{ task.title }}</div>
              <div class="todo-meta">
                <el-tag size="small" :type="getTaskTypeTag(task.type)">{{ task.typeName }}</el-tag>
                <span class="todo-time">{{ formatTime(task.deadline) }}</span>
              </div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 风险预警 -->
      <el-card class="dashboard-card warning-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <div class="card-title">
              <el-icon><WarningFilled /></el-icon>
              <span>风险预警</span>
              <el-badge v-if="warnings.length > 0" :value="warnings.length" type="danger" />
            </div>
            <el-button link type="primary" @click="goTo('/app/warning')">查看全部</el-button>
          </div>
        </template>
        <div v-if="warnings.length === 0" class="card-empty success">
          <el-icon size="48"><CircleCheck /></el-icon>
          <span>暂无预警</span>
        </div>
        <div v-else class="warning-list">
          <div 
            v-for="warning in warnings.slice(0, 4)" 
            :key="warning.id" 
            class="warning-item"
            :class="'level-' + warning.level"
            @click="handleWarningClick(warning)"
          >
            <div class="warning-indicator"></div>
            <div class="warning-content">
              <div class="warning-title">{{ warning.title }}</div>
              <div class="warning-desc">{{ warning.content }}</div>
              <div class="warning-footer">
                <span class="warning-case">{{ warning.caseName }}</span>
                <span class="warning-time">{{ formatTime(warning.time) }}</span>
              </div>
            </div>
            <el-button size="small" type="primary" @click.stop="handleWarning(warning)">
              处理
            </el-button>
          </div>
        </div>
      </el-card>

      <!-- 最近操作 -->
      <el-card class="dashboard-card recent-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <div class="card-title">
              <el-icon><Clock /></el-icon>
              <span>最近操作</span>
            </div>
            <el-button link type="primary" @click="goTo('/app/profile')">操作记录</el-button>
          </div>
        </template>
        <el-timeline>
          <el-timeline-item
            v-for="(activity, index) in recentActivities"
            :key="index"
            :icon="getActivityIcon(activity.type)"
            :color="getActivityColor(activity.type)"
            :timestamp="formatTime(activity.time)"
            placement="top"
          >
            <div class="activity-item">
              <span class="activity-user">{{ activity.user }}</span>
              <span class="activity-action">{{ activity.action }}</span>
              <span class="activity-target" v-if="activity.target">{{ activity.target }}</span>
            </div>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </div>

    <!-- 工作日历 -->
    <el-card class="calendar-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <el-icon><Calendar /></el-icon>
            <span>工作日历</span>
            <el-tag size="small" type="info">待办: {{ todayEventCount }} 项</el-tag>
          </div>
          <div class="calendar-actions">
            <el-button type="primary" size="small" @click="openAddEventDialog">
              <el-icon><Plus /></el-icon>
              添加日程
            </el-button>
            <el-button size="small" @click="loadRemindersFromApi" :loading="loadingReminders">
              <el-icon><RefreshRight /></el-icon>
              刷新
            </el-button>
            <div class="calendar-nav">
              <el-button circle size="small" @click="prevMonth">
                <el-icon><ArrowLeft /></el-icon>
              </el-button>
              <span class="current-month">{{ currentMonthStr }}</span>
              <el-button circle size="small" @click="nextMonth">
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </template>
      
      <!-- 图例 -->
      <div class="calendar-legend">
        <span class="legend-item"><span class="legend-dot todo"></span>待办任务</span>
        <span class="legend-item"><span class="legend-dot reminder"></span>自定义提醒</span>
        <span class="legend-item"><span class="legend-dot deadline"></span>案件期限</span>
      </div>
      
      <div class="calendar-content">
        <div class="calendar-weekdays">
          <span v-for="day in weekdays" :key="day">{{ day }}</span>
        </div>
        <div class="calendar-days">
          <div 
            v-for="(day, index) in calendarDays" 
            :key="index" 
            class="calendar-day"
            :class="{ 
              'other-month': !day.isCurrentMonth,
              'today': day.isToday,
              'selected': day.isSelected,
              'has-todo': day.hasTodo,
              'has-reminder': day.hasReminder,
              'has-deadline': day.hasDeadline
            }"
            @click="selectDay(day)"
          >
            <span class="day-number">{{ day.date }}</span>
            <div class="day-indicators">
              <span v-if="day.hasTodo" class="indicator-dot todo"></span>
              <span v-if="day.hasReminder" class="indicator-dot reminder"></span>
              <span v-if="day.hasDeadline" class="indicator-dot deadline"></span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 选中日期的日程详情 -->
      <div class="calendar-events" v-if="selectedDate">
        <div class="events-header">
          <div class="events-title">{{ selectedDateStr }} 日程安排</div>
          <el-button type="primary" size="small" link @click="openAddEventDialog(selectedDate)">
            <el-icon><Plus /></el-icon> 添加
          </el-button>
        </div>
        
        <div v-if="selectedDayEvents.length === 0" class="events-empty">
          <el-icon size="32"><Calendar /></el-icon>
          <span>暂无日程安排</span>
        </div>
        
        <div v-else class="events-list">
          <!-- 待办任务 -->
          <div v-if="selectedDayTodos.length > 0" class="event-section">
            <div class="event-section-title">
              <el-icon><Tickets /></el-icon>
              待办任务 ({{ selectedDayTodos.length }})
            </div>
            <div v-for="event in selectedDayTodos" :key="'todo-' + event.id" class="event-item" :class="event.type">
              <div class="event-type-icon">
                <el-icon v-if="event.urgent"><WarningFilled /></el-icon>
                <el-icon v-else><Timer /></el-icon>
              </div>
              <div class="event-main">
                <div class="event-title">{{ event.title }}</div>
                <div class="event-meta">
                  <el-tag size="small" :type="getTaskTypeTag(event.taskType)">{{ event.typeName }}</el-tag>
                  <span class="event-time" v-if="event.time">{{ event.time }}</span>
                </div>
              </div>
              <el-button size="small" type="success" circle @click="completeTodo(event)">
                <el-icon><Check /></el-icon>
              </el-button>
            </div>
          </div>
          
          <!-- 自定义提醒 -->
          <div v-if="selectedDayReminders.length > 0" class="event-section">
            <div class="event-section-title">
              <el-icon><Bell /></el-icon>
              自定义提醒 ({{ selectedDayReminders.length }})
            </div>
            <div v-for="event in selectedDayReminders" :key="'reminder-' + event.id" class="event-item reminder">
              <div class="event-type-icon">
                <el-icon><Bell /></el-icon>
              </div>
              <div class="event-main">
                <div class="event-title">{{ event.title }}</div>
                <div class="event-desc" v-if="event.description">{{ event.description }}</div>
                <div class="event-meta">
                  <el-tag size="small" :type="getReminderTagType(event.reminderType)">{{ getReminderTypeName(event.reminderType) }}</el-tag>
                  <span class="event-time" v-if="event.time">{{ event.time }}</span>
                </div>
              </div>
              <div class="event-actions">
                <el-button size="small" link @click="editReminder(event)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button size="small" link type="danger" @click="deleteReminder(event)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
          
          <!-- 案件期限 -->
          <div v-if="selectedDayDeadlines.length > 0" class="event-section">
            <div class="event-section-title">
              <el-icon><Clock /></el-icon>
              案件期限 ({{ selectedDayDeadlines.length }})
            </div>
            <div v-for="event in selectedDayDeadlines" :key="'deadline-' + event.id" class="event-item deadline" @click="goToCaseDetail(event)">
              <div class="event-type-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="event-main">
                <div class="event-title">{{ event.title }}</div>
                <div class="event-desc" v-if="event.description">{{ event.description }}</div>
                <div class="event-meta">
                  <el-tag size="small" :type="event.isOverdue ? 'danger' : 'warning'">
                    {{ event.isOverdue ? '已超期' : '距截止' }} {{ event.daysLeft }}天
                  </el-tag>
                  <span class="event-case" v-if="event.caseName">{{ event.caseName }}</span>
                </div>
              </div>
              <el-button size="small" link type="primary">
                <el-icon><View /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>
    
    <!-- 添加/编辑日程对话框 -->
    <el-dialog
      v-model="eventDialogVisible"
      :title="editingEvent ? '编辑日程' : '添加日程'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="eventForm" :rules="eventFormRules" ref="eventFormRef" label-width="100px">
        <el-form-item label="日程类型" prop="reminderType">
          <el-select v-model="eventForm.reminderType" placeholder="请选择日程类型" style="width: 100%">
            <el-option label="💼 工作会议" value="meeting" />
            <el-option label="📄 文书提交" value="document" />
            <el-option label="👥 客户沟通" value="meeting_client" />
            <el-option label="📋 案件跟进" value="case_follow" />
            <el-option label="⏰ 其他提醒" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="日程标题" prop="title">
          <el-input v-model="eventForm.title" placeholder="请输入日程标题" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="日程日期" prop="date">
          <el-date-picker
            v-model="eventForm.date"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="提醒时间" prop="time">
          <el-time-picker
            v-model="eventForm.time"
            placeholder="选择时间（可选）"
            style="width: 100%"
            format="HH:mm"
            value-format="HH:mm"
          />
        </el-form-item>
        <el-form-item label="关联案件" prop="caseId">
          <el-select v-model="eventForm.caseId" placeholder="选择关联案件（可选）" clearable style="width: 100%">
            <el-option
              v-for="c in myCases"
              :key="c.id"
              :label="c.caseName + ' (' + c.caseNo + ')'"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注描述" prop="description">
          <el-input
            v-model="eventForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入备注描述（可选）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="提醒设置">
          <el-switch v-model="eventForm.reminderEnabled" active-text="启用提醒" />
        </el-form-item>
        <el-form-item v-if="eventForm.reminderEnabled" label="提前提醒">
          <el-select v-model="eventForm.reminderBefore" style="width: 100%">
            <el-option label="当天提醒" :value="0" />
            <el-option label="提前15分钟" :value="15" />
            <el-option label="提前30分钟" :value="30" />
            <el-option label="提前1小时" :value="60" />
            <el-option label="提前1天" :value="1440" />
            <el-option label="提前2天" :value="2880" />
            <el-option label="提前3天" :value="4320" />
            <el-option label="提前5天" :value="7200" />
            <el-option label="提前1周" :value="10080" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="eventForm.reminderEnabled" label="自定义提前">
          <div class="custom-reminder-days">
            <el-input-number v-model="eventForm.reminderAheadDays" :min="0" :max="30" size="small" />
            <span class="reminder-unit">个自然日前提醒</span>
          </div>
          <div class="reminder-hint">
            <el-icon><InfoFilled /></el-icon>
            <span>支持承办人自主设定在截止日期前若干自然日触发提醒</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="eventDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEvent">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getTodayTodos,
  getTodoList,
  completeTodo as apiCompleteTodo,
  getCalendarEvents,
  getEventsByDate,
  getUpcomingDeadlines,
  getOverdueDeadlines,
  createReminder as apiCreateReminder,
  updateReminder as apiUpdateReminder,
  deleteReminder as apiDeleteReminder,
  getCaseReminders
} from '@/api/workCalendar'
import {
  Plus,
  Refresh,
  Grid,
  FolderOpened,
  Document,
  CircleCheck,
  WarningFilled,
  TrendCharts,
  Reading,
  Star,
  Timer,
  Clock,
  Tickets,
  Calendar,
  ArrowLeft,
  ArrowRight,
  ChatDotRound,
  Edit,
  Upload,
  Check,
  Promotion,
  SetUp,
  Wallet,
  Message,
  DataLine,
  User,
  View,
  Cpu,
  Money,
  DocumentChecked,
  Monitor,
  Bell,
  Delete,
  RefreshRight,
  InfoFilled
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

// 加载状态
const loadingCases = ref(false)

// 获取用户角色
const getUserRole = () => {
  const userInfo = userStore.userInfo || JSON.parse(localStorage.getItem('userInfo') || '{}')
  return userInfo.role || 'CASE_HANDLER'
}

// 获取问候语 - 根据角色定制
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
})

// 今日统计 - 根据角色变化
const todayStats = computed(() => {
  const role = getUserRole()
  const statsMap = {
    'ADMIN': { newCases: 15, pendingTasks: 32, warnings: 12 },
    'CASE_MANAGER': { newCases: 8, pendingTasks: 18, warnings: 7 },
    'DEPT_HEAD': { newCases: 5, pendingTasks: 12, warnings: 4 },
    'CASE_HANDLER': { newCases: 3, pendingTasks: 8, warnings: 2 },
    'SUPERVISOR': { newCases: 0, pendingTasks: 5, warnings: 3 }
  }
  return statsMap[role] || statsMap['CASE_HANDLER']
})

// 快捷入口 - 根据角色动态配置
const quickEntries = computed(() => {
  const role = getUserRole()
  
  // 基础入口（所有角色都有）
  const baseEntries = []
  
  // 案件管理部门和ADMIN专属
  const managerEntries = [
    { id: 1, name: '案件管理', desc: '管理所有案件', icon: 'FolderOpened', color: '#409eff', path: '/app/case', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD'] },
    { id: 2, name: '风险预警', desc: '风险监控预警', icon: 'WarningFilled', color: '#f56c6c', path: '/app/warning', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD'] },
    { id: 3, name: '财物管理', desc: '涉案财物管理', icon: 'Wallet', color: '#3498db', path: '/app/asset', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD'] },
    { id: 4, name: '数据驾驶舱', desc: '可视化数据分析', icon: 'TrendCharts', color: '#8e44ad', path: '/app/dashboard/cockpit', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD'] },
    { id: 5, name: '协同监督', desc: '跨部门监督', icon: 'DataLine', color: '#16a085', path: '/app/supervision-dashboard', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD'] },
    { id: 6, name: '款项匹配', desc: '涉案款项匹配', icon: 'Money', color: '#f39c12', path: '/app/fund-matching', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD'] }
  ]
  
  // 通用入口
  const commonEntries = [
    { id: 7, name: '质量评查', desc: '案件质量检查', icon: 'CircleCheck', color: '#e6a23c', path: '/app/assessment', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER'] },
    { id: 8, name: '智能评查', desc: 'AI智能评查', icon: 'Cpu', color: '#9b59b6', path: '/app/intelligent-assessment', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD'] },
    { id: 9, name: '文书管理', desc: '文书上传与识别', icon: 'Document', color: '#67c23a', path: '/app/document', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER'] },
    { id: 10, name: '文书生成', desc: '智能文书生成', icon: 'Document', color: '#27ae60', path: '/app/document-auto', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER'] },
    { id: 11, name: '文书校验', desc: '文书智能校对', icon: 'DocumentChecked', color: '#e74c3c', path: '/app/document-verify', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER'] },
    { id: 12, name: '案件自查', desc: '承办人自查', icon: 'Edit', color: '#3498db', path: '/app/self-assessment', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER'] },
    { id: 13, name: '多发问题', desc: '常见问题分析', icon: 'WarningFilled', color: '#e74c3c', path: '/app/frequent-issues', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER'] },
    { id: 14, name: '跨部门消息', desc: '公检法消息互通', icon: 'Message', color: '#2980b9', path: '/app/cross-dept-message', roles: ['ADMIN', 'CASE_MANAGER', 'DEPT_HEAD', 'CASE_HANDLER'] }
  ]
  
  // 管理员专属
  const adminEntries = [
    { id: 15, name: '用户管理', desc: '系统用户管理', icon: 'User', color: '#2c3e50', path: '/app/user', roles: ['ADMIN'] },
    { id: 16, name: '规则引擎', desc: '配置业务规则', icon: 'SetUp', color: '#16a085', path: '/app/rule', roles: ['ADMIN'] }
  ]
  
  // 监管人员专属
  const supervisorEntries = [
    { id: 17, name: '协同监督', desc: '协同监督看板', icon: 'View', color: '#16a085', path: '/app/supervision-dashboard', roles: ['SUPERVISOR'] }
  ]
  
  // 根据角色过滤入口
  const allEntries = [...managerEntries, ...commonEntries, ...adminEntries, ...supervisorEntries]
  return allEntries.filter(entry => entry.roles.includes(role)).map(entry => ({
    id: entry.id,
    name: entry.name,
    desc: entry.desc,
    icon: entry.icon,
    color: entry.color,
    path: entry.path
  }))
})

// 我的案件 - 根据角色显示不同范围
const myCases = computed(() => {
  const role = getUserRole()
  const allCases = [
    { id: 1, caseName: '张三盗窃案', caseNo: '〔2026〕J15号', caseType: 'criminal', stage: 'trial', progress: 75, daysLeft: 2 },
    { id: 2, caseName: '李四故意伤害案', caseNo: '〔2026〕J14号', caseType: 'criminal', stage: 'filing', progress: 25, daysLeft: 5 },
    { id: 3, caseName: '王五诈骗案', caseNo: '〔2026〕J13号', caseType: 'criminal', stage: 'adjudication', progress: 60, daysLeft: 12 },
    { id: 4, caseName: '赵六合同纠纷案', caseNo: '〔2026〕J12号', caseType: 'civil', stage: 'execution', progress: 90, daysLeft: -1 },
    { id: 5, caseName: '周七行政处罚案', caseNo: '〔2026〕J11号', caseType: 'administrative', stage: 'trial', progress: 40, daysLeft: 18 },
    { id: 6, caseName: '陈八诈骗案(部门)', caseNo: '〔2026〕J20号', caseType: 'criminal', stage: 'trial', progress: 55, daysLeft: 8 },
    { id: 7, caseName: '刘九盗窃案(部门)', caseNo: '〔2026〕J19号', caseType: 'criminal', stage: 'filing', progress: 15, daysLeft: 15 }
  ]
  
  // CASE_HANDLER 只能看到自己负责的案件
  if (role === 'CASE_HANDLER') {
    return allCases.slice(0, 3)
  }
  // DEPT_HEAD 可以看到本部门的案件
  if (role === 'DEPT_HEAD') {
    return allCases.slice(0, 5)
  }
  // CASE_MANAGER 和 ADMIN 可以看到所有案件
  return allCases
})

// 获取案件列表标题 - 根据角色显示不同标题
const getCaseListTitle = () => {
  const role = getUserRole()
  const titleMap = {
    'ADMIN': '全院案件总览',
    'CASE_MANAGER': '部门案件管理',
    'DEPT_HEAD': '本部门案件',
    'CASE_HANDLER': '我的案件',
    'SUPERVISOR': '监督案件'
  }
  return titleMap[role] || '我的案件'
}

const caseFilter = ref('all')

const filteredMyCases = computed(() => {
  if (caseFilter.value === 'all') return myCases.value
  if (caseFilter.value === 'processing') return myCases.value.filter(c => c.progress > 0 && c.progress < 100)
  if (caseFilter.value === 'pending') return myCases.value.filter(c => c.daysLeft <= 3)
  return myCases.value
})

// 待办任务 - 根据角色显示不同任务
const pendingTasks = computed(() => {
  const role = getUserRole()
  
  const adminTasks = [
    { id: 1, title: '审批部门案件分配申请', type: 'approval', typeName: '审批', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24), urgent: true },
    { id: 2, title: '审核规则引擎配置变更', type: 'review', typeName: '审核', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 2), urgent: false },
    { id: 3, title: '审查新用户注册申请', type: 'document', typeName: '审批', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 3), urgent: false },
    { id: 4, title: '查看全院案件统计报告', type: 'report', typeName: '报告', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 5), urgent: false },
    { id: 5, title: '组织案件评查会议', type: 'meeting', typeName: '会议', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 7), urgent: false }
  ]
  
  const managerTasks = [
    { id: 1, title: '审查张三案起诉意见书', type: 'document', typeName: '文书审查', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24), urgent: true },
    { id: 2, title: '审批部门财物处置申请', type: 'approval', typeName: '审批', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 2), urgent: false },
    { id: 3, title: '组织案件质量评查', type: 'quality', typeName: '质量评查', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 3), urgent: false },
    { id: 4, title: '查看部门案件进度', type: 'report', typeName: '报告', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 5), urgent: false },
    { id: 5, title: '协调跨部门案件', type: 'coordination', typeName: '协调', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 7), urgent: false }
  ]
  
  const handlerTasks = [
    { id: 1, title: '审查张三案起诉意见书', type: 'document', typeName: '文书审查', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24), urgent: true },
    { id: 2, title: '补充李四案证据材料', type: 'evidence', typeName: '证据补充', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 2), urgent: false },
    { id: 3, title: '完成案件质量自查', type: 'quality', typeName: '质量自查', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 3), urgent: false },
    { id: 4, title: '更新案件进度信息', type: 'update', typeName: '信息更新', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 5), urgent: false },
    { id: 5, title: '提交下周工作计划', type: 'report', typeName: '工作报告', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 7), urgent: false }
  ]
  
  const supervisorTasks = [
    { id: 1, title: '审查监督案件处理情况', type: 'review', typeName: '监督', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24), urgent: true },
    { id: 2, title: '查看协同监督数据', type: 'data', typeName: '查看', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 3), urgent: false },
    { id: 3, title: '生成监督报告', type: 'report', typeName: '报告', deadline: new Date(Date.now() + 1000 * 60 * 60 * 24 * 7), urgent: false }
  ]
  
  const taskMap = {
    'ADMIN': adminTasks,
    'CASE_MANAGER': managerTasks,
    'DEPT_HEAD': managerTasks,
    'CASE_HANDLER': handlerTasks,
    'SUPERVISOR': supervisorTasks
  }
  
  return taskMap[role] || handlerTasks
})

// 风险预警 - 根据角色显示不同范围的预警
const warnings = computed(() => {
  const role = getUserRole()
  
  const allWarnings = [
    { id: 1, title: '案件即将超期', content: '距离审结期限还有2天，请尽快处理', caseName: '张三盗窃案', level: 'critical', time: new Date(Date.now() - 1000 * 60 * 30), path: '/app/case-detail-new/1' },
    { id: 2, title: '文书格式不规范', content: '起诉书缺少盖章，请补充', caseName: '李四故意伤害案', level: 'major', time: new Date(Date.now() - 1000 * 60 * 60 * 2), path: '/app/case-detail-new/2' },
    { id: 3, title: '证据链不完整', content: '缺少关键证人证言', caseName: '王五诈骗案', level: 'warning', time: new Date(Date.now() - 1000 * 60 * 60 * 5), path: '/app/case-detail-new/3' },
    { id: 4, title: '案件已超期', content: '执行阶段超期1天，请及时处理', caseName: '赵六合同纠纷案', level: 'critical', time: new Date(Date.now() - 1000 * 60 * 60 * 24), path: '/app/case-detail-new/4' },
    { id: 5, title: '财物标签缺失', content: '涉案财物标签缺失', caseName: '周七行政处罚案', level: 'major', time: new Date(Date.now() - 1000 * 60 * 60 * 48), path: '/app/case-detail-new/5' }
  ]
  
  // 监管人员只看监督类预警
  if (role === 'SUPERVISOR') {
    return allWarnings.filter(w => w.level === 'critical').map(w => ({
      ...w,
      title: '监督案件: ' + w.title,
      content: '需关注: ' + w.content
    }))
  }
  
  return allWarnings
})

// 最近操作 - 根据角色显示不同操作
const recentActivities = computed(() => {
  const role = getUserRole()
  
  const adminActivities = [
    { user: '系统', action: '生成了全院案件统计报告', target: '', type: 'report', time: new Date(Date.now() - 1000 * 60 * 5) },
    { user: '张管理员', action: '配置了业务规则', target: '起诉审查规则', type: 'edit', time: new Date(Date.now() - 1000 * 60 * 30) },
    { user: '系统', action: '审批了用户注册', target: '新用户申请', type: 'check', time: new Date(Date.now() - 1000 * 60 * 60) },
    { user: '李管理员', action: '更新了系统配置', target: '案件分类配置', type: 'edit', time: new Date(Date.now() - 1000 * 60 * 60 * 2) },
    { user: '系统', action: '生成了评查统计报告', target: '月度评查报告', type: 'report', time: new Date(Date.now() - 1000 * 60 * 60 * 24) }
  ]
  
  const managerActivities = [
    { user: '李检察官', action: '上传了文书', target: '起诉书.pdf', type: 'upload', time: new Date(Date.now() - 1000 * 60 * 5) },
    { user: '李检察官', action: '完成了案件质量评查', target: '王五诈骗案', type: 'check', time: new Date(Date.now() - 1000 * 60 * 30) },
    { user: '王检察官', action: '提交了财物处置申请', target: '涉案车辆处置', type: 'submit', time: new Date(Date.now() - 1000 * 60 * 60) },
    { user: '系统', action: '发送了风险预警', target: '张三盗窃案超期预警', type: 'warning', time: new Date(Date.now() - 1000 * 60 * 60 * 2) },
    { user: '赵检察官', action: '更新了案件状态', target: '陈八诈骗案', type: 'edit', time: new Date(Date.now() - 1000 * 60 * 60 * 24) }
  ]
  
  const handlerActivities = [
    { user: '李检察官', action: '上传了文书', target: '起诉书.pdf', type: 'upload', time: new Date(Date.now() - 1000 * 60 * 5) },
    { user: '李检察官', action: '完成了案件自查', target: '王五诈骗案', type: 'check', time: new Date(Date.now() - 1000 * 60 * 30) },
    { user: '李检察官', action: '更新了案件状态', target: '李四故意伤害案', type: 'edit', time: new Date(Date.now() - 1000 * 60 * 60) },
    { user: '李检察官', action: '提交了评查申请', target: '周七行政处罚案', type: 'submit', time: new Date(Date.now() - 1000 * 60 * 60 * 2) },
    { user: '李检察官', action: '创建了新案件', target: '张三盗窃案', type: 'create', time: new Date(Date.now() - 1000 * 60 * 60 * 24) }
  ]
  
  const supervisorActivities = [
    { user: '系统', action: '生成了监督数据', target: '本周监督报告', type: 'report', time: new Date(Date.now() - 1000 * 60 * 30) },
    { user: '系统', action: '更新了协同监督看板', target: '', type: 'edit', time: new Date(Date.now() - 1000 * 60 * 60) },
    { user: '系统', action: '推送了监督预警', target: '案件处理异常', type: 'warning', time: new Date(Date.now() - 1000 * 60 * 60 * 2) }
  ]
  
  const activityMap = {
    'ADMIN': adminActivities,
    'CASE_MANAGER': managerActivities,
    'DEPT_HEAD': managerActivities,
    'CASE_HANDLER': handlerActivities,
    'SUPERVISOR': supervisorActivities
  }
  
  return activityMap[role] || handlerActivities
})

// 轮播图数据
const carouselSlides = computed(() => {
  const role = getUserRole()
  return [
    {
      badge: '智慧法治 · 数字赋能',
      title: '案件全流程数字化管理',
      desc: '覆盖案件受理、审查、决定、执行全流程，实现案件智慧化管理',
      image: 'https://images.unsplash.com/photo-1589829545851-d10d557cf95f?w=1920&q=80',
      overlayGradient: 'linear-gradient(135deg, rgba(30, 64, 175, 0.85) 0%, rgba(102, 126, 234, 0.7) 100%)',
      stats: [
        { value: '2000+', label: '案件管理' },
        { value: '50+', label: '试点单位' },
        { value: '99.9%', label: '系统稳定' }
      ],
      action: 'case',
      actionText: '立即体验'
    },
    {
      badge: '智能分析 · 风险预警',
      title: '多维度风险监测预警',
      desc: '期限超期预警、程序异常监测、数据异常提醒，提前防范风险',
      image: 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=1920&q=80',
      overlayGradient: 'linear-gradient(135deg, rgba(220, 38, 38, 0.85) 0%, rgba(244, 63, 94, 0.7) 100%)',
      stats: [
        { value: '12+', label: '预警类型' },
        { value: '实时', label: '监控提醒' },
        { value: '智能', label: '风险分析' }
      ],
      action: 'warning',
      actionText: '查看预警'
    },
    {
      badge: 'AI赋能 · 智能辅助',
      title: '智能辅助办案系统',
      desc: '证据链分析、类案智能推送、法条推荐匹配、文书智能纠错',
      image: 'https://images.unsplash.com/photo-1485827404703-89b55fcc595e?w=1920&q=80',
      overlayGradient: 'linear-gradient(135deg, rgba(6, 182, 212, 0.85) 0%, rgba(34, 211, 238, 0.7) 100%)',
      stats: [
        { value: 'AI', label: '智能评查' },
        { value: '95%', label: '识别准确' },
        { value: '50%', label: '效率提升' }
      ],
      action: 'assessment',
      actionText: '了解更多'
    },
    {
      badge: '数据驾驶舱 · 可视化分析',
      title: '全方位数据态势掌控',
      desc: '可视化数据大屏，实时监控案件办理进度，为决策提供数据支撑',
      image: 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=1920&q=80',
      overlayGradient: 'linear-gradient(135deg, rgba(16, 185, 129, 0.85) 0%, rgba(52, 211, 153, 0.7) 100%)',
      stats: [
        { value: '多维', label: '数据统计' },
        { value: '实时', label: '态势监控' },
        { value: '智能', label: '趋势预测' }
      ],
      action: 'dashboard',
      actionText: '进入驾驶舱'
    }
  ]
})

const handleSlideAction = (action) => {
  const pathMap = {
    'case': '/app/case',
    'warning': '/app/warning',
    'assessment': '/app/assessment',
    'dashboard': '/app/dashboard/cockpit'
  }
  router.push(pathMap[action] || '/app/case')
}

// 获取欢迎语 - 根据角色定制
const getWelcomeMessage = () => {
  const role = getUserRole()
  const messages = {
    'ADMIN': [
      '系统管理，尽在掌控',
      '全局视图，一目了然',
      '运筹帷幄，决胜千里'
    ],
    'CASE_MANAGER': [
      '案件管理，一切尽在掌握',
      '全院案件，尽收眼底',
      '高效管理，从容应对'
    ],
    'DEPT_HEAD': [
      '部门管理，有条不紊',
      '案件审理，井然有序',
      '带好团队，管好案件'
    ],
    'CASE_HANDLER': [
      '今天又是元气满满的一天',
      '高效办案，从细节做起',
      '为法治建设贡献力量'
    ],
    'SUPERVISOR': [
      '监督视角，洞察全局',
      '协同监督，保驾护航',
      '监督有力，执法有据'
    ]
  }
  const roleMessages = messages[role] || messages['CASE_HANDLER']
  return roleMessages[new Date().getDay() % roleMessages.length]
}

// 日历相关
const weekdays = ['日', '一', '二', '三', '四', '五', '六']
const currentDate = ref(dayjs())
const selectedDate = ref(null)
const selectedDayEvents = ref([])

// 自定义提醒数据 (本地存储，降级方案)
const reminders = ref(JSON.parse(localStorage.getItem('calendarReminders') || '[]'))

// API加载状态
const loadingReminders = ref(false)

// 加载自定义提醒（从API）
const loadRemindersFromApi = async () => {
  const userId = userStore.userInfo?.userId || 1
  loadingReminders.value = true
  try {
    const startDate = currentDate.value.startOf('month').subtract(7, 'day').format('YYYY-MM-DD')
    const endDate = currentDate.value.endOf('month').add(7, 'day').format('YYYY-MM-DD')
    const res = await getCalendarEvents(userId, startDate, endDate)
    if (res?.reminders && res.reminders.length > 0) {
      reminders.value = res.reminders.map(r => ({
        id: r.id,
        date: r.eventDate,
        title: r.title,
        time: r.eventTime,
        reminderType: r.reminderType,
        description: r.description,
        caseId: r.caseId,
        caseName: r.caseName,
        reminderEnabled: r.reminderEnabled,
        reminderBefore: r.reminderBeforeMinutes,
        status: r.status
      }))
    }
  } catch (error) {
    console.warn('加载提醒失败，使用本地数据', error)
  } finally {
    loadingReminders.value = false
  }
}

// 保存提醒到API（并更新本地缓存）
const saveReminderToApi = async (reminder) => {
  const userId = userStore.userInfo?.userId || 1
  try {
    const apiData = {
      title: reminder.title,
      description: reminder.description,
      reminderType: reminder.reminderType,
      eventDate: reminder.date,
      eventTime: reminder.time,
      caseId: reminder.caseId,
      reminderEnabled: reminder.reminderEnabled,
      reminderBeforeMinutes: reminder.reminderBefore,
      userId: userId,
      userName: userStore.userInfo?.realName || userStore.userInfo?.username || '未知用户'
    }
    
    if (reminder.id && !reminder.id.toString().startsWith('temp')) {
      await apiUpdateReminder(reminder.id, apiData)
    } else {
      const res = await apiCreateReminder(apiData)
      if (res?.id) {
        reminder.id = res.id
      }
    }
    // 更新本地存储
    localStorage.setItem('calendarReminders', JSON.stringify(reminders.value))
    return true
  } catch (error) {
    console.warn('保存到API失败，仅保存到本地', error)
    // 即使API失败，也保存到本地
    localStorage.setItem('calendarReminders', JSON.stringify(reminders.value))
    return true
  }
}

// 删除提醒
const deleteReminderFromApi = async (reminder) => {
  if (reminder.id && !reminder.id.toString().startsWith('temp')) {
    try {
      await apiDeleteReminder(reminder.id)
    } catch (error) {
      console.warn('删除API提醒失败', error)
    }
  }
}

// 添加示例提醒数据（仅在本地无数据时）
if (reminders.value.length === 0) {
  reminders.value = [
    { id: 1, date: dayjs().add(1, 'day').format('YYYY-MM-DD'), title: '部门周会', time: '10:00', reminderType: 'meeting', description: '讨论本周案件进展', reminderEnabled: true, reminderBefore: 30 },
    { id: 2, date: dayjs().add(3, 'day').format('YYYY-MM-DD'), title: '客户电话会议', time: '14:00', reminderType: 'meeting_client', description: '与当事人沟通案件细节', reminderEnabled: true, reminderBefore: 15 },
    { id: 3, date: dayjs().add(7, 'day').format('YYYY-MM-DD'), title: '案件归档检查', time: '16:00', reminderType: 'case_follow', description: '检查张三案归档情况', reminderEnabled: true, reminderBefore: 60 }
  ]
  localStorage.setItem('calendarReminders', JSON.stringify(reminders.value))
}

// 案件期限数据（从API加载或使用模拟数据）
const caseDeadlines = ref([
  { id: 1, date: dayjs().add(2, 'day').format('YYYY-MM-DD'), title: '起诉书提交', description: '需提交张三盗窃案起诉书', caseId: 1, caseName: '张三盗窃案', daysLeft: 2, isOverdue: false },
  { id: 2, date: dayjs().add(5, 'day').format('YYYY-MM-DD'), title: '证据目录提交', description: '李四案证据材料整理提交', caseId: 2, caseName: '李四故意伤害案', daysLeft: 5, isOverdue: false },
  { id: 3, date: dayjs().add(10, 'day').format('YYYY-MM-DD'), title: '答辩状提交', description: '王五诈骗案答辩状', caseId: 3, caseName: '王五诈骗案', daysLeft: 10, isOverdue: false },
  { id: 4, date: dayjs().add(-1, 'day').format('YYYY-MM-DD'), title: '执行申请超期', description: '赵六合同纠纷案执行申请', caseId: 4, caseName: '赵六合同纠纷案', daysLeft: -1, isOverdue: true },
  { id: 5, date: dayjs().add(15, 'day').format('YYYY-MM-DD'), title: '文书审核', description: '周七行政处罚案文书审核', caseId: 5, caseName: '周七行政处罚案', daysLeft: 15, isOverdue: false }
])

const currentMonthStr = computed(() => currentDate.value.format('YYYY年MM月'))

const selectedDateStr = computed(() => {
  if (!selectedDate.value) return ''
  return dayjs(selectedDate.value).format('MM月DD日')
})

// 今日事件数量
const todayEventCount = computed(() => {
  const today = dayjs().format('YYYY-MM-DD')
  const todoCount = pendingTasks.value.filter(t => dayjs(t.deadline).format('YYYY-MM-DD') === today).length
  const reminderCount = reminders.value.filter(r => r.date === today).length
  const deadlineCount = caseDeadlines.value.filter(d => d.date === today).length
  return todoCount + reminderCount + deadlineCount
})

// 日历日期计算
const calendarDays = computed(() => {
  const days = []
  const startOfMonth = currentDate.value.startOf('month')
  const endOfMonth = currentDate.value.endOf('month')
  const startDay = startOfMonth.day()
  const daysInMonth = endOfMonth.date()
  const today = dayjs()
  const todayStr = today.format('YYYY-MM-DD')

  // 上个月的天数
  const prevMonth = startOfMonth.subtract(1, 'month')
  const prevMonthDays = prevMonth.daysInMonth()
  for (let i = startDay - 1; i >= 0; i--) {
    const date = prevMonthDays - i
    days.push({
      date,
      isCurrentMonth: false,
      isToday: false,
      isSelected: false,
      hasTodo: false,
      hasReminder: false,
      hasDeadline: false,
      dateStr: prevMonth.date(date).format('YYYY-MM-DD')
    })
  }

  // 当前月的天数
  for (let i = 1; i <= daysInMonth; i++) {
    const dateStr = currentDate.value.date(i).format('YYYY-MM-DD')
    const isToday = todayStr === dateStr
    const isSelected = selectedDate.value === dateStr
    const hasTodo = pendingTasks.value.some(t => dayjs(t.deadline).format('YYYY-MM-DD') === dateStr)
    const hasReminder = reminders.value.some(r => r.date === dateStr)
    const hasDeadline = caseDeadlines.value.some(d => d.date === dateStr)
    days.push({
      date: i,
      isCurrentMonth: true,
      isToday,
      isSelected,
      hasTodo,
      hasReminder,
      hasDeadline,
      dateStr
    })
  }

  // 下个月的天数
  const remainingDays = 42 - days.length
  for (let i = 1; i <= remainingDays; i++) {
    days.push({
      date: i,
      isCurrentMonth: false,
      isToday: false,
      isSelected: false,
      hasTodo: false,
      hasReminder: false,
      hasDeadline: false,
      dateStr: startOfMonth.add(daysInMonth, 'day').add(i, 'day').format('YYYY-MM-DD')
    })
  }

  return days
})

// 选中日期的事件
const selectedDayTodos = computed(() => {
  if (!selectedDate.value) return []
  return pendingTasks.value
    .filter(t => dayjs(t.deadline).format('YYYY-MM-DD') === selectedDate.value)
    .map(t => ({
      ...t,
      type: 'todo',
      taskType: t.type
    }))
})

const selectedDayReminders = computed(() => {
  if (!selectedDate.value) return []
  return reminders.value.filter(r => r.date === selectedDate.value)
})

const selectedDayDeadlines = computed(() => {
  if (!selectedDate.value) return []
  return caseDeadlines.value.filter(d => d.date === selectedDate.value)
})

// 日历操作
const selectDay = (day) => {
  if (!day.isCurrentMonth) return
  selectedDate.value = day.dateStr
}

const prevMonth = () => {
  currentDate.value = currentDate.value.subtract(1, 'month')
  selectedDate.value = null
}

const nextMonth = () => {
  currentDate.value = currentDate.value.add(1, 'month')
  selectedDate.value = null
}

// 事件对话框
const eventDialogVisible = ref(false)
const editingEvent = ref(null)
const eventFormRef = ref(null)

const defaultEventForm = {
  reminderType: 'meeting',
  title: '',
  date: '',
  time: '',
  caseId: null,
  description: '',
  reminderEnabled: true,
  reminderBefore: 30,
  reminderAheadDays: 1
}

const eventForm = reactive({ ...defaultEventForm })

const eventFormRules = {
  reminderType: [{ required: true, message: '请选择日程类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入日程标题', trigger: 'blur' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

const openAddEventDialog = (date) => {
  editingEvent.value = null
  Object.assign(eventForm, defaultEventForm)
  if (date) {
    eventForm.date = typeof date === 'string' ? date : date.dateStr
  } else if (selectedDate.value) {
    eventForm.date = selectedDate.value
  } else {
    eventForm.date = dayjs().format('YYYY-MM-DD')
  }
  eventDialogVisible.value = true
}

const editReminder = (reminder) => {
  editingEvent.value = reminder
  Object.assign(eventForm, {
    reminderType: reminder.reminderType,
    title: reminder.title,
    date: reminder.date,
    time: reminder.time || '',
    caseId: reminder.caseId || null,
    description: reminder.description || '',
    reminderEnabled: reminder.reminderEnabled,
    reminderBefore: reminder.reminderBefore
  })
  eventDialogVisible.value = true
}

const saveEvent = async () => {
  const valid = await eventFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  if (editingEvent.value) {
    // 更新
    const index = reminders.value.findIndex(r => r.id === editingEvent.value.id)
    if (index !== -1) {
      const updatedReminder = {
        ...reminders.value[index],
        ...eventForm,
        id: editingEvent.value.id
      }
      reminders.value[index] = updatedReminder
      await saveReminderToApi(updatedReminder)
    }
    ElMessage.success('日程已更新')
  } else {
    // 新增
    const newId = Date.now()
    const newReminder = {
      ...eventForm,
      id: newId
    }
    reminders.value.push(newReminder)
    await saveReminderToApi(newReminder)
    ElMessage.success('日程已添加')
  }
  
  localStorage.setItem('calendarReminders', JSON.stringify(reminders.value))
  eventDialogVisible.value = false
}

const deleteReminder = async (reminder) => {
  try {
    await ElMessageBox.confirm('确定要删除这个日程吗？', '删除确认', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    // 先尝试从API删除
    await deleteReminderFromApi(reminder)
    reminders.value = reminders.value.filter(r => r.id !== reminder.id)
    localStorage.setItem('calendarReminders', JSON.stringify(reminders.value))
    ElMessage.success('日程已删除')
  } catch {
    // 取消删除
  }
}

const completeTodo = async (todo) => {
  try {
    await ElMessageBox.confirm('确定要标记这个任务为完成吗？', '确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    // 尝试调用API
    if (todo.id && !todo.id.toString().startsWith('temp')) {
      await apiCompleteTodo(todo.id)
    }
    pendingTasks.value = pendingTasks.value.filter(t => t.id !== todo.id)
    ElMessage.success('任务已完成')
  } catch {
    // 取消操作
  }
}

const getReminderTypeName = (type) => {
  const map = {
    'meeting': '工作会议',
    'document': '文书提交',
    'meeting_client': '客户沟通',
    'case_follow': '案件跟进',
    'other': '其他'
  }
  return map[type] || type
}

const getReminderTagType = (type) => {
  const map = {
    'meeting': 'primary',
    'document': 'success',
    'meeting_client': 'warning',
    'case_follow': 'info',
    'other': ''
  }
  return map[type] || ''
}

// 工具函数
const getCaseTypeName = (type) => {
  const map = { criminal: '刑事', civil: '民事', administrative: '行政' }
  return map[type] || type
}

const getStageName = (stage) => {
  const map = { filing: '立案', trial: '审理', adjudication: '裁判', execution: '执行' }
  return map[stage] || stage
}

const getProgressColor = (progress) => {
  if (progress >= 100) return '#67c23a'
  if (progress >= 60) return '#409eff'
  if (progress >= 30) return '#e6a23c'
  return '#f56c6c'
}

const getTaskTypeTag = (type) => {
  const map = { document: 'primary', evidence: 'warning', quality: 'success', update: 'info', report: 'info' }
  return map[type] || 'info'
}

const formatTime = (time) => {
  return dayjs(time).fromNow()
}

const getActivityIcon = (type) => {
  const icons = { upload: Upload, check: Check, edit: Edit, submit: Promotion, create: Plus }
  return icons[type] || Clock
}

const getActivityColor = (type) => {
  const colors = { upload: '#409eff', check: '#67c23a', edit: '#e6a23c', submit: '#8e44ad', create: '#f56c6c' }
  return colors[type] || '#909399'
}

// 事件处理
const quickCreate = () => {
  ElMessage.info('新建案件功能开发中')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const handleQuickEntry = (entry) => {
  router.push(entry.path)
}

const goTo = (path) => {
  router.push(path)
}

const goToCaseDetail = (caseItem) => {
  router.push(`/app/case-detail-new/${caseItem.id}`)
}

const handleTaskComplete = (task) => {
  ElMessage.success('任务已完成')
  pendingTasks.value = pendingTasks.value.filter(t => t.id !== task.id)
}

const handleWarningClick = (warning) => {
  if (warning.path) {
    router.push(warning.path)
  }
}

const handleWarning = (warning) => {
  ElMessage.info('处理预警: ' + warning.title)
}

onMounted(() => {
  // 初始化数据
  // 尝试从API加载提醒数据
  loadRemindersFromApi()
})

// 监听月份变化，重新加载数据
watch(() => currentDate.value.format('YYYY-MM'), () => {
  loadRemindersFromApi()
})
</script>

<style scoped>
.dashboard-page {
  padding: 20px;
  background: #f0f2f5;
  min-height: 100%;
}

/* 轮播图区域 */
.carousel-section {
  margin-bottom: 24px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.15);
}

.carousel-section :deep(.el-carousel__item) {
  border-radius: 16px;
}

.carousel-slide {
  height: 280px;
  position: relative;
  overflow: hidden;
  border-radius: 16px;
}

.slide-bg {
  position: absolute;
  inset: 0;
  z-index: 1;
}

.slide-bg img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.slide-overlay {
  position: absolute;
  inset: 0;
}

.slide-content {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 40px 48px;
}

.slide-text {
  flex: 1;
  color: #fff;
}

.slide-badge {
  display: inline-block;
  padding: 6px 16px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50px;
  font-size: 14px;
  margin-bottom: 16px;
  backdrop-filter: blur(10px);
}

.slide-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 12px 0;
  line-height: 1.3;
}

.slide-desc {
  font-size: 16px;
  opacity: 0.9;
  margin: 0 0 24px 0;
  line-height: 1.6;
}

.slide-actions .el-button {
  padding: 12px 28px;
  font-size: 15px;
}

.slide-actions :deep(.el-button--primary) {
  background: #fff;
  border-color: #fff;
  color: #333;
}

.slide-actions :deep(.el-button--primary:hover) {
  background: rgba(255, 255, 255, 0.9);
  border-color: rgba(255, 255, 255, 0.9);
  color: #333;
}

.slide-stats {
  display: flex;
  gap: 32px;
  background: rgba(255, 255, 255, 0.15);
  padding: 20px 28px;
  border-radius: 16px;
  backdrop-filter: blur(10px);
}

.slide-stat-item {
  text-align: center;
  color: #fff;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 4px;
}

.slide-decoration {
  position: absolute;
  inset: 0;
  z-index: 1;
  pointer-events: none;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -50px;
  animation: float 6s ease-in-out infinite;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -80px;
  left: 10%;
  animation: float 8s ease-in-out infinite reverse;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 20%;
  left: 30%;
  animation: float 5s ease-in-out infinite 1s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) scale(1);
    opacity: 0.5;
  }
  50% {
    transform: translateY(-20px) scale(1.05);
    opacity: 0.8;
  }
}

/* 轮播图指示器样式 */
.carousel-section :deep(.el-carousel__indicators) {
  bottom: 20px;
}

.carousel-section :deep(.el-carousel__indicator) {
  padding: 8px 4px;
}

.carousel-section :deep(.el-carousel__indicator .el-carousel__button) {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
}

.carousel-section :deep(.el-carousel__indicator.is-active .el-carousel__button) {
  background: #fff;
  width: 24px;
  border-radius: 4px;
}

/* 快捷入口 */
.quick-entry-section {
  margin-bottom: 24px;
}

.section-header {
  margin-bottom: 16px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.quick-entry-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 16px;
}

.quick-entry-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  border: 2px solid transparent;
}

.quick-entry-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border-color: var(--entry-color);
}

.entry-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--entry-color), color-mix(in srgb, var(--entry-color) 70%, white));
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
}

.entry-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.entry-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.entry-desc {
  font-size: 12px;
  color: #909399;
}

.entry-badge {
  position: absolute;
  top: 8px;
  right: 8px;
}

/* 主内容网格 */
.main-dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.dashboard-card {
  border-radius: 12px;
  overflow: hidden;
}

.dashboard-card :deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-loading,
.card-empty {
  padding: 40px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #909399;
}

.card-empty.success {
  color: #67c23a;
}

/* 案件列表 */
.case-list {
  max-height: 320px;
  overflow-y: auto;
}

.case-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  transition: background 0.2s;
}

.case-item:last-child {
  border-bottom: none;
}

.case-item:hover {
  background: #f8f9fa;
}

.case-main {
  display: flex;
  align-items: center;
  gap: 12px;
}

.case-type-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: #fff;
}

.case-type-badge.criminal { background: #f56c6c; }
.case-type-badge.civil { background: #409eff; }
.case-type-badge.administrative { background: #e6a23c; }

.case-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.case-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.case-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #909399;
}

.case-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.case-days {
  font-size: 12px;
  color: #909399;
}

.case-days.warning {
  color: #e6a23c;
}

.case-days.danger {
  color: #f56c6c;
}

/* 待办任务 */
.todo-list {
  max-height: 280px;
  overflow-y: auto;
}

.todo-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}

.todo-item:last-child {
  border-bottom: none;
}

.todo-item.urgent {
  background: #fff9f0;
  margin: 0 -20px;
  padding: 12px 20px;
}

.todo-checkbox {
  margin-top: 2px;
}

.todo-content {
  flex: 1;
}

.todo-title {
  font-size: 14px;
  color: #303133;
  margin-bottom: 6px;
}

.todo-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.todo-time {
  font-size: 12px;
  color: #909399;
}

/* 预警列表 */
.warning-list {
  max-height: 280px;
  overflow-y: auto;
}

.warning-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  margin-bottom: 8px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.warning-item:hover {
  background: #f0f2f5;
}

.warning-indicator {
  width: 4px;
  height: 48px;
  border-radius: 2px;
}

.warning-item.level-critical .warning-indicator { background: #f56c6c; }
.warning-item.level-major .warning-indicator { background: #e6a23c; }
.warning-item.level-warning .warning-indicator { background: #909399; }

.warning-content {
  flex: 1;
}

.warning-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.warning-desc {
  font-size: 12px;
  color: #606266;
  margin-bottom: 4px;
}

.warning-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}

/* 最近操作 */
.activity-item {
  font-size: 14px;
  color: #606266;
}

.activity-user {
  color: #303133;
  font-weight: 500;
}

.activity-action {
  margin: 0 4px;
}

.activity-target {
  color: #409eff;
}

/* 日历卡片 */
.calendar-card {
  margin-bottom: 20px;
}

.calendar-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.calendar-nav {
  display: flex;
  align-items: center;
  gap: 12px;
}

.current-month {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  min-width: 100px;
  text-align: center;
}

.calendar-legend {
  display: flex;
  gap: 20px;
  padding: 8px 0;
  margin-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #606266;
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.legend-dot.todo {
  background: #409eff;
}

.legend-dot.reminder {
  background: #67c23a;
}

.legend-dot.deadline {
  background: #f56c6c;
}

.calendar-content {
  margin-bottom: 20px;
}

.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  padding: 8px 0;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 8px;
}

.calendar-weekdays span {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.calendar-days {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}

.calendar-day {
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  min-height: 50px;
}

.calendar-day:hover {
  background: #f0f2f5;
}

.calendar-day.other-month {
  color: #c0c4cc;
  cursor: default;
}

.calendar-day.today {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}

.calendar-day.selected {
  background: #ecf5ff;
  border: 2px solid #409eff;
}

.calendar-day.today.selected {
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: 2px solid #fff;
}

.day-indicators {
  display: flex;
  gap: 3px;
  margin-top: 2px;
}

.indicator-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.indicator-dot.todo {
  background: #409eff;
}

.indicator-dot.reminder {
  background: #67c23a;
}

.indicator-dot.deadline {
  background: #f56c6c;
}

.calendar-day.today .indicator-dot {
  background: rgba(255, 255, 255, 0.8);
}

.day-number {
  font-size: 14px;
}

.calendar-events {
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
}

.events-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.events-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.events-empty {
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #909399;
}

.events-list {
  max-height: 300px;
  overflow-y: auto;
}

.event-section {
  margin-bottom: 16px;
}

.event-section:last-child {
  margin-bottom: 0;
}

.event-section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
  padding-bottom: 6px;
  border-bottom: 1px dashed #e4e7ed;
}

.event-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 8px;
  transition: all 0.2s;
}

.event-item:last-child {
  margin-bottom: 0;
}

.event-item:hover {
  background: #f0f2f5;
}

.event-item.todo {
  border-left: 3px solid #409eff;
}

.event-item.reminder {
  border-left: 3px solid #67c23a;
}

.event-item.deadline {
  border-left: 3px solid #f56c6c;
  cursor: pointer;
}

.event-type-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.event-item.todo .event-type-icon {
  background: #e6f0ff;
  color: #409eff;
}

.event-item.reminder .event-type-icon {
  background: #e6f7ed;
  color: #67c23a;
}

.event-item.deadline .event-type-icon {
  background: #fef0f0;
  color: #f56c6c;
}

.event-main {
  flex: 1;
  min-width: 0;
}

.event-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.event-desc {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.event-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.event-time {
  font-size: 12px;
  color: #909399;
}

.event-case {
  font-size: 12px;
  color: #606266;
}

.custom-reminder-days {
  display: flex;
  align-items: center;
  gap: 8px;
}

.reminder-unit {
  font-size: 13px;
  color: #606266;
}

.reminder-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  padding: 8px 12px;
  background: #f0f9ff;
  border-radius: 6px;
  font-size: 12px;
  color: #409eff;
}

.reminder-hint .el-icon {
  flex-shrink: 0;
}

.event-actions {
  display: flex;
  gap: 4px;
}

/* 响应式 */
@media (max-width: 1200px) {
  .quick-entry-grid {
    grid-template-columns: repeat(4, 1fr);
  }

  .carousel-section {
    margin-bottom: 20px;
  }

  .slide-content {
    padding: 32px 36px;
    flex-direction: column;
    text-align: center;
  }

  .slide-stats {
    margin-top: 20px;
  }
}

@media (max-width: 768px) {
  .quick-entry-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .main-dashboard-grid {
    grid-template-columns: 1fr;
  }

  .carousel-section {
    border-radius: 12px;
  }

  .carousel-slide {
    height: auto;
    min-height: 240px;
  }

  .slide-content {
    padding: 24px 20px;
  }

  .slide-title {
    font-size: 22px;
  }

  .slide-desc {
    font-size: 14px;
  }

  .slide-stats {
    flex-wrap: wrap;
    gap: 16px;
    padding: 16px 20px;
  }

  .slide-stat-item {
    min-width: 70px;
  }

  .slide-actions :deep(.el-button) {
    padding: 10px 20px;
    font-size: 14px;
  }

  .calendar-legend {
    flex-wrap: wrap;
    gap: 12px;
  }

  .calendar-day {
    min-height: 40px;
  }

  .day-number {
    font-size: 12px;
  }

  .indicator-dot {
    width: 4px;
    height: 4px;
  }

  .calendar-actions {
    flex-direction: column;
    gap: 8px;
  }
}

@media (max-width: 768px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}
</style>
