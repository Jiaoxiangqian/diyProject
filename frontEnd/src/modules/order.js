import request from '@/api/request'

/**
 * 获取预下单信息（购物车选中商品的预览）
 */
export const getOrderPreview = () => {
  return request({
    url: '/api/order/preview',
    method: 'GET',
  })
}

/**
 * 创建订单
 * @param {Object} data { receiverName, receiverPhone, receiverAddress, usePoints }
 */
export const createOrder = (data) => {
  return request({
    url: '/api/order/create',
    method: 'POST',
    data,
  })
}
/**
 * 获取订单列表
 * @param {Object} params { status, page, size }
 */
export const getOrderList = (params) => {
  return request({
    url: '/api/order/list',
    method: 'GET',
    params,
  })
}
/**
 * 获取订单详情
 * @param {number} orderId 订单ID
 */
export const getOrderDetail = (orderId) => {
  return request({
    url: `/api/order/detail/${orderId}`,
    method: 'GET',
  })
}