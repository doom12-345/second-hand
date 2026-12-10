<template>
  <div class="page">
    <van-nav-bar title="搜索图书" left-arrow fixed placeholder @click-left="router.back()" />

    <div class="search-bar">
      <van-search
        v-model="keyword"
        shape="round"
        placeholder="搜书名 / 作者 / 标签"
        show-action
        autofocus
        @search="doSearch"
      >
        <template #action>
          <span class="search-btn" @click="doSearch">搜索</span>
        </template>
      </van-search>
    </div>

    <div class="filter-bar">
      <div class="sort-tabs">
        <span class="sort-item" :class="{ active: sort === 'new' }" @click="changeSort('new')">综合</span>
        <span class="sort-item" :class="{ active: sort === 'priceAsc' || sort === 'priceDesc' }" @click="togglePriceSort">
          价格 <van-icon :name="priceIcon" size="11" />
        </span>
        <span class="sort-item" :class="{ active: sort === 'hot' }" @click="changeSort('hot')">销量</span>
      </div>
    </div>

    <div class="price-chips">
      <span
        v-for="option in priceOptions"
        :key="option.label"
        class="chip"
        :class="{ active: priceLabel === option.label }"
        @click="selectPrice(option)"
      >{{ option.label }}</span>
    </div>

    <van-list
      v-model:loading="listLoading"
      :finished="finished"
      finished-text="没有更多了"
      :immediate-check="false"
      @load="loadMore"
    >
      <div class="book-list">
        <BookCard v-for="book in books" :key="book.id" :book="book" @click="goDetail(book.id)" />
        <van-empty v-if="!books.length && finished" description="没有找到相关图书" image-size="70" />
      </div>
    </van-list>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import BookCard from '../components/BookCard_张慧文.vue'
import { fetchBooks } from '../api/buyer'

const route = useRoute()
const router = useRouter()

const keyword = ref(String(route.query.keyword || ''))
const sort = ref(String(route.query.sort || 'new'))
const priceLabel = ref('全部')

const priceOptions = [
  { label: '全部', minPrice: null, maxPrice: null },
  { label: '20 元以下', minPrice: null, maxPrice: 20 },
  { label: '20-40 元', minPrice: 20, maxPrice: 40 },
  { label: '40 元以上', minPrice: 40, maxPrice: null }
]

const books = ref([])
const pageNo = ref(1)
const finished = ref(false)
const listLoading = ref(false)
const pageSize = 10

const priceIcon = computed(() => (sort.value === 'priceAsc' ? 'ascending' : 'descending'))

function goDetail(id) {
  router.push(`/book/${id}`)
}

function currentPriceOption() {
  return priceOptions.find((option) => option.label === priceLabel.value) || priceOptions[0]
}

function doSearch() {
  resetAndLoad()
}

function changeSort(value) {
  if (sort.value === value) return
  sort.value = value
  resetAndLoad()
}

function togglePriceSort() {
  sort.value = sort.value === 'priceAsc' ? 'priceDesc' : 'priceAsc'
  resetAndLoad()
}

function selectPrice(option) {
  if (priceLabel.value === option.label) return
  priceLabel.value = option.label
  resetAndLoad()
}

function resetAndLoad() {
  books.value = []
  pageNo.value = 1
  finished.value = false
  loadMore()
}

async function loadMore() {
  if (listLoading.value || finished.value) return
  listLoading.value = true
  try {
    const price = currentPriceOption()
    const page = await fetchBooks({
      pageNo: pageNo.value,
      pageSize,
      keyword: keyword.value.trim() || undefined,
      minPrice: price.minPrice,
      maxPrice: price.maxPrice,
      sort: sort.value
    })
    books.value = books.value.concat(page.records)
    finished.value = books.value.length >= page.total
    pageNo.value += 1
  } catch (e) {
    finished.value = true
  } finally {
    listLoading.value = false
  }
}

onMounted(() => {
  loadMore()
})
</script>

<style scoped>
.search-bar {
  background: #fff;
  padding: 0 4px;
}

.search-btn {
  color: var(--brand);
  font-size: 14px;
  font-weight: 600;
}

.filter-bar {
  background: #fff;
  padding: 0 12px 8px;
}

.sort-tabs {
  display: flex;
  gap: 22px;
  border-bottom: 1px solid #f2f3f5;
  padding: 8px 0;
}

.sort-item {
  font-size: 13px;
  color: var(--text-sub);
  display: flex;
  align-items: center;
  gap: 2px;
}

.sort-item.active {
  color: var(--brand);
  font-weight: 600;
}

.price-chips {
  display: flex;
  gap: 8px;
  padding: 10px 12px;
  overflow-x: auto;
  background: #fff;
  scrollbar-width: none;
}

.price-chips::-webkit-scrollbar {
  display: none;
}

.chip {
  flex-shrink: 0;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 12px;
  background: #f2f3f5;
  color: var(--text-main);
}

.chip.active {
  background: var(--brand-light);
  color: var(--brand);
  font-weight: 600;
}

.book-list {
  background: #fff;
  padding: 0 12px 12px;
  min-height: 200px;
}
</style>
