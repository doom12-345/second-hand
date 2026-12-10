<template>
  <div class="order-list">
    <van-nav-bar title="我的订单" fixed placeholder>
      <template #left>
        <span class="link" @click="toggleAccount">{{ accountLabel }}</span>
      </template>
      <template #right>
        <span class="link" @click="$router.push('/refunds')">退款/售后</span>
      </template>
    </van-nav-bar>

    <van-tabs v-model:active="active" sticky offset-top="46" color="#2e7d5b">
      <van-tab v-for="tab in tabs" :key="tab.name" :name="tab.name" :title="tab.title" />
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="reload">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多订单了"
        :immediate-check="false"
        @load="loadMore"
      >
        <div v-for="order in orders" :key="order.id" class="card" @click="$router.push(`/order/${order.id}`)">
          <div class="card-head">
            <span class="order-no">{{ order.orderNo }}</span>
            <span class="status" :class="`s-${order.orderStatus}`">{{ order.orderStatusName }}</span>
          </div>

          <div v-for="item in order.items" :key="item.id" class="item">
            <div class="cover">{{ item.bookTitle.slice(0, 1) }}</div>
            <div class="info">
              <div class="title van-ellipsis">{{ item.bookTitle }}</div>
              <div class="meta">{{ item.conditionLevelName }} · 数量 {{ item.quantity }}</div>
            </div>
            <div class="price">{{ money(item.salePrice) }}</div>
          </div>

          <div class="card-foot">
            <span class="amount">
              共 {{ itemCount(order) }} 件，实付 <b>{{ money(order.payAmount) }}</b>
            </span>
            <span class="gap" />
            <van-button
              v-if="order.actions.canCancel"
              size="small"
              plain
              @click.stop="cancel(order)"
            >取消订单</van-button>
            <van-button
              v-if="order.actions.canPay"
              size="small"
              type="danger"
              @click.stop="openPay(order)"
            >去支付</van-button>
            <van-button
              v-if="order.actions.canConfirm"
              size="small"
              type="primary"
              @click.stop="confirm(order)"
            >确认收货</van-button>
            <van-button
              v-if="order.actions.canReview"
              size="small"
              plain
              type="primary"
              @click.stop="$router.push(`/order/${order.id}/review`)"
            >去评价</van-button>
          </div>
        </div>

        <van-empty v-if="finished && orders.length === 0" description="暂无相关订单" />
      </van-list>
    </van-pull-refresh>

    <PayDialog v-model:show="showPay" :order="payingOrder" @paid="reload" />
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { showConfirmDialog, showSuccessToast } from 'vant'
import { cancelOrder, confirmOrder, fetchOrders, money, currentAccount, ACCOUNT_NAME } from '../api/order_徐诗灏'
import { switchAccount } from '../api/http'
import PayDialog from '../components/PayDialog_徐诗灏.vue'

/**
 * 订单中心：按状态分页查看订单，并提供支付、取消、确认收货、评价入口。
 * 能做哪些操作由后端返回的 actions 决定，前端不重复判断状态。
 * <p>
 * 左上角的账号名可以点：在买家 / 管理员之间切换，用来演示发货、退款审核这些管理员操作。
 * 登录页做好后删掉这个切换入口即可。
 */
const accountLabel = ref('')
const updateAccountLabel = () => {
  const name = currentAccount()
  accountLabel.value = ACCOUNT_NAME[name] || name
}
const toggleAccount = () => {
  const next = currentAccount() === 'admin' ? 'buyer01' : 'admin'
  switchAccount(next)
  window.location.reload()
}

const tabs = [
  { name: 'all', title: '全部' },
  { name: 0, title: '待付款' },
  { name: 1, title: '待发货' },
  { name: 2, title: '待收货' },
  { name: 3, title: '已完成' }
]

const active = ref('all')
const orders = ref([])
const pageNo = ref(1)
const pageSize = 10
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const showPay = ref(false)
const payingOrder = ref(null)

const itemCount = (order) => (order.items || []).reduce((sum, item) => sum + item.quantity, 0)

async function loadMore() {
  loading.value = true
  try {
    const page = await fetchOrders({
      pageNo: pageNo.value,
      pageSize,
      status: active.value === 'all' ? undefined : active.value
    })
    orders.value = orders.value.concat(page.records || [])
    finished.value = page.current >= page.pages
    pageNo.value += 1
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function reload() {
  orders.value = []
  pageNo.value = 1
  finished.value = false
  loadMore()
}

watch(active, reload)
onMounted(() => {
  updateAccountLabel()
  reload()
})

function openPay(order) {
  payingOrder.value = order
  showPay.value = true
}

function cancel(order) {
  showConfirmDialog({ title: '取消订单', message: '取消后库存会恢复，确定取消吗？' })
    .then(() => cancelOrder(order.id, '买家主动取消'))
    .then(() => {
      showSuccessToast('订单已取消')
      reload()
    })
    .catch(() => {})
}

function confirm(order) {
  showConfirmDialog({ title: '确认收货', message: '请确认已收到图书，确认后订单完成并为卖家结算。' })
    .then(() => confirmOrder(order.id))
    .then(() => {
      showSuccessToast('确认收货成功')
      reload()
    })
    .catch(() => {})
}

defineExpose({ reload })
</script>

<style scoped>
.link {
  color: #2e7d5b;
  font-size: 14px;
}
.card {
  margin: 10px 12px;
  padding: 12px;
  background: #fff;
  border-radius: 8px;
}
.card-head {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #86909c;
}
.status.s-0 { color: #e54d42; font-weight: 600; }
.status.s-2 { color: #2e7d5b; font-weight: 600; }
.status.s-5, .status.s-6 { color: #b8794e; }
.item {
  display: flex;
  align-items: center;
  margin-top: 10px;
}
.cover {
  width: 48px;
  height: 48px;
  line-height: 48px;
  margin-right: 10px;
  border-radius: 4px;
  text-align: center;
  color: #fff;
  background: linear-gradient(135deg, #5b8c6f, #8fb89b);
}
.item:nth-child(odd) .cover { background: linear-gradient(135deg, #7a6ea8, #a89cc9); }
.info { flex: 1; min-width: 0; }
.title { font-size: 15px; }
.meta { font-size: 12px; color: #86909c; }
.price { font-size: 14px; }
.card-foot {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
  font-size: 13px;
}
.amount b { color: #e54d42; }
.gap { flex: 1; }
</style>
