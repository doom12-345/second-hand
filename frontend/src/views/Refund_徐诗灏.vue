<template>
  <div class="refund">
    <van-nav-bar :title="mode === 'apply' ? '申请退款' : '退款/售后'" left-arrow fixed placeholder @click-left="leave" />

    <!-- ===================== 申请退款 ===================== -->
    <template v-if="mode === 'apply'">
      <van-cell-group inset class="block">
        <van-field label="退款商品">
          <template #input>
            <!-- 一行商品一条退款申请；订单里有多本书时先选要退的那一本 -->
            <div class="item-list">
              <van-radio-group v-model="selectedItemId">
                <van-radio v-for="row in refundableItems" :key="row.id" :name="row.id" class="item-radio">
                  {{ row.bookTitle }} × {{ row.quantity }}（{{ money(row.totalAmount) }}）
                </van-radio>
              </van-radio-group>
            </div>
          </template>
        </van-field>
      </van-cell-group>

      <van-cell-group inset class="block" title="退款信息">
        <van-field label="退款类型">
          <template #input>
            <!-- 待发货只能仅退款；已发货 / 已完成必须退货退款（规则由后端校验） -->
            <van-radio-group v-model="form.refundType" direction="horizontal">
              <van-radio v-if="allowOnlyRefund" :name="1">仅退款</van-radio>
              <van-radio :name="2">退货退款</van-radio>
            </van-radio-group>
          </template>
        </van-field>
        <van-field label="退款原因">
          <template #input>
            <select v-model="form.reasonCode" class="select">
              <option value="QUALITY">品相不符</option>
              <option value="DAMAGE">破损</option>
              <option value="WRONG">发错</option>
              <option value="OTHER">其他</option>
            </select>
          </template>
        </van-field>
        <van-field v-model="form.refundAmount" label="退款金额" type="number" placeholder="不填表示全额" />
        <van-field
          v-model="form.refundDesc"
          label="问题描述"
          type="textarea"
          rows="3"
          maxlength="200"
          show-word-limit
          placeholder="请描述遇到的问题，便于平台处理"
        />
        <van-field
          v-model="form.imageUrls"
          label="凭证图片"
          placeholder="图片地址，多张用英文逗号隔开"
        />
      </van-cell-group>

      <div class="notice">
        <van-icon name="info-o" />
        <span>待发货订单可全额退款；已发货订单需寄回图书，平台收到后退款；订单完成后 7 天内可申请。</span>
      </div>

      <div class="bar">
        <van-button type="danger" block round :loading="submitting" @click="submit">提交申请</van-button>
      </div>
    </template>

    <!-- ===================== 我的退款列表 ===================== -->
    <template v-else>
      <van-pull-refresh v-model="refreshing" @refresh="reload">
        <div v-for="refund in refunds" :key="refund.id" class="card">
          <div class="card-head">
            <span class="no">{{ refund.refundNo }}</span>
            <span class="status">{{ refund.applyStatusName }}</span>
          </div>
          <div class="row">
            <span class="title van-ellipsis">{{ refund.bookTitle }}</span>
            <span class="amount">{{ money(refund.refundAmount) }}</span>
          </div>
          <div class="meta">
            {{ refund.refundTypeName }} · {{ refund.reasonName }}<template v-if="refund.isArbitration === 1"> · 仲裁</template>
          </div>
          <div v-if="refund.auditRemark" class="meta">处理意见：{{ refund.auditRemark }}</div>
          <div v-if="refund.returnTrackingNo" class="meta">退货单号：{{ refund.returnTrackingNo }}</div>

          <div class="actions">
            <!-- 已驳回且未仲裁过：可申请仲裁（只能一次） -->
            <van-button v-if="refund.applyStatus === 2 && refund.isArbitration !== 1" size="small" plain type="primary" @click="arbitrate(refund)">
              申请仲裁
            </van-button>
            <!-- 退货中：填写退货快递单号 -->
            <van-button v-if="refund.applyStatus === 3 && !refund.returnTrackingNo" size="small" type="primary" @click="fillTracking(refund)">
              填写退货单号
            </van-button>
          </div>
        </div>
        <van-empty v-if="loaded && refunds.length === 0" description="暂无退款申请" />
      </van-pull-refresh>
    </template>

    <!-- 填写退货单号弹窗（售后列表模式下使用） -->
    <van-dialog v-model:show="showTracking" title="填写退货单号" show-cancel-button confirm-button-text="提交" :before-close="doFillTracking">
      <p class="tracking-tip">请先把图书寄回平台，再填写快递单号，平台收到货后退款。</p>
      <van-field v-model="trackingForm.value" label="快递单号" placeholder="如：YT20261208001" />
    </van-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showConfirmDialog, showSuccessToast, showLoadingToast, showToast, closeToast } from 'vant'
import {
  applyRefund, fetchMyRefunds, fetchOrder, fillReturnTracking, money, requestArbitration
} from '../api/order_徐诗灏'

/**
 * 售后页，两种模式：
 *  - /refunds                    我的退款申请列表（可申请仲裁、填写退货单号）
 *  - /order/:id/refund           对该订单里的某一行商品提交退款申请（?orderItemId= 可指定）
 */
const route = useRoute()
const router = useRouter()

const mode = computed(() => (route.params.id ? 'apply' : 'list'))

// ---------------- 申请 ----------------
const order = ref(null)
/** 可以申请退款的商品行：没有申请过，或上一次申请被驳回 */
// 后端配置了"空字段不输出"，所以没有申请过退款的商品行没有 refundStatus 这个属性
const refundableItems = computed(() =>
  (order.value?.items || []).filter((i) => i.refundStatus == null || i.refundStatus === 2)
)
const selectedItemId = ref(null)
const item = computed(() => refundableItems.value.find((i) => i.id === selectedItemId.value) || null)
const form = ref({ refundType: 1, reasonCode: 'DAMAGE', refundDesc: '', imageUrls: '', refundAmount: '' })
const submitting = ref(false)

/** 订单还是"待发货"时才允许仅退款 */
const allowOnlyRefund = computed(() => order.value?.orderStatus === 1)

async function loadApply() {
  order.value = await fetchOrder(Number(route.params.id))
  // 链接里带了 orderItemId 就用它，否则默认选第一本可退的书
  const wanted = Number(route.query.orderItemId)
  selectedItemId.value = refundableItems.value.some((i) => i.id === wanted)
    ? wanted
    : refundableItems.value[0]?.id ?? null
  form.value.refundType = allowOnlyRefund.value ? 1 : 2
}

async function submit() {
  if (!item.value) {
    showSuccessToast('该订单没有可以申请退款的商品')
    return
  }
  submitting.value = true
  showLoadingToast({ message: '提交中...', forbidClick: true, duration: 0 })
  try {
    await applyRefund({
      orderItemId: item.value.id,
      refundType: form.value.refundType,
      reasonCode: form.value.reasonCode,
      refundDesc: form.value.refundDesc,
      imageUrls: form.value.imageUrls || null,
      refundAmount: form.value.refundAmount === '' ? null : Number(form.value.refundAmount)
    })
    closeToast()
    showSuccessToast('申请已提交')
    router.replace('/refunds')
  } catch (e) {
    closeToast()
  } finally {
    submitting.value = false
  }
}

function leave() {
  if (mode.value === 'apply') {
    router.replace('/refunds')
  } else {
    router.push('/orders')
  }
}

// ---------------- 列表 ----------------
const refunds = ref([])
const loaded = ref(false)
const refreshing = ref(false)
const showTracking = ref(false)
const trackingForm = ref({ id: 0, value: '' })

async function reload() {
  try {
    const page = await fetchMyRefunds({ pageNo: 1, pageSize: 50 })
    refunds.value = page.records || []
  } finally {
    loaded.value = true
    refreshing.value = false
  }
}

function arbitrate(refund) {
  showConfirmDialog({ title: '申请仲裁', message: '平台驳回了你的退款申请。仲裁由管理员判定，结果为最终结果，确定申请吗？' })
    .then(() => requestArbitration(refund.id))
    .then(() => {
      showSuccessToast('已提交仲裁')
      reload()
    })
    .catch(() => {})
}

function fillTracking(refund) {
  trackingForm.value = { id: refund.id, value: '' }
  showTracking.value = true
}

async function doFillTracking(action) {
  if (action !== 'confirm') return true
  const value = trackingForm.value.value.trim()
  if (!value) {
    showToast('请输入退货快递单号')
    return false
  }
  await fillReturnTracking(trackingForm.value.id, value)
  showSuccessToast('已提交')
  reload()
  return true
}

watch(mode, (value) => value === 'apply' && loadApply(), { immediate: true })
onMounted(reload)
</script>

<style scoped>
.block { margin-top: 10px !important; }
.book { display: flex; flex-direction: column; }
.item-list { width: 100%; }
.item-radio { margin: 4px 0; font-size: 14px; }
.tracking-tip { margin: 0; padding: 16px 16px 4px; font-size: 13px; color: #86909c; }
.title { font-size: 15px; }
.meta { margin-top: 2px; font-size: 12px; color: #86909c; }
.price { color: #e54d42; }
.select {
  width: 100%;
  padding: 6px 0;
  border: 0;
  font-size: 15px;
  background: transparent;
}
.notice {
  display: flex;
  gap: 6px;
  margin: 12px 16px;
  font-size: 12px;
  line-height: 1.6;
  color: #86909c;
}
.bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 10px 16px calc(10px + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1px solid #f2f3f5;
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
.status { color: #b8794e; font-weight: 600; }
.row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-top: 8px;
}
.amount { color: #e54d42; }
.actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
}
</style>
