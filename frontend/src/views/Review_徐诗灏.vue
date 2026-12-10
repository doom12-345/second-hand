<template>
  <div class="review">
    <van-nav-bar title="评价订单" left-arrow fixed placeholder @click-left="$router.back()" />

    <div v-for="entry in entries" :key="entry.item.id" class="card">
      <div class="book">
        <span class="title">{{ entry.item.bookTitle }}</span>
        <span class="meta">{{ entry.item.conditionLevelName }} × {{ entry.item.quantity }}</span>
      </div>
      <van-rate v-model="entry.rating" color="#f5a623" void-icon="star" void-color="#c9cdd4" />
      <van-field
        v-model="entry.content"
        type="textarea"
        rows="2"
        maxlength="200"
        show-word-limit
        placeholder="这本书怎么样？写下你的评价吧（可不填）"
      />
    </div>

    <van-cell-group inset class="block">
      <van-cell title="匿名评价" center>
        <template #right-icon>
          <van-switch v-model="anonymous" size="22" />
        </template>
      </van-cell>
    </van-cell-group>

    <div class="bar">
      <van-button type="primary" block round :loading="submitting" @click="submit">提交评价</van-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showSuccessToast, showLoadingToast, closeToast } from 'vant'
import { fetchOrder, submitReview } from '../api/order_徐诗灏'

/**
 * 评价页：对订单里每一本"未评价、未退款"的书打 1-5 星并写文字，可匿名。
 * 一本书只能评价一次，由后端的唯一索引和状态检查共同保证。
 */
const route = useRoute()
const router = useRouter()
const orderId = Number(route.params.id)

const entries = ref([])
const anonymous = ref(false)
const submitting = ref(false)

onMounted(async () => {
  const order = await fetchOrder(orderId)
  entries.value = order.items
    .filter((item) => item.isReviewed === 0 && item.refundStatus !== 5)
    .map((item) => ({ item, rating: 5, content: '' }))
})

async function submit() {
  if (entries.value.length === 0) {
    showSuccessToast('没有需要评价的图书')
    return
  }
  submitting.value = true
  showLoadingToast({ message: '提交中...', forbidClick: true, duration: 0 })
  try {
    await submitReview(orderId, {
      isAnonymous: anonymous.value,
      reviews: entries.value.map((entry) => ({
        orderItemId: entry.item.id,
        rating: entry.rating,
        content: entry.content
      }))
    })
    closeToast()
    showSuccessToast('评价成功')
    router.replace(`/order/${orderId}`)
  } catch (e) {
    closeToast()
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.card {
  margin: 10px 12px;
  padding: 12px;
  background: #fff;
  border-radius: 8px;
}
.book {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}
.title { font-size: 15px; }
.meta { font-size: 12px; color: #86909c; }
.block { margin-top: 10px !important; }
.bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 10px 16px calc(10px + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1px solid #f2f3f5;
}
</style>
