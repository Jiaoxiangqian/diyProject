import request from '@/api/request'

/**
 * 获取所有珠子数据（按分类分组）
 */
export const getBeads = () => {
  return request({
    url: '/api/diy/beads',
    method: 'GET',
  })
}

/**
 * 保存设计
 */
export const saveDiy = (data) => {
  return request({
    url: '/api/diy/save',
    method: 'POST',
    data,
  })
}

/**
 * 获取我的设计列表
 */
export const getMyDiyList = (params) => {
  return request({
    url: '/api/diy/my-list',
    method: 'GET',
    params,
  })
}

/**
 * 获取设计广场列表
 */
export const getDiySquare = (params) => {
  return request({
    url: '/api/diy/square',
    method: 'GET',
    params,
  })
}

/**
 * 获取设计详情
 */
export const getDiyDetail = (id) => {
  return request({
    url: `/api/diy/detail/${id}`,
    method: 'GET',
  })
}

/**
 * 删除设计
 */
export const deleteDiy = (id) => {
  return request({
    url: `/api/diy/delete/${id}`,
    method: 'DELETE',
  })
}

/**
 * 切换公开状态
 */
export const togglePublic = (id) => {
  return request({
    url: `/api/diy/toggle-public/${id}`,
    method: 'PUT',
  })
}