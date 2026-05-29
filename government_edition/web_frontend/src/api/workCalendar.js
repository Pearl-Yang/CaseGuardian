import request from '@/utils/request'

/**
 * 工作日历 API
 * 支持承办人自主设定在截止日期前若干自然日触发提醒
 * 满足个性化需求，提升案件办理规范化水平
 */

/**
 * 获取日历事件（包含所有类型：待办任务、案件期限、自定义提醒）
 */
export function getCalendarEvents(userId, startDate, endDate) {
  return request({
    url: '/work-calendar/events',
    method: 'get',
    params: { userId, startDate, endDate }
  })
}

/**
 * 获取指定日期的日历事件
 */
export function getEventsByDate(userId, eventDate) {
  return request({
    url: '/work-calendar/events/date',
    method: 'get',
    params: { userId, eventDate }
  })
}

/**
 * 获取即将到期的提醒（未来7天）
 */
export function getUpcomingReminders(userId) {
  return request({
    url: '/work-calendar/upcoming',
    method: 'get',
    params: { userId }
  })
}

/**
 * 获取日历统计数据
 */
export function getCalendarStats(userId) {
  return request({
    url: '/work-calendar/stats',
    method: 'get',
    params: { userId }
  })
}

/**
 * 创建自定义提醒
 */
export function createReminder(data) {
  return request({
    url: '/work-calendar/reminder',
    method: 'post',
    data
  })
}

/**
 * 更新自定义提醒
 */
export function updateReminder(id, data) {
  return request({
    url: `/work-calendar/reminder/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除自定义提醒
 */
export function deleteReminder(id) {
  return request({
    url: `/work-calendar/reminder/${id}`,
    method: 'delete'
  })
}

/**
 * 完成提醒
 */
export function completeReminder(id) {
  return request({
    url: `/work-calendar/reminder/${id}/complete`,
    method: 'post'
  })
}

/**
 * 取消提醒
 */
export function cancelReminder(id) {
  return request({
    url: `/work-calendar/reminder/${id}/cancel`,
    method: 'post'
  })
}

/**
 * 获取案件关联的所有提醒
 */
export function getCaseReminders(caseId) {
  return request({
    url: `/work-calendar/reminder/case/${caseId}`,
    method: 'get'
  })
}

/**
 * 批量创建提醒
 */
export function batchCreateReminders(data) {
  return request({
    url: '/work-calendar/reminder/batch',
    method: 'post',
    data
  })
}

/**
 * 获取案件期限列表（用于日历显示）
 */
export function getCaseDeadlines(userId, startDate, endDate) {
  return request({
    url: '/work-calendar/events',
    method: 'get',
    params: { userId, startDate, endDate }
  })
}

/**
 * 获取即将到期的文书期限
 */
export function getUpcomingDeadlines(userId, days = 7) {
  return request({
    url: '/work-calendar/deadlines/upcoming',
    method: 'get',
    params: { userId, days }
  })
}

/**
 * 获取超期的文书期限
 */
export function getOverdueDeadlines(userId) {
  return request({
    url: '/work-calendar/deadlines/overdue',
    method: 'get',
    params: { userId }
  })
}

/**
 * 获取待办任务列表
 */
export function getTodoList(params) {
  return request({
    url: '/todo/list',
    method: 'get',
    params
  })
}

/**
 * 获取今日待办
 */
export function getTodayTodos(userId) {
  return request({
    url: '/todo/today',
    method: 'get',
    params: { userId }
  })
}

/**
 * 完成任务
 */
export function completeTodo(id, completionNote) {
  return request({
    url: `/todo/${id}/complete`,
    method: 'post',
    params: { completionNote }
  })
}
