import request from '@/api/request'

/**
 * 获取购物车列表
 */
export const getCartList = () => {
  return request({
    url: '/api/cart/list',
    method: 'GET',
  })
}

/**
 * 添加商品到购物车
 * @param {Object} data { goodsId, quantity }
 */
export const addToCart = (data) => {
  return request({
    url: '/api/cart/add',
    method: 'POST',
    data,
  })
}

/**
 * 更新购物车数量
 * @param {Object} data { cartId, quantity }
 */
export const updateCart = (data) => {
  return request({
    url: '/api/cart/update',
    method: 'PUT',
    data,
  })
}

/**
 * 删除购物车项
 * @param {number} cartId 购物车项ID
 */
export const removeCartItem = (cartId) => {
  return request({
    url: `/api/cart/remove/${cartId}`,
    method: 'DELETE',
  })
}

/**
 * 勾选/取消勾选
 * @param {Object} data { cartId, selected }
 */
export const selectCartItem = (data) => {
  return request({
    url: '/api/cart/select',
    method: 'PUT',
    params: data,
  })
}

/**
 * 清空购物车
 */
export const clearCart = () => {
  return request({
    url: '/api/cart/clear',
    method: 'DELETE',
  })
}
/**
 * 获取购物车商品总数量
 */
export const getCartCount = () => {
  return request({
    url: '/api/cart/count',
    method: 'GET',
  })
}