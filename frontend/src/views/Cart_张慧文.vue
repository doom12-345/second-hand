<template>
  <div class="page page-with-actionbar">
    <van-nav-bar title="购物车" fixed placeholder />

    <van-loading v-if="loading" size="24" style="padding: 60px 0; text-align: center" />

    <template v-else>
      <van-empty v-if="!cart.items.length" description="购物车还是空的" image-size="80">
        <van-button round type="primary" size="small" color="#2e7d5b" @click="router.push('/')">
          去逛逛
        </van-button>
      </van-empty>

      <template v-else>
        <div class="cart-list">
          <van-swipe-cell v-for="item in cart.items" :key="item.id">
            <div class="cart-item" :class="{ invalid: item.invalid }">
              <van-checkbox
                :model-value="item.checked === 1"
                :disabled="item.invalid"
                checked-color="#2e7d5b"
                @update:model-value="(value) => toggleChecked(item, value)"
              />
              <div class="cover-wrap" @click="router.push(`/book/${item.bookId}`)">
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
                <div class="title ellipsis-2" @click="router.push(`/book/${item.bookId}`)">
                  {{ item.title }}
                </div>
                <div class="author">{{ item.author || '佚名' }}</div>
                <div v-if="item.invalid" class="invalid-tip">已下架或售罄，无法结算</div>
                <div class="bottom-line">
                  <span class="price"><span class="price-symbol">¥</span>{{ Number(item.salePrice).toFixed(2) }}</span>
                  <van-stepper
                    :model-value="item.quantity"
                    :min="1"
                    :max="Math.max(item.stock || 1, 1)"
                    :disabled="item.invalid"
                    integer
                    @change="(value) => changeQuantity(item, value)"
                  />
                </div>
              </div>
            </div>
            <template #right>
              <van-button square type="danger" text="删除" class="delete-btn" @click="removeItem(item)" />
            </template>
          </van-swipe-cell>
        </div>

        <!-- 底部结算栏 -->
        <van-submit-bar
          :price="checkedAmountFen"
          button-text="去结算"
          :disabled="cart.checkedQuantity === 0"
          button-color="#e54d42"
          @submit="goCheckout"
        >
          <van-checkbox :model-value="allChecked" checked-color="#2e7d5b" @update:model-value="toggleAll">
            全选
          </van-checkbox>
        </van-submit-bar>
      </template>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { fetchCart, removeCartItem, updateCartItem } from '../api/buyer'

const router = useRouter()

const cart = ref({ items: [], itemCount: 0, totalQuantity: 0, checkedQuantity: 0, checkedAmount: 0 })
const loading = ref(true)
const brokenCovers = ref({})

/** Vant 的 SubmitBar 用“分”做单位，后端返回的是元，这里换算一次 */
const checkedAmountFen = computed(() => Math.round(Number(cart.value.checkedAmount || 0) * 100))

const allChecked = computed(() => {
  const validItems = cart.value.items.filter((item) => !item.invalid)
  return validItems.length > 0 && validItems.every((item) => item.checked === 1)
})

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

async function reload() {
  try {
    cart.value = await fetchCart()
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

async function toggleChecked(item, value) {
  try {
    await updateCartItem(item.id, { checked: value ? 1 : 0 })
    await reload()
  } catch (e) {
    /* ignore */
  }
}

async function toggleAll(value) {
  const targets = cart.value.items.filter((item) => !item.invalid && item.checked !== (value ? 1 : 0))
  if (!targets.length) return
  try {
    await Promise.all(targets.map((item) => updateCartItem(item.id, { checked: value ? 1 : 0 })))
    await reload()
  } catch (e) {
    /* ignore */
  }
}

async function changeQuantity(item, value) {
  const quantity = Number(value)
  if (!quantity || quantity === item.quantity) return
  try {
    await updateCartItem(item.id, { quantity })
    await reload()
  } catch (e) {
    await reload()
  }
}

async function removeItem(item) {
  try {
    await showConfirmDialog({ title: '删除商品', message: `确定把《${item.title}》移出购物车吗？` })
  } catch (e) {
    return
  }
  try {
    await removeCartItem(item.id)
    showToast('已删除')
    await reload()
  } catch (e) {
    /* ignore */
  }
}

function goCheckout() {
  if (cart.value.checkedQuantity === 0) {
    showToast('请先勾选要结算的图书')
    return
  }
  router.push('/checkout')
}

onMounted(reload)
</script>

<style scoped>
.cart-list {
  padding: 0 12px;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #fff;
  padding: 12px 0;
  border-bottom: 1px solid #f2f3f5;
}

.cart-item.invalid {
  opacity: 0.55;
}

.cover-wrap {
  width: 64px;
  height: 86px;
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
  display: flex;
  flex-direction: column;
  height: 86px;
}

.title {
  font-size: 13px;
  font-weight: 600;
  line-height: 1.4;
}

.author {
  font-size: 11px;
  color: var(--text-sub);
  margin-top: 2px;
}

.invalid-tip {
  font-size: 11px;
  color: #e54d42;
  margin-top: 2px;
}

.bottom-line {
  margin-top: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.delete-btn {
  height: 100%;
}

:deep(.van-submit-bar) {
  max-width: 480px;
  left: 50%;
  transform: translateX(-50%);
}
</style>
