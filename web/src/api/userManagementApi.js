import request from '../utils/request'

// 分页查询用户列表
export const getUserList = (params) => {
  return request.get('/admin/users/list', params)
}

// 查询用户详情
export const getUserDetail = (userId) => {
  return request.get(`/admin/users/${userId}`)
}

// 更新用户信息
export const updateUser = (data) => {
  return request.put('/admin/users/update', data)
}

// 删除用户
export const deleteUser = (userId) => {
  return request.delete(`/admin/users/${userId}`)
}

// 批量删除用户
export const batchDeleteUsers = (userIds) => {
  return request.delete('/admin/users/batch', userIds)
}

// 启用/禁用用户
export const updateUserStatus = (userId, status) => {
  return request.put(`/admin/users/${userId}/status?status=${status}`)
}

// 重置用户密码
export const resetUserPassword = (data) => {
  return request.put('/admin/users/reset-password', data)
}