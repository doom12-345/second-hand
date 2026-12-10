<template>
  <div class="page page-with-actionbar">
    <van-nav-bar title="图书详情" left-arrow fixed placeholder @click-left="router.back()" />

    <van-loading v-if="loading" size="24" style="padding: 60px 0; text-align: center" />

    <template v-else-if="book">
      <!-- 图片轮播：无图时用渐变色块占位 -->
      <van-swipe v-if="images.length && !imageBroken" class="swipe" :autoplay="4000" indicator-color="#fff">
        <van-swipe-item v-for="(image, index) in images" :key="index">
          <img :src="image" class="swipe-image" :alt="book.title" @error="imageBroken = true" />
        </van-swipe-item>
      </van-swipe>
      <div v-else class="swipe cover-placeholder" :style="placeholderStyle">{{ book.title }}</div>

      <!-- 价格与标题 -->
      <div class="section-card price-card">
        <div class="price-line">
          <span class="price big"><span class="price-symbol">¥</span>{{ Number(book.salePrice).toFixed(2) }}</span>
          <span v-if="book.originalPrice" class="price-original">原价 ¥{{ Number(book.originalPrice).toFixed(2) }}</span>
          <van-tag type="success" plain>{{ conditionText }}</van-tag>
          <van-tag v-if="book.saleStatus !== 1" type="danger" plain style="margin-left: 4px">已售出</van-tag>
        </div>
        <div class="title">{{ book.title }}</div>
        <div v-if="book.subtitle" class="subtitle">{{ book.subtitle }}</div>
        <div class="meta-line">
          <span>{{ book.author || '佚名' }}</span>
          <span v-if="book.publisher"> · {{ book.publisher }}</span>
        </div>
        <div class="tag-line">
          <van-tag v-for="tag in tagList" :key="tag" plain type="primary" style="margin-right: 6px">{{ tag }}</van-tag>
        </div>
      </div>

      <!-- 关键信息 -->
      <div class="section-card">
        <div class="info-grid">
          <div class="info-item">
            <div class="info-value">{{ conditionText }}</div>
            <div class="info-label">品相</div>
          </div>
          <div class="info-item">
            <div class="info-value">{{ book.stock }}</div>
            <div class="info-label">库存</div>
          </div>
          <div class="info-item">
            <div class="info-value">{{ book.soldCount || 0 }}</div>
            <div class="info-label">已售</div>
          </div>
          <div class="info-item">
            <div class="info-value">{{ book.viewCount || 0 }}</div>
            <div class="info-label">浏览</div>
          </div>
        </div>
      </div>

      <!-- 出版信息 -->
      <div class="section-card">
        <div class="section-title">图书信息</div>
        <div class="kv"><span class="k">分类</span><span class="v">{{ book.categoryName || '未分类' }}</span></div>
        <div class="kv"><span class="k">版次</span><span class="v">{{ book.edition || '—' }}</span></div>
        <div class="kv"><span class="k">出版日期</span><span class="v">{{ book.publishDate || '—' }}</span></div>
        <div class="kv"><span class="k">译者</span><span class="v">{{ book.translator || '—' }}</span></div>
      </div>

      <!-- 简介与瑕疵 -->
      <div class="section-card">
        <div class="section-title">内容简介</div>
        <div class="paragraph">{{ book.description || '暂无简介' }}</div>
      </div>
      <div class="section-card">
        <div class="section-title">瑕疵说明</div>
        <div class="paragraph defect">{{ book.defectDesc || '卖家未填写瑕疵说明' }}</div>
      </div>

      <!-- 底部操作栏 -->
      <van-action-bar>
        <van-action-bar-icon icon="cart-o" text="购物车" :badge="cartBadge" @click="router.push('/cart')" />
        <van-action-bar-button
          type="warning"
          text="加入购物车"
          :disabled="!canBuy"
          @click="handleAdd(false)"
        />
        <van-action-bar-button
          type="danger"
          :text="canBuy ? '立即购买' : '已售出'"
          :disabled="!canBuy"
          @click="handleAdd(true)"
        />
      </van-action-bar>
    </template>

    <van-empty v-else description="图书不存在或已下架" image-size="70" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { addToCart, fetchBookDetail, fetchCart } from '../api/buyer'

const route = useRoute()
const router = useRouter()

const book = ref(null)
const loading = ref(true)
const imageBroken = ref(false)
const cartBadge = ref('')

const images = computed(() => (book.value && book.value.images) || [])

const canBuy = computed(() => book.value && book.value.saleStatus === 1 && book.value.stock > 0)

const conditionText = computed(() => {
  const map = { 5: '九五新', 4: '八五新', 3: '七成新', 2: '六成新', 1: '五成新' }
  return map[book.value?.conditionLevel] || '品相良好'
})

const tagList = computed(() => {
  const tags = book.value?.tags || ''
  return tags ? tags.split(',').filter(Boolean) : []
})

const placeholderStyle = computed(() => {
  const palette = [
    ['#5b8c6f', '#8fb89b'],
    ['#7a6ea8', '#a89cc9'],
    ['#b8794e', '#d9a06f'],
    ['#4d7ea8', '#7aa8c9'],
    ['#a85b6b', '#c98f9b'],
    ['#6b8f3d', '#9ab86a']
  ]
  const [from, to] = palette[Number(book.value?.id || 0) % palette.length]
  return { background: `linear-gradient(135deg, ${from}, ${to})` }
})

async function refreshBadge() {
  try {
    const cart = await fetchCart()
    cartBadge.value = cart.totalQuantity > 0 ? String(cart.totalQuantity) : ''
  } catch (e) {
    cartBadge.value = ''
  }
}

async function handleAdd(goCart) {
  try {
    await addToCart(book.value.id, 1)
    await refreshBadge()
    if (goCart) {
      router.push('/cart')
    } else {
      showToast('已加入购物车')
    }
  } catch (e) {
    // 库存不足等错误已由拦截器提示
  }
}

onMounted(async () => {
  try {
    book.value = await fetchBookDetail(route.params.id)
    refreshBadge()
  } catch (e) {
    book.value = null
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.swipe {
  width: 100%;
  height: 260px;
  background: #f2f3f5;
}

.swipe-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  background: #fff;
}

.price-card {
  margin-top: -14px;
  position: relative;
  z-index: 2;
}

.price-line {
  display: flex;
  align-items: center;
  gap: 6px;
}

.price.big {
  font-size: 22px;
}

.title {
  font-size: 17px;
  font-weight: 700;
  line-height: 1.45;
  margin-top: 8px;
}

.subtitle {
  font-size: 13px;
  color: var(--text-sub);
  margin-top: 3px;
}

.meta-line {
  font-size: 12px;
  color: var(--text-sub);
  margin-top: 6px;
}

.tag-line {
  margin-top: 8px;
}

.info-grid {
  display: flex;
}

.info-item {
  flex: 1;
  text-align: center;
}

.info-value {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-main);
}

.info-label {
  font-size: 11px;
  color: var(--text-sub);
  margin-top: 3px;
}

.kv {
  display: flex;
  font-size: 13px;
  padding: 4px 0;
}

.kv .k {
  width: 70px;
  color: var(--text-sub);
  flex-shrink: 0;
}

.kv .v {
  color: var(--text-main);
}

.paragraph {
  font-size: 13px;
  line-height: 1.75;
  color: #4e5969;
}

.paragraph.defect {
  color: #b8794e;
  background: #fdf6ef;
  border-radius: 8px;
  padding: 8px 10px;
}
</style>
