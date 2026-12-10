<template>
  <div class="app-shell">
    <router-view v-slot="{ Component }">
      <keep-alive include="HomePage">
        <component :is="Component" />
      </keep-alive>
    </router-view>

    <!-- 底部导航：只在首页/分类/购物车/订单显示 -->
    <van-tabbar v-if="showTabbar" route active-color="#2e7d5b" inactive-color="#86909c">
      <van-tabbar-item replace to="/" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item replace to="/category" icon="apps-o">分类</van-tabbar-item>
      <van-tabbar-item replace to="/cart" icon="shopping-cart-o" :badge="cartBadge">购物车</van-tabbar-item>
      <van-tabbar-item replace to="/orders" icon="orders-o">订单</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { fetchCart } from './api/buyer'

const route = useRoute()
const showTabbar = computed(() => Boolean(route.meta.tabbar))

/** 购物车角标：每次切到带 Tabbar 的页面时刷新一次，避免多页各自维护状态 */
const cartBadge = ref('')
async function refreshCartBadge() {
  try {
    const cart = await fetchCart()
    cartBadge.value = cart.totalQuantity > 0 ? String(cart.totalQuantity) : ''
  } catch (e) {
    cartBadge.value = ''
  }
}

watch(
  () => route.path,
  (path) => {
    if (showTabbar.value) {
      refreshCartBadge()
    }
  },
  { immediate: true }
)
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  padding-bottom: env(safe-area-inset-bottom);
}
</style>
