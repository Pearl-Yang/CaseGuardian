import request from '@/utils/request'

/**
 * 用户相关API
 */
export const userApi = {
  // 用户登录
  login(data) {
    return request.post('/v1/auth/login', data)
  },

  // 用户注册
  register(data) {
    return request.post('/v1/auth/register', data)
  },

  // 获取用户信息
  getInfo() {
    return request.get('/v1/auth/profile')
  },

  // 更新用户信息
  update(data) {
    return request.put('/v1/user/profile', data)
  },

  // 获取用户列表
  getList(params) {
    return request.get('/v1/user/list', { params })
  },

  // 创建用户
  create(data) {
    return request.post('/v1/user', data)
  },

  // 更新用户
  updateUser(id, data) {
    return request.put(`/v1/user/${id}`, data)
  },

  // 删除用户
  delete(id) {
    return request.delete(`/v1/user/${id}`)
  }
}

export default userApi
