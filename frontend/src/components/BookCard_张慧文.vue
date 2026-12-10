<template>
  <div class="book-card" @click="$emit('click')">
    <!-- 封面：图片缺失时自动降级为渐变色块 + 书名，演示数据里没有真实图片也不会破版 -->
    <div class="cover-wrap">
      <img
        v-if="!imageBroken && book.coverUrl"
        class="cover"
        :src="book.coverUrl"
        :alt="book.title"
        @error="imageBroken = true"
      />
      <div v-else class="cover cover-placeholder" :style="placeholderStyle">
        {{ shortTitle }}
      </div>
    </div>

    <div class="info">
      <div class="title ellipsis-2">{{ book.title }}</div>
      <div class="author">{{ book.author || '佚名' }}</div>
      <div class="tags">
        <van-tag type="success" plain size="mini">{{ conditionText }}</van-tag>
        <span class="stock">库存 {{ book.stock }}</span>
      </div>
      <div class="price-row">
        <span class="price"><span class="price-symbol">¥</span>{{ priceText }}</span>
        <span v-if="book.originalPrice" class="price-original">¥{{ Number(book.originalPrice).toFixed(2) }}</span>
        <span v-if="book.soldCount > 0" class="sold">已售 {{ book.soldCount }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'

const props = defineProps({
  book: { type: Object, required: true }
})
defineEmits(['click'])

const imageBroken = ref(false)

const priceText = computed(() => Number(props.book.salePrice || 0).toFixed(2))

const shortTitle = computed(() => {
  const title = props.book.title || ''
  return title.length > 8 ? title.slice(0, 8) : title
})

/** 品相 1-5 转成中文描述，答辩时讲解"品相分级"可直接用 */
const conditionText = computed(() => {
  const map = { 5: '九五新', 4: '八五新', 3: '七成新', 2: '六成新', 1: '五成新' }
  return map[props.book.conditionLevel] || '品相良好'
})

/** 根据 id 固定取一个渐变，同一本书每次刷新颜色不变 */
const placeholderStyle = computed(() => {
  const palette = [
    ['#5b8c6f', '#8fb89b'],
    ['#7a6ea8', '#a89cc9'],
    ['#b8794e', '#d9a06f'],
    ['#4d7ea8', '#7aa8c9'],
    ['#a85b6b', '#c98f9b'],
    ['#6b8f3d', '#9ab86a']
  ]
  const index = Number(props.book.id || 0) % palette.length
  const [from, to] = palette[index]
  return { background: `linear-gradient(135deg, ${from}, ${to})` }
})
</script>

<style scoped>
.book-card {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f2f3f5;
  cursor: pointer;
}

.book-card:last-child {
  border-bottom: none;
}

.cover-wrap {
  width: 74px;
  height: 98px;
  flex-shrink: 0;
  border-radius: 6px;
  overflow: hidden;
  background: #f2f3f5;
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
}

.title {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.4;
  color: var(--text-main);
}

.author {
  font-size: 12px;
  color: var(--text-sub);
  margin-top: 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tags {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 5px;
}

.stock {
  font-size: 11px;
  color: var(--text-sub);
}

.price-row {
  margin-top: auto;
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.sold {
  margin-left: auto;
  font-size: 11px;
  color: var(--text-sub);
}
</style>
