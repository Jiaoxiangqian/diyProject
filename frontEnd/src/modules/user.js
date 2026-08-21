import request from '@/api/request'

// 注册
export const register = (data) => {
  return request({
    url: '/api/user/register',
    method: 'POST',
    data,
  })
}

// 登录
export const login = (data) => {
  return request({
    url: '/api/user/login',
    method: 'POST',
    data,
  })
}

// 获取用户信息
export const getUserInfo = () => {
  return request({
    url: '/api/user/info',
    method: 'GET',
  })
}

// 退出登录
export const logout = () => {
  localStorage.removeItem('token')
  // 可以清空其他用户相关数据
}

// 获取积分明细
export const getPointsLogs = () => {
  return request({
    url: '/api/points/logs',
    method: 'GET',
  })
}