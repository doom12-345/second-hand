#!/usr/bin/env node
/**
 * 订单与售后模块 接口冒烟测试（徐诗灏）
 *
 * 用法：先启动后端（8080）和 MySQL，然后在本文件所在目录执行
 *   node OrderSmokeTest_徐诗灏.mjs
 *
 * 说明：
 *  - 登录模块已合并：脚本先用演示账号换 token，再带 Authorization: Bearer 调业务接口；
 *  - 使用演示账号 buyer01(id=2) 下单、admin(id=1) 做管理员操作；
 *  - 会真实写入数据（订单、支付流水、评价、结算单），执行后可重新导入 03-数据库/init_胡欣怡.sql 恢复演示数据；
 *  - 需要 Node.js 18 以上（用到内置 fetch）。
 */

const BASE = process.env.API_BASE || 'http://localhost:8080'

// 演示账号：初始化脚本里所有账号密码都是 123456
const ACCOUNTS = { 1: 'admin', 2: 'buyer01', 3: 'buyer02' }
const PASSWORD = '123456'
const tokens = {}

let passed = 0
let failed = 0

function assert(condition, name, detail) {
  if (condition) {
    passed++
    console.log(`  ✔ ${name}`)
  } else {
    failed++
    console.log(`  ✘ ${name}  ->  ${JSON.stringify(detail)}`)
  }
}

/** 取某个演示账号的 token，同一个账号只登录一次 */
async function tokenOf(user) {
  const name = ACCOUNTS[user] || 'buyer01'
  if (tokens[name]) return tokens[name]
  const res = await fetch(BASE + '/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: name, password: PASSWORD })
  })
  const body = await res.json()
  if (body.code !== 200 || !body.data) {
    throw new Error('演示账号登录失败：' + JSON.stringify(body))
  }
  tokens[name] = body.data.token
  return tokens[name]
}

async function call(method, path, { user, body, query, noAuth } = {}) {
  const url = BASE + path + (query ? '?' + new URLSearchParams(query) : '')
  const headers = { 'Content-Type': 'application/json' }
  // noAuth 用来测"未登录"分支：故意不带 token
  if (!noAuth) headers.Authorization = `Bearer ${await tokenOf(user || 2)}`
  const res = await fetch(url, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) })
  return res.json()
}

async function main() {
  console.log('== 1. 下单（从购物车勾选项生成） ==')
  const created = await call('POST', '/api/orders', { user: 2, body: { addressId: 1, remark: '冒烟测试订单' } })
  // 下单会清空已勾选的购物车项，所以这个脚本要用干净的演示数据跑
  if (created.code !== 200) {
    console.error('下单失败：' + JSON.stringify(created))
    console.error('本脚本要求演示数据未被消费过（购物车里有勾选的书）。')
    console.error('请先执行：mysql -uroot -p < 03-数据库/init_胡欣怡.sql，然后再跑一次。')
    process.exit(1)
  }
  assert(true, '下单成功', created)
  const orderId = created.data
  const detail = await call('GET', `/api/orders/${orderId}`, { user: 2 })
  assert(detail.data?.orderStatus === 0, '订单状态为 0 待付款', detail.data)
  assert(detail.data?.receiverName === '林小满', '收货人快照写入', detail.data)
  assert(detail.data?.items?.length === 2, '订单包含购物车勾选的 2 本书', detail.data?.items)
  assert(detail.data?.payAmount === detail.data?.totalAmount + detail.data?.freightAmount - detail.data?.discountAmount,
    '应付金额 = 商品金额 - 满减 + 运费', detail.data)

  console.log('== 2. 未登录 / 越权访问 ==')
  const anonymous = await call('GET', `/api/orders/${orderId}`, { noAuth: true })
  assert(anonymous.code === 401, '不带 token 返回 401', anonymous)
  const other = await call('GET', `/api/orders/${orderId}`, { user: 3 })
  assert(other.code === 403, '别的买家查看返回 403', other)
  const notAdmin = await call('POST', `/api/orders/${orderId}/ship`, { user: 2, body: { expressCompany: '顺丰', trackingNo: 'SF1' } })
  assert(notAdmin.code === 403, '非管理员发货返回 403', notAdmin)
  const wrongFlow = await call('POST', `/api/orders/${orderId}/confirm`, { user: 2 })
  assert(wrongFlow.code === 1004, '待付款订单不能确认收货（状态机拦截）', wrongFlow)

  console.log('== 3. 支付（模拟：发起 + 回调） ==')
  const pay = await call('POST', `/api/orders/${orderId}/pay`, { user: 2, query: { payType: 1 } })
  assert(pay.code === 200 && !!pay.data?.payNo, '发起支付并返回支付流水号', pay)
  const callback = await call('POST', '/api/payments/callback', { body: { payNo: pay.data.payNo, tradeNo: 'MOCK-TRADE-001', success: true } })
  assert(callback.code === 200, '支付成功回调', callback)
  const callbackAgain = await call('POST', '/api/payments/callback', { body: { payNo: pay.data.payNo, success: true } })
  assert(callbackAgain.code === 200 && /忽略/.test(callbackAgain.message), '重复回调被忽略（幂等）', callbackAgain)
  const afterPay = await call('GET', `/api/orders/${orderId}`, { user: 2 })
  assert(afterPay.data?.orderStatus === 1 && afterPay.data?.payStatus === 1, '订单变为 1 待发货、已支付', afterPay.data)

  console.log('== 4. 发货与物流轨迹 ==')
  const ship = await call('POST', `/api/orders/${orderId}/ship`, { user: 1, body: { expressCompany: '顺丰速运', trackingNo: 'SF' + Date.now() } })
  assert(ship.code === 200, '管理员发货', ship)
  const trace1 = await call('POST', `/api/orders/${orderId}/trace`, { user: 1, body: { logisticsStatus: 1, content: '快递已从南京转运中心发出' } })
  const trace2 = await call('POST', `/api/orders/${orderId}/trace`, { user: 1, body: { logisticsStatus: 3, content: '快件已签收' } })
  assert(trace1.code === 200 && trace2.code === 200, '新增两条物流轨迹', [trace1, trace2])
  const logistics = await call('GET', `/api/orders/${orderId}/logistics`, { user: 2 })
  assert(logistics.data?.trace?.length === 3 && logistics.data?.logisticsStatus === 3, '物流轨迹共 3 条，状态为已签收', logistics.data)

  console.log('== 5. 确认收货与结算 ==')
  const confirm = await call('POST', `/api/orders/${orderId}/confirm`, { user: 2 })
  assert(confirm.code === 200, '买家确认收货', confirm)
  const finished = await call('GET', `/api/orders/${orderId}`, { user: 2 })
  assert(finished.data?.orderStatus === 3 && !!finished.data?.finishTime, '订单变为 3 已完成', finished.data)
  assert(finished.data?.actions?.canReview === true, '完成后可评价', finished.data?.actions)

  console.log('== 6. 评价 ==')
  const items = finished.data.items
  const review = await call('POST', `/api/reviews/order/${orderId}`, {
    user: 2,
    body: { isAnonymous: true, reviews: items.map((i) => ({ orderItemId: i.id, rating: 5, content: '书很新，发货快' })) }
  })
  assert(review.code === 200, '匿名评价订单中的 2 本书', review)
  const reviewAgain = await call('POST', `/api/reviews/order/${orderId}`, {
    user: 2,
    body: { isAnonymous: false, reviews: [{ orderItemId: items[0].id, rating: 1, content: '' }] }
  })
  assert(reviewAgain.code === 1004, '同一本书不能评价两次', reviewAgain)
  const bookReviews = await call('GET', '/api/reviews', { query: { bookId: items[0].bookId } })
  assert(bookReviews.data?.[0]?.nickname === '匿名用户', '图书评价列表中匿名显示', bookReviews.data)

  console.log('== 7. 取消订单（待付款可取消，库存恢复） ==')
  const order2 = (await call('POST', '/api/orders', {
    user: 2,
    body: { receiverName: '徐诗灏', receiverPhone: '13800000000', receiverAddress: '江苏省南京市栖霞区文苑路 9 号', items: [{ bookId: 4, quantity: 1 }] }
  })).data
  const cancel = await call('POST', `/api/orders/${order2}/cancel`, { user: 2, body: { reason: '拍错了' } })
  assert(cancel.code === 200, '取消待付款订单', cancel)
  const cancelled = await call('GET', `/api/orders/${order2}`, { user: 2 })
  assert(cancelled.data?.orderStatus === 4 && cancelled.data?.cancelReason === '拍错了', '订单变为 4 已取消并记录原因', cancelled.data)
  const payCancelled = await call('POST', `/api/orders/${order2}/pay`, { user: 2 })
  assert(payCancelled.code === 1004, '已取消订单不能支付', payCancelled)

  console.log('== 8. 仅退款：申请 → 平台同意 → 退款完成 ==')
  const order3 = (await call('POST', '/api/orders', {
    user: 2,
    body: { addressId: 1, items: [{ bookId: 4, quantity: 1 }, { bookId: 5, quantity: 1 }] }
  })).data
  const pay3 = (await call('POST', `/api/orders/${order3}/pay`, { user: 2 })).data
  await call('POST', '/api/payments/callback', { body: { payNo: pay3.payNo, success: true } })
  const detail3 = (await call('GET', `/api/orders/${order3}`, { user: 2 })).data
  const refundDto = { orderItemId: detail3.items[0].id, reasonCode: 'DAMAGE', refundDesc: '封面有破损', imageUrls: '/img/a.jpg,/img/b.jpg' }
  const refund = await call('POST', '/api/refunds', { user: 2, body: refundDto })
  assert(refund.code === 200 && refund.data?.applyStatus === 0, '提交退款申请，状态 0 待审核', refund)
  assert((await call('GET', `/api/orders/${order3}`, { user: 2 })).data?.orderStatus === 5, '订单变为 5 退款中')
  const refundAgain = await call('POST', '/api/refunds', { user: 2, body: refundDto })
  assert(refundAgain.code === 1004, '同一商品不能重复申请', refundAgain)
  const refundId = refund.data.id
  const approve = await call('POST', `/api/refunds/${refundId}/audit`, { user: 1, body: { approve: true, remark: '已核实，同意退款' } })
  assert(approve.code === 200 && approve.data?.applyStatus === 5, '管理员同意 → 退款完成', approve)
  const afterRefund = (await call('GET', `/api/orders/${order3}`, { user: 2 })).data
  assert(afterRefund.orderStatus === 1, '只退了其中一本书，订单回到 1 待发货', afterRefund.orderStatus)
  assert(afterRefund.items[0].refundStatus === 5, '已退的那一行显示退款完成', afterRefund.items[0])
  const refundCompletedAgain = await call('POST', '/api/refunds', { user: 2, body: { ...refundDto, reasonCode: 'OTHER' } })
  assert(refundCompletedAgain.code === 1004, '已退款的商品不能再次申请', refundCompletedAgain)

  console.log('== 9. 驳回 → 申请仲裁 → 管理员终审 ==')
  const item2 = detail3.items[1].id
  const refund2 = (await call('POST', '/api/refunds', { user: 2, body: { orderItemId: item2, reasonCode: 'QUALITY' } })).data
  const reject = await call('POST', `/api/refunds/${refund2.id}/audit`, { user: 1, body: { approve: false, remark: '凭证不足' } })
  assert(reject.code === 200 && reject.data?.applyStatus === 2, '平台驳回，状态 2 已驳回', reject)
  assert((await call('GET', `/api/orders/${order3}`, { user: 2 })).data?.orderStatus === 1, '驳回后订单恢复为 1 待发货')
  const arbitration = await call('POST', `/api/refunds/${refund2.id}/arbitration`, { user: 2 })
  assert(arbitration.code === 200 && arbitration.data?.isArbitration === 1, '买家申请仲裁', arbitration)
  const arbitrate = await call('POST', `/api/refunds/${refund2.id}/arbitrate`, { user: 1, body: { approve: true, remark: '仲裁：同意退款' } })
  assert(arbitrate.code === 200 && arbitrate.data?.applyStatus === 5, '管理员仲裁同意 → 退款完成', arbitrate)
  const fullyRefunded = (await call('GET', `/api/orders/${order3}`, { user: 2 })).data
  assert(fullyRefunded.orderStatus === 6 && fullyRefunded.payStatus === 2, '整单都退了：订单变为 6 已退款、支付状态已退款', fullyRefunded)

  console.log('== 10. 退货退款：同意 → 退货中 → 填单号 → 平台收到 → 退款 ==')
  const order4 = (await call('POST', '/api/orders', { user: 2, body: { addressId: 1, items: [{ bookId: 7, quantity: 2 }] } })).data
  const pay4 = (await call('POST', `/api/orders/${order4}/pay`, { user: 2 })).data
  await call('POST', '/api/payments/callback', { body: { payNo: pay4.payNo, success: true } })
  await call('POST', `/api/orders/${order4}/ship`, { user: 1, body: { expressCompany: '中通快递', trackingNo: 'ZT' + Date.now() } })
  const item4 = (await call('GET', `/api/orders/${order4}`, { user: 2 })).data.items[0]
  const onlyRefund = await call('POST', '/api/refunds', { user: 2, body: { orderItemId: item4.id, refundType: 1, reasonCode: 'WRONG' } })
  assert(onlyRefund.code === 400, '已发货订单不能选"仅退款"', onlyRefund)
  const refund4 = (await call('POST', '/api/refunds', { user: 2, body: { orderItemId: item4.id, reasonCode: 'WRONG', refundDesc: '发错书了' } })).data
  const approve4 = await call('POST', `/api/refunds/${refund4.id}/audit`, { user: 1, body: { approve: true, remark: '同意退货' } })
  assert(approve4.data?.applyStatus === 3, '同意后进入 3 退货中', approve4.data)
  const tracking = await call('POST', `/api/refunds/${refund4.id}/return-tracking`, { user: 2, query: { trackingNo: 'YT20261208001' } })
  assert(tracking.code === 200, '买家填写退货单号', tracking)
  const received = await call('POST', `/api/refunds/${refund4.id}/receive`, { user: 1 })
  assert(received.code === 200 && received.data?.applyStatus === 5, '平台确认收到退货 → 退款完成', received)

  console.log('== 11. 列表 ==')
  const myList = await call('GET', '/api/orders', { user: 2, query: { status: 6, pageNo: 1, pageSize: 5 } })
  assert(myList.code === 200 && myList.data?.records?.some((o) => o.id === order3), '我的订单按状态 6 筛选', myList.data?.records?.length)
  const adminList = await call('GET', '/api/refunds/all', { user: 1, query: { arbitrationOnly: true } })
  assert(adminList.data?.records?.some((r) => r.id === refund2.id), '管理员只看仲裁单', adminList)
  const myRefunds = await call('GET', '/api/refunds', { user: 2 })
  assert(myRefunds.data?.total >= 3, '我的退款申请列表', myRefunds.data?.total)

  console.log(`\n通过 ${passed} 项，失败 ${failed} 项`)
  process.exit(failed ? 1 : 0)
}

main().catch((e) => {
  console.error('测试脚本执行出错：', e)
  process.exit(1)
})
