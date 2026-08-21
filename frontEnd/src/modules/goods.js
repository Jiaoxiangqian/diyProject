import request from '@/api/request'

/**
 * 搜索商品
 * @param {string} keyword 搜索关键词
 */
export const searchGoods = (keyword) => {
  return request({
    url: '/api/goods/search',
    method: 'GET',
    params: { keyword },
  })
}