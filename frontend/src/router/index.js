import { createRouter, createWebHistory } from 'vue-router'

/**
 * 路由表。买家模块 6 个页面：
 * 首页 / 分类浏览 / 搜索筛选 / 图书详情 / 购物车 / 结算
 */
const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('../views/Home_张慧文.vue'),
    meta: { title: '首页', tabbar: true }
  },
  {
    path: '/category',
    name: 'category',
    component: () => import('../views/Category_张慧文.vue'),
    meta: { title: '分类', tabbar: true }
  },
  {
    path: '/search',
    name: 'search',
    component: () => import('../views/Search_张慧文.vue'),
    meta: { title: '搜索' }
  },
  {
    path: '/book/:id',
    name: 'bookDetail',
    component: () => import('../views/BookDetail_张慧文.vue'),
    meta: { title: '图书详情' }
  },
  {
    path: '/cart',
    name: 'cart',
    component: () => import('../views/Cart_张慧文.vue'),
    meta: { title: '购物车', tabbar: true }
  },
  {
    path: '/checkout',
    name: 'checkout',
    component: () => import('../views/Checkout_张慧文.vue'),
    meta: { title: '确认订单' }
  },

  // ================= 订单与售后模块（负责人：徐诗灏）=================
  {
    path: '/orders',
    name: 'orders',
    component: () => import('../views/OrderList_徐诗灏.vue'),
    meta: { title: '我的订单', tabbar: true }
  },
  {
    path: '/order/:id',
    name: 'orderDetail',
    component: () => import('../views/OrderDetail_徐诗灏.vue'),
    meta: { title: '订单详情' }
  },
  {
    path: '/order/:id/logistics',
    name: 'logistics',
    component: () => import('../views/Logistics_徐诗灏.vue'),
    meta: { title: '物流轨迹' }
  },
  {
    path: '/order/:id/review',
    name: 'review',
    component: () => import('../views/Review_徐诗灏.vue'),
    meta: { title: '评价订单' }
  },
  {
    path: '/order/:id/refund',
    name: 'refundApply',
    component: () => import('../views/Refund_徐诗灏.vue'),
    meta: { title: '申请退款' }
  },
  {
    path: '/refunds',
    name: 'refunds',
    component: () => import('../views/Refund_徐诗灏.vue'),
    meta: { title: '退款/售后' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 二手书寄售平台` : '二手书寄售平台'
})

export default router
