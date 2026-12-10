<template>
  <div class="page page-with-tabbar">
    <!-- 顶部：品牌横幅 + 搜索入口 -->
    <div class="banner">
      <div class="banner-title">校园二手书 · 低价好书</div>
      <div class="banner-sub">教材、考研、计算机，学长学姐的书还在</div>
      <van-search
        v-model="keyword"
        shape="round"
        placeholder="搜书名 / 作者 / 标签"
        readonly
        class="search-entry"
        @click-input="goSearch"
        @search="goSearch"
      />
    </div>

    <!-- 分类快捷入口 -->
    <div class="section-card">
      <div class="section-title">
        <span>图书分类</span>
        <span class="more" @click="router.push('/category')">全部分类 ›</span>
      </div>
      <van-grid :column-num="4" :border="false" clickable>
        <van-grid-item
          v-for="category in categories"
          :key="category.id"
          @click="goCategory(category.id)"
        >
          <div class="category-icon" :style="{ background: categoryColor(category.id) }">
            {{ category.name.slice(0, 1) }}
          </div>
          <div class="category-name">{{ category.name }}</div>
          <div class="category-count">{{ category.bookCount }} 本</div>
        </van-grid-item>
      </van-grid>
    </div>

    <!-- 热门榜单：后端 Redis 缓存 -->
    <div class="section-card">
      <div class="section-title">
        <span>热门榜单 <span class="hot-tip">Redis 缓存</span></span>
        <span class="more" @click="router.push('/search?sort=hot')">更多 ›</span>
      </div>
      <div v-if="hotBooks.length" class="hot-scroll">
        <div
          v-for="(book, index) in hotBooks"
          :key="book.id"
          class="hot-item"
          @click="goDetail(book.id)"
        >
          <div class="rank" :class="{ top: index < 3 }">{{ index + 1 }}</div>
          <div class="hot-cover-wrap">
            <img
              v-if="book.coverUrl && !brokenCovers[book.id]"
              :src="book.coverUrl"
              class="hot-cover"
              :alt="book.title"
              @error="markBroken(book.id)"
            />
            <div v-else class="hot-cover cover-placeholder" :style="placeholderStyle(book.id)">
              {{ book.title.slice(0, 4) }}
            </div>
          </div>
          <div class="hot-title ellipsis-2">{{ book.title }}</div>
          <div class="price"><span class="price-symbol">¥</span>{{ Number(book.salePrice).toFixed(2) }}</div>
        </div>
      </div>
      <van-empty v-else description="暂无热门图书" image-size="60" />
    </div>

    <!-- 最新上架 -->
    <div class="section-card">
      <div class="section-title">
        <span>最新上架</span>
        <span class="more" @click="router.push('/search')">全部 ›</span>
      </div>
      <van-loading v-if="loading" size="20" style="padding: 20px 0; text-align: center" />
      <template v-else>
        <BookCard
          v-for="book in latestBooks"
          :key="book.id"
          :book="book"
          @click="goDetail(book.id)"
        />
        <van-empty v-if="!latestBooks.length" description="还没有上架的图书" image-size="60" />
      </template>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import BookCard from '../components/BookCard_张慧文.vue'
import { fetchBooks, fetchCategories, fetchHotBooks } from '../api/buyer'

defineOptions({ name: 'HomePage' })

const router = useRouter()

const keyword = ref('')
const categories = ref([])
const hotBooks = ref([])
const latestBooks = ref([])
const loading = ref(true)
const brokenCovers = ref({})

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

function categoryColor(id) {
  const colors = ['#e8f5ee', '#eef1fb', '#fdf1e7', '#fbeef0', '#eef7e6', '#e8f4fb']
  return colors[Number(id) % colors.length]
}

function goSearch() {
  router.push('/search')
}

function goCategory(categoryId) {
  router.push({ path: '/category', query: { categoryId } })
}

function goDetail(id) {
  router.push(`/book/${id}`)
}

async function loadAll() {
  loading.value = true
  try {
    const [categoryList, hot, latest] = await Promise.all([
      fetchCategories(),
      fetchHotBooks(10),
      fetchBooks({ pageNo: 1, pageSize: 6, sort: 'new' })
    ])
    categories.value = categoryList.slice(0, 8)
    hotBooks.value = hot
    latestBooks.value = latest.records
  } catch (e) {
    showToast('数据加载失败，请确认后端已启动')
  } finally {
    loading.value = false
  }
}

onMounted(loadAll)
</script>

<style scoped>
.banner {
  background: linear-gradient(135deg, #2e7d5b, #4c9a74);
  padding: 18px 12px 8px;
  border-radius: 0 0 18px 18px;
  color: #fff;
}

.banner-title {
  font-size: 19px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.banner-sub {
  font-size: 12px;
  opacity: 0.85;
  margin-top: 4px;
}

.search-entry {
  margin-top: 10px;
  padding: 0;
  background: transparent;
}

.search-entry :deep(.van-search__content) {
  background: #fff;
}

.category-icon {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 17px;
  font-weight: 600;
  color: #2e7d5b;
}

.category-name {
  font-size: 12px;
  margin-top: 5px;
  color: var(--text-main);
}

.category-count {
  font-size: 10px;
  color: var(--text-sub);
  margin-top: 1px;
}

.hot-tip {
  font-size: 10px;
  font-weight: 400;
  color: #2e7d5b;
  background: var(--brand-light);
  border-radius: 8px;
  padding: 1px 6px;
  margin-left: 4px;
  vertical-align: middle;
}

.hot-scroll {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
}

.hot-scroll::-webkit-scrollbar {
  display: none;
}

.hot-item {
  width: 88px;
  flex-shrink: 0;
  position: relative;
}

.rank {
  position: absolute;
  top: 2px;
  left: 2px;
  z-index: 2;
  width: 18px;
  height: 18px;
  border-radius: 6px;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.rank.top {
  background: #e54d42;
}

.hot-cover-wrap {
  width: 88px;
  height: 116px;
  border-radius: 8px;
  overflow: hidden;
  background: #f2f3f5;
}

.hot-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.hot-title {
  font-size: 12px;
  line-height: 1.35;
  margin-top: 5px;
  height: 32px;
}

.hot-item .price {
  font-size: 13px;
}
</style>
