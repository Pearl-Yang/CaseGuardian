import request from '@/utils/request'

/**
 * 用户管理相关API
 */
export const userManagementApi = {
  // 获取用户列表
  getList(params) {
    return request.get('/user/list', { params })
  },

  // 获取用户详情
  getDetail(id) {
    return request.get(`/user/${id}`)
  },

  // 创建用户
  create(data) {
    return request.post('/user', data)
  },

  // 更新用户
  update(id, data) {
    return request.put(`/user/${id}`, data)
  },

  // 删除用户
  delete(id) {
    return request.delete(`/user/${id}`)
  },

  // 重置密码
  resetPassword(id) {
    return request.post(`/user/${id}/reset-password`)
  },

  // 分配角色
  assignRole(id, roleId) {
    return request.post(`/user/${id}/roles`, { roleId })
  },

  // 获取角色列表
  getRoles() {
    return request.get('/roles')
  },

  // 创建角色
  createRole(data) {
    return request.post('/roles', data)
  },

  // 更新角色
  updateRole(id, data) {
    return request.put(`/roles/${id}`, data)
  },

  // 删除角色
  deleteRole(id) {
    return request.delete(`/roles/${id}`)
  },

  // 分配权限
  assignPermission(roleId, permissions) {
    return request.post(`/roles/${roleId}/permissions`, { permissions })
  },

  // 获取部门列表
  getDepartments() {
    return request.get('/departments')
  },

  // 创建部门
  createDepartment(data) {
    return request.post('/departments', data)
  },

  // 更新部门
  updateDepartment(id, data) {
    return request.put(`/departments/${id}`, data)
  },

  // 删除部门
  deleteDepartment(id) {
    return request.delete(`/departments/${id}`)
  }
}

// 兼容旧代码的命名导出
export const getUserList = userManagementApi.getList
export const createUser = userManagementApi.create
export const updateUser = userManagementApi.update
export const deleteUser = userManagementApi.delete
export const getUserDetail = userManagementApi.getDetail
export const getUserById = userManagementApi.getDetail
export const toggleUserStatus = (id, status) => userManagementApi.update(id, { status })
export const resetUserPassword = userManagementApi.resetPassword
export const assignUserRole = userManagementApi.assignRole
export const getRoleList = userManagementApi.getRoles
export const createRole = userManagementApi.createRole
export const updateRole = userManagementApi.updateRole
export const deleteRole = userManagementApi.deleteRole
export const assignPermission = userManagementApi.assignPermission
export const getDepartmentList = userManagementApi.getDepartments
export const createDepartment = userManagementApi.createDepartment
export const updateDepartment = userManagementApi.updateDepartment
export const deleteDepartment = userManagementApi.deleteDepartment

export default userManagementApi
