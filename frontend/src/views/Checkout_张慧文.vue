<template>
  <div class="page page-with-actionbar">
    <van-nav-bar title="确认订单" left-arrow fixed placeholder @click-left="router.back()" />

    <van-loading v-if="loading" size="24" style="padding: 60px 0; text-align: center" />

    <template v-else-if="settlement">
      <!-- 商品清单 -->
      <div class="section-card">
        <div class="section-title">
          <span>商品清单</span>
          <span class="more">共 {{ settlement.itemCount }} 件</span>
        </div>
        <div v-for="item in settlement.items" :key="item.id" class="checkout-item">
          <div class="cover-wrap">
            <img
              v-if="item.coverUrl && !brokenCovers[item.id]"
              :src="item.coverUrl"
              class="cover"
              :alt="item.title"
              @error="markBroken(item.id)"
            />
            <div v-else class="cover cover-placeholder" :style="placeholderStyle(item.bookId)">
              {{ item.title.slice(0, 4) }}
            </div>
          </div>
          <div class="info">
            <div class="title ellipsis-2">{{ item.title }}</div>
            <div class="qty">× {{ item.quantity }}</div>
          </div>
          <div class="price"><span class="price-symbol">¥</span>{{ Number(item.subtotal).toFixed(2) }}</div>
        </div>
      </div>

      <!-- 金额明细 -->
      <div class="section-card">
        <div class="section-title">金额明细</div>
        <div class="fee-row">
          <span>商品金额</span>
          <span>¥{{ Number(settlement.goodsAmount).toFixed(2) }}</span>
        </div>
        <div class="fee-row">
          <span>满减优惠 <span class="rule">{{ settlement.discountRule }}</span></span>
          <span class="discount">-¥{{ Number(settlement.discount).toFixed(2) }}</span>
        </div>
        <div class="fee-row">
          <span>运费 <span class="rule">{{ settlement.freightRule }}</span></span>
          <span>{{ Number(settlement.freight) === 0 ? '免运费' : '¥' + Number(settlement.freight).toFixed(2) }}</span>
        </div>
        <div class="fee-row total">
          <span>应付金额</span>
          <span class="price"><span class="price-symbol">¥</span>{{ Number(settlement.payable).toFixed(2) }}</span>
        </div>
      </div>

      <!-- 提示 -->
      <div class="section-card tip-card">
        <van-icon name="info-o" />
        <span>二手书为特殊商品，下单后不支持无理由退货；质量问题可申请退款。</span>
      </div>

      <van-submit-bar
        :price="payableFen"
        button-text="提交订单"
        button-color="#e54d42"
        @submit="submitOrder"
      >
        <span class="pay-label">应付</span>
      </van-submit-bar>
    </template>

    <van-empty v-else description="没有待结算的商品" image-size="70" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { checkout } from '../api/buyer'
import { createOrder } from '../api/order_徐诗灏'

const router = useRouter()

const settlement = ref(null)
const loading = ref(true)
const brokenCovers = ref({})

const payableFen = computed(() => Math.round(Number(settlement.value?.payable || 0) * 100))

function markBroken(id) {
  brokenCovers.value = { ...brokenCovers.value, [id]: true }
}

function placeholderStyle(id) {
  const palette = [
    ['#5b8c6f', '#8fb89b'],
    ['#7a6ea8', '#a89cc9'],
    ['#b8794e', '#d9a06f'],
    ['#4d7ea8', '#7aa8c9'],
    ['#a85b6b', '#c98f9b'],
    ['#6b8f3d', '#9ab86a']
  ]
  const [from, to] = palette[Number(id) % palette.length]
  return { background: `linear-gradient(135deg, ${from}, ${to})` }
}

/**
 * 提交订单：调用订单模块的 POST /api/orders（负责人：徐诗灏，联调时已对接）。
 * 请求体不传 items，后端会取购物车里已勾选的商品，并按同样的规则重算满减和运费。
 * 收货地址：地址管理页面还没有，这里先用演示账号的默认地址
 * （buyer01 → 地址 1，buyer02 → 地址 3），可在 localStorage 的 addressId 里手动指定。
 * 地址模块完成后，把这里换成"查询当前用户默认地址"的接口。
 */
async function submitOrder() {
  try {
    const userId = localStorage.getItem('userId') || '2'
    const addressId = Number(localStorage.getItem('addressId') || (userId === '3' ? 3 : 1))
    const orderId = await createOrder({ addressId })
    showToast('下单成功')
    router.replace(`/order/${orderId}`)
  } catch (e) {
    // 失败提示由 http.js 统一弹出
  }
}

onMounted(async () => {
  try {
    settlement.value = await checkout()
  } catch (e) {
    settlement.value = null
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.checkout-item {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f7f8fa;
}

.checkout-item:last-child {
  border-bottom: none;
}

.cover-wrap {
  width: 52px;
  height: 70px;
  border-radius: 6px;
  overflow: hidden;
  background: #f2f3f5;
  flex-shrink: 0;
}

.cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.info {
  flex: 1;
  min-width: 0;
}

.title {
  font-size: 13px;
  line-height: 1.4;
}

.qty {
  font-size: 12px;
  color: var(--text-sub);
  margin-top: 4px;
}

.fee-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  padding: 6px 0;
  color: var(--text-main);
}

.fee-row .rule {
  font-size: 11px;
  color: var(--text-sub);
  margin-left: 4px;
}

.fee-row .discount {
  color: #e54d42;
}

.fee-row.total {
  border-top: 1px solid #f2f3f5;
  margin-top: 4px;
  padding-top: 10px;
  font-weight: 600;
}

.tip-card {
  display: flex;
  gap: 6px;
  font-size: 12px;
  color: var(--text-sub);
  line-height: 1.6;
  align-items: flex-start;
}

.pay-label {
  font-size: 13px;
  color: var(--text-sub);
  margin-right: 8px;
}

:deep(.van-submit-bar) {
  max-width: 480px;
  left: 50%;
  transform: translateX(-50%);
}
</style>
