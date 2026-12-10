<template>
  <div class="order-detail">
    <van-nav-bar title="订单详情" left-arrow fixed placeholder @click-left="$router.back()" />

    <div class="head" :class="`bg-${order?.orderStatus}`">
      <div class="head-status">{{ order?.orderStatusName }}</div>
      <div class="head-tip">{{ headTip }}</div>
    </div>

    <!-- 收货信息 -->
    <van-cell-group inset class="block">
      <van-cell title="收货人" :value="`${order?.receiverName} ${order?.receiverPhone}`" />
      <van-cell title="收货地址" :label="order?.receiverAddress" />
      <van-cell v-if="order?.remark" title="买家备注" :label="order.remark" />
    </van-cell-group>

    <!-- 商品明细 -->
    <van-cell-group inset class="block">
      <van-cell v-for="item in order?.items" :key="item.id" center>
        <template #title>
          <div class="book">
            <span class="book-title">{{ item.bookTitle }}</span>
            <span class="book-meta">{{ item.conditionLevelName }} × {{ item.quantity }}</span>
            <van-tag v-if="item.refundStatus !== null && item.refundStatus !== undefined" plain type="warning">
              {{ item.refundStatusName }}
            </van-tag>
          </div>
        </template>
        <template #value>
          <div class="book-price">{{ money(item.totalAmount) }}</div>
        </template>
      </van-cell>
      <van-cell title="商品金额" :value="money(order?.totalAmount)" />
      <van-cell title="满减优惠" :value="discountText(order?.discountAmount)" />
      <van-cell title="运费" :value="Number(order?.freightAmount) === 0 ? '免运费' : money(order?.freightAmount)" />
      <van-cell title="实付" :value="money(order?.payAmount)" class="pay-amount" />
    </van-cell-group>

    <!-- 物流 -->
    <van-cell-group v-if="order?.logistics" inset class="block" is-link @click="$router.push(`/order/${order.id}/logistics`)">
      <van-cell title="物流信息" :label="`${order.logistics.expressCompany} ${order.logistics.trackingNo}`" is-link />
      <van-cell title="物流状态" :value="order.logistics.logisticsStatusName" />
    </van-cell-group>

    <!-- 退款记录 -->
    <van-cell-group v-if="order?.refunds?.length" inset class="block">
      <van-cell v-for="refund in order.refunds" :key="refund.id" center
                :label="`${refund.refundTypeName} · ${refund.reasonName}`">
        <template #title>
          <span class="book-title">{{ refund.bookTitle }}</span>
        </template>
        <template #value>
          <span class="refund">{{ money(refund.refundAmount) }} · {{ refund.applyStatusName }}</span>
        </template>
      </van-cell>
    </van-cell-group>

    <!-- 时间线 -->
    <van-cell-group inset class="block">
      <van-cell v-if="order?.createTime" title="下单时间" :value="order.createTime" />
      <van-cell v-if="order?.payTime" title="支付时间" :value="order.payTime" />
      <van-cell v-if="order?.shipTime" title="发货时间" :value="order.shipTime" />
      <van-cell v-if="order?.finishTime" title="完成时间" :value="order.finishTime" />
      <van-cell v-if="order?.cancelReason" title="取消原因" :value="order.cancelReason" />
    </van-cell-group>

    <!-- 管理员操作：演示时把浏览器里的 userId 改成 1（admin）即可看到 -->
    <van-cell-group v-if="admin" inset class="block" title="管理员操作">
      <van-cell v-if="order?.orderStatus === 1" title="发货" is-link @click="showShip = true" />
      <van-cell v-if="order?.logistics" title="新增物流轨迹" is-link @click="showTrace = true" />
      <van-cell v-for="refund in pendingRefunds" :key="refund.id" center
                :title="`${refund.isArbitration === 1 && refund.applyStatus === 0 ? '待仲裁' : refund.applyStatusName}：${refund.bookTitle}（${money(refund.refundAmount)}）`"
                :label="refund.auditRemark" is-link @click="decide(refund)" />
    </van-cell-group>

    <!-- 买家操作栏 -->
    <div v-if="order" class="bar">
      <van-button v-if="order.actions.canRefund" plain type="primary" @click="$router.push(`/order/${order.id}/refund`)">
        申请退款
      </van-button>
      <van-button v-if="order.actions.canCancel" plain @click="cancel">取消订单</van-button>
      <van-button v-if="order.actions.canPay" type="danger" @click="showPay = true">去支付</van-button>
      <van-button v-if="order.actions.canConfirm" type="primary" @click="confirm">确认收货</van-button>
      <van-button v-if="order.actions.canReview" type="primary" @click="$router.push(`/order/${order.id}/review`)">评价</van-button>
    </div>

    <PayDialog v-model:show="showPay" :order="order" @paid="load" />

    <!-- 发货弹窗 -->
    <van-dialog v-model:show="showShip" title="订单发货" show-cancel-button :before-close="doShip">
      <van-field v-model="shipForm.expressCompany" label="快递公司" placeholder="如：顺丰速运" />
      <van-field v-model="shipForm.trackingNo" label="快递单号" placeholder="如：SF1234567890123" />
    </van-dialog>

    <!-- 退款审核 / 仲裁弹窗 -->
    <van-dialog v-model:show="showDecide" :title="decideForm.arbitration ? '仲裁判定' : '退款审核'"
                show-cancel-button confirm-button-text="提交" :before-close="doDecide">
      <van-field label="处理结果">
        <template #input>
          <van-radio-group v-model="decideForm.approve" direction="horizontal">
            <van-radio :name="true">同意退款</van-radio>
            <van-radio :name="false">驳回</van-radio>
          </van-radio-group>
        </template>
      </van-field>
      <van-field v-model="decideForm.remark" label="处理意见" placeholder="驳回时请填写原因" />
    </van-dialog>

    <!-- 新增轨迹弹窗 -->
    <van-dialog v-model:show="showTrace" title="新增物流轨迹" show-cancel-button :before-close="doTrace">
      <van-field label="物流状态">
        <template #input>
          <van-radio-group v-model="traceForm.logisticsStatus" direction="horizontal">
            <van-radio v-for="s in traceStatus" :key="s.value" :name="s.value">{{ s.label }}</van-radio>
          </van-radio-group>
        </template>
      </van-field>
      <van-field v-model="traceForm.content" label="轨迹描述" placeholder="如：快递已到达南京转运中心" />
    </van-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { showConfirmDialog, showSuccessToast } from 'vant'
import {
  arbitrateRefund, auditRefund, cancelOrder, confirmOrder, confirmReturnReceived, fetchOrder, isAdmin,
  money, pushTrace, shipOrder
} from '../api/order_徐诗灏'
import PayDialog from '../components/PayDialog_徐诗灏.vue'

const route = useRoute()
const orderId = Number(route.params.id)

const order = ref(null)
const admin = isAdmin()
const showPay = ref(false)
const showShip = ref(false)
const showTrace = ref(false)
const showDecide = ref(false)
const decideForm = ref({ id: 0, arbitration: false, approve: true, remark: '' })
const shipForm = ref({ expressCompany: '顺丰速运', trackingNo: '' })
const traceForm = ref({ logisticsStatus: 1, content: '' })
const traceStatus = [
  { value: 1, label: '运输中' },
  { value: 2, label: '派送中' },
  { value: 3, label: '已签收' }
]

const headTip = computed(() => ({
  0: '请在 30 分钟内完成支付，超时订单自动关闭',
  1: '支付成功，平台正在备货发货',
  2: '图书已发出，收到后请确认收货',
  3: '订单已完成，可以对图书评价',
  4: '订单已取消',
  5: '退款处理中，请耐心等待',
  6: '货款已退回支付账户'
}[order.value?.orderStatus] || ''))

/** 需要管理员处理的退款：待审核、退货中（已同意等平台收货） */
const pendingRefunds = computed(() => (order.value?.refunds || []).filter((r) => r.applyStatus === 0 || r.applyStatus === 3))

async function load() {
  order.value = await fetchOrder(orderId)
}

onMounted(load)

function cancel() {
  showConfirmDialog({ title: '取消订单', message: '取消后库存会恢复，确定取消吗？' })
    .then(() => cancelOrder(orderId, '买家主动取消'))
    .then(() => {
      showSuccessToast('订单已取消')
      load()
    })
    .catch(() => {})
}

function confirm() {
  showConfirmDialog({ title: '确认收货', message: '确认后订单完成，货款将结算给卖家。' })
    .then(() => confirmOrder(orderId))
    .then(() => {
      showSuccessToast('确认收货成功')
      load()
    })
    .catch(() => {})
}

async function doShip(action) {
  if (action !== 'confirm') return true
  await shipOrder(orderId, shipForm.value)
  showSuccessToast('发货成功')
  load()
  return true
}

async function doTrace(action) {
  if (action !== 'confirm') return true
  await pushTrace(orderId, traceForm.value)
  showSuccessToast('轨迹已更新')
  load()
  return true
}

/** 管理员处理退款：待审核 → 同意 / 驳回；退货中 → 确认收到退货并退款 */
function decide(refund) {
  if (refund.applyStatus === 3) {
    showConfirmDialog({ title: '确认收到退货', message: '确认平台已收到买家寄回的图书？确认后立即退款。' })
      .then(() => confirmReturnReceived(refund.id))
      .then(() => {
        showSuccessToast('已退款')
        load()
      })
      .catch(() => {})
    return
  }
  decideForm.value = { id: refund.id, arbitration: refund.isArbitration === 1, approve: true, remark: '' }
  showDecide.value = true
}

async function doDecide(action) {
  if (action !== 'confirm') return true
  const form = decideForm.value
  const call = form.arbitration ? arbitrateRefund : auditRefund
  await call(form.id, form.approve, form.remark)
  showSuccessToast(form.approve ? '已同意' : '已驳回')
  load()
  return true
}

const discountText = (value) => (Number(value) > 0 ? '-' + money(value) : '无')
</script>

<style scoped>
.head {
  padding: 24px 20px 40px;
  color: #fff;
  background: linear-gradient(135deg, #e58a42, #e54d42);
}
.head.bg-1, .head.bg-2, .head.bg-3 { background: linear-gradient(135deg, #5b8c6f, #2e7d5b); }
.head.bg-4, .head.bg-5, .head.bg-6 { background: linear-gradient(135deg, #86909c, #4e5969); }
.head-status { font-size: 22px; font-weight: 600; }
.head-tip { margin-top: 6px; font-size: 13px; opacity: 0.9; }
.block { margin-top: 10px !important; }
.book { display: flex; flex-direction: column; }
.book-title { font-size: 15px; }
.book-meta { margin-top: 2px; font-size: 12px; color: #86909c; }
.book-price { color: #e54d42; }
.refund { font-size: 13px; color: #b8794e; }
.pay-amount :deep(.van-cell__value) { color: #e54d42; font-weight: 600; }
.admin-btns { display: flex; gap: 6px; }
.order-detail { padding-bottom: 72px; }
.bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 10px 16px;
  padding-bottom: calc(10px + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1px solid #f2f3f5;
}
</style>
