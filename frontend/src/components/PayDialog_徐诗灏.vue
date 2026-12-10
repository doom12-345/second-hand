<template>
  <!-- 模拟支付弹窗：接入真实支付时，这里替换为微信 / 支付宝 SDK 的调起页面 -->
  <van-dialog
    v-model:show="show"
    title="模拟支付"
    show-cancel-button
    confirm-button-text="确认支付"
    :before-close="onConfirm"
  >
    <div class="pay-body">
      <div class="pay-amount">{{ money(order?.payAmount) }}</div>
      <van-radio-group v-model="payType" direction="horizontal" class="pay-types">
        <van-radio :name="1">微信支付</van-radio>
        <van-radio :name="2">支付宝</van-radio>
      </van-radio-group>
      <p class="pay-tip">订单号：{{ order?.orderNo }}</p>
    </div>
  </van-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { showLoadingToast, showSuccessToast, closeToast } from 'vant'
import { payCallback, payOrder, money } from '../api/order_徐诗灏'

/**
 * 模拟支付：payOrder 生成支付流水 → payCallback 通知支付成功 → 订单变为待发货。
 * 用法：<PayDialog v-model:show="showPay" :order="order" @paid="reload" />
 */
const show = defineModel('show', { type: Boolean, default: false })
const props = defineProps({
  order: { type: Object, default: null }
})
const emit = defineEmits(['paid'])

const payType = ref(1)

async function onConfirm(action) {
  if (action !== 'confirm') {
    show.value = false
    return
  }
  showLoadingToast({ message: '支付中...', forbidClick: true, duration: 0 })
  try {
    const pay = await payOrder(props.order.id, payType.value)
    await payCallback(pay.payNo, true)
    closeToast()
    showSuccessToast('支付成功')
    show.value = false
    emit('paid')
  } catch (e) {
    closeToast()
    show.value = false
  }
}
</script>

<style scoped>
.pay-body {
  padding: 20px 16px;
  text-align: center;
}
.pay-amount {
  font-size: 28px;
  font-weight: 600;
  color: #e54d42;
}
.pay-types {
  justify-content: center;
  margin-top: 14px;
}
.pay-tip {
  margin-top: 12px;
  font-size: 12px;
  color: #86909c;
}
</style>
