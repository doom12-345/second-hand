<template>
  <div class="page page-with-tabbar">
    <van-nav-bar title="分类浏览" fixed placeholder />

    <div class="category-layout">
      <!-- 左侧一级分类 -->
      <div class="side">
        <div
          v-for="category in categories"
          :key="category.id"
          class="side-item"
          :class="{ active: currentParentId === category.id }"
          @click="selectParent(category.id)"
        >
          <span>{{ category.name }}</span>
          <span class="side-count">{{ category.bookCount }}</span>
        </div>
      </div>

      <!-- 右侧：子分类 + 排序 + 图书列表 -->
      <div class="content">
        <div class="sub-chips">
          <span
            class="chip"
            :class="{ active: currentCategoryId === currentParentId }"
            @click="selectChild(currentParentId)"
          >全部</span>
          <span
            v-for="child in currentChildren"
            :key="child.id"
            class="chip"
            :class="{ active: currentCategoryId === child.id }"
            @click="selectChild(child.id)"
          >{{ child.name }}</span>
        </div>

        <div class="sort-bar">
          <span class="sort-item" :class="{ active: sort === 'new' }" @click="changeSort('new')">最新</span>
          <span class="sort-item" :class="{ active: sort === 'priceAsc' || sort === 'priceDesc' }" @click="togglePriceSort">
            价格 <van-icon :name="priceIcon" size="11" />
          </span>
          <span class="sort-item" :class="{ active: sort === 'hot' }" @click="changeSort('hot')">销量</span>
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
            <van-empty v-if="!books.length && finished" description="该分类下暂无在售图书" image-size="60" />
          </div>
        </van-list>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import BookCard from '../components/BookCard_张慧文.vue'
import { fetchBooks, fetchCategories } from '../api/buyer'

const route = useRoute()
const router = useRouter()

const categories = ref([])
const currentParentId = ref(null)
const currentCategoryId = ref(null)
const sort = ref('new')

const books = ref([])
const pageNo = ref(1)
const finished = ref(false)
const listLoading = ref(false)
const pageSize = 10

const currentChildren = computed(() => {
  const parent = categories.value.find((item) => item.id === currentParentId.value)
  return parent ? parent.children : []
})

const priceIcon = computed(() => (sort.value === 'priceAsc' ? 'ascending' : 'descending'))

function goDetail(id) {
  router.push(`/book/${id}`)
}

function selectParent(id) {
  if (currentParentId.value === id) return
  currentParentId.value = id
  currentCategoryId.value = id
  resetAndLoad()
}

function selectChild(id) {
  if (currentCategoryId.value === id) return
  currentCategoryId.value = id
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
    const page = await fetchBooks({
      pageNo: pageNo.value,
      pageSize,
      categoryId: currentCategoryId.value,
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

onMounted(async () => {
  try {
    categories.value = await fetchCategories()
    const queryCategoryId = Number(route.query.categoryId)
    const matchedParent = categories.value.find(
      (item) => item.id === queryCategoryId || item.children.some((child) => child.id === queryCategoryId)
    )
    currentParentId.value = matchedParent ? matchedParent.id : categories.value[0]?.id
    currentCategoryId.value = queryCategoryId || currentParentId.value
    loadMore()
  } catch (e) {
    // 错误提示已在 axios 拦截器统一处理
  }
})

/** 从首页点分类进来时，地址栏参数变化要重新定位 */
watch(
  () => route.query.categoryId,
  (value) => {
    if (!categories.value.length) return
    const target = Number(value)
    if (!target) return
    const matchedParent = categories.value.find(
      (item) => item.id === target || item.children.some((child) => child.id === target)
    )
    if (matchedParent) {
      currentParentId.value = matchedParent.id
      currentCategoryId.value = target
      resetAndLoad()
    }
  }
)
</script>

<style scoped>
.category-layout {
  display: flex;
  height: calc(100vh - 46px - 64px);
  background: #fff;
}

.side {
  width: 92px;
  background: #f6f7f9;
  overflow-y: auto;
  flex-shrink: 0;
}

.side-item {
  padding: 14px 8px;
  font-size: 13px;
  color: var(--text-main);
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
}

.side-item.active {
  background: #fff;
  color: var(--brand);
  font-weight: 600;
}

.side-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 18px;
  background: var(--brand);
  border-radius: 2px;
}

.side-count {
  font-size: 10px;
  color: var(--text-sub);
  font-weight: 400;
}

.content {
  flex: 1;
  overflow-y: auto;
  padding: 8px 12px;
}

.sub-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding-bottom: 6px;
}

.chip {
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

.sort-bar {
  display: flex;
  gap: 18px;
  padding: 8px 0;
  border-bottom: 1px solid #f2f3f5;
  position: sticky;
  top: 0;
  background: #fff;
  z-index: 2;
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

.book-list {
  min-height: 200px;
}
</style>
