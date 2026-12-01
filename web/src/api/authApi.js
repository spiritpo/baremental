import request from '../utils/request'

// 用户登录
export const login = (data) => {
  return request.post('/auth/login', {
    username: data.username,
    password: data.password
  })
}

// 用户注册
export const register = (data) => {
  return request.post('/auth/register', {
    username: data.username,
    password: data.password,
    email: data.email,
    phone: data.phone
  })
}

// 用户登出
export const logout = () => {
  return request.post('/auth/logout')
}

// 获取当前用户信息
export const getCurrentUser = () => {
  return request.get('/auth/current')
}

// 刷新token
export const refreshToken = () => {
  return request.post('/auth/refresh')
}