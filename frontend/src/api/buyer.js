import http from './http'

/**
 * 买家模块接口封装，与后端 BuyerController_张慧文 / CartController_张慧文 一一对应。
 *
 * @author 张慧文（买家模块）
 */

/** 分页搜索图书 */
export function fetchBooks(params) {
  return http.get('/books', { params })
}

/** 热门图书榜（后端 Redis 缓存 30 分钟） */
export function fetchHotBooks(limit = 10) {
  return http.get('/books/hot', { params: { limit } })
}

/** 图书详情 */
export function fetchBookDetail(id) {
  return http.get(`/books/${id}`)
}

/** 分类树 */
export function fetchCategories() {
  return http.get('/categories')
}

/** 购物车 */
export function fetchCart() {
  return http.get('/cart')
}

/** 加入购物车 */
export function addToCart(bookId, quantity = 1) {
  return http.post('/cart', { bookId, quantity })
}

/** 修改购物车行（数量 / 勾选） */
export function updateCartItem(id, payload) {
  return http.put(`/cart/${id}`, payload)
}

/** 删除购物车行 */
export function removeCartItem(id) {
  return http.delete(`/cart/${id}`)
}

/** 结算试算 */
export function checkout() {
  return http.post('/cart/checkout')
}
