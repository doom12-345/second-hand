<template>
  <div class="logistics">
    <van-nav-bar title="物流轨迹" left-arrow fixed placeholder @click-left="$router.back()" />

    <template v-if="logistics">
      <div class="head">
        <div class="company">{{ logistics.expressCompany }}</div>
        <div class="no">运单号：{{ logistics.trackingNo }} <span class="copy" @click="copy">复制</span></div>
        <van-tag type="primary" plain>{{ logistics.logisticsStatusName }}</van-tag>
      </div>

      <van-cell-group inset class="block">
        <van-cell title="收货人" :value="`${logistics.receiverName} ${logistics.receiverPhone}`" />
        <van-cell title="收货地址" :label="logistics.receiverAddress" />
        <van-cell v-if="logistics.shipTime" title="发货时间" :value="logistics.shipTime" />
        <van-cell v-if="logistics.receiveTime" title="签收时间" :value="logistics.receiveTime" />
      </van-cell-group>

      <van-cell-group inset class="block" title="物流轨迹">
        <div class="steps">
          <!-- 轨迹按时间倒序展示，最新的一条在最上面并高亮 -->
          <div v-for="(trace, index) in reversedTrace" :key="index" class="step" :class="{ active: index === 0 }">
            <div class="dot" />
            <div class="content">
              <div class="text">{{ trace.content }}</div>
              <div class="time">{{ trace.time }} · {{ trace.statusName }}</div>
            </div>
          </div>
        </div>
      </van-cell-group>
    </template>

    <van-empty v-else-if="loaded" description="订单还没有发货，暂无物流信息" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { showSuccessToast } from 'vant'
import { fetchLogistics } from '../api/order_徐诗灏'

/**
 * 物流轨迹页：数据来自 order_logistics.trace_detail（JSON 数组），
 * 后端已解析成数组返回，每条包含 time、status、statusName、content。
 */
const route = useRoute()
const orderId = Number(route.params.id)

const logistics = ref(null)
const loaded = ref(false)

const reversedTrace = computed(() => [...(logistics.value?.trace || [])].reverse())

async function load() {
  try {
    logistics.value = await fetchLogistics(orderId)
  } finally {
    loaded.value = true
  }
}

onMounted(load)

function copy() {
  const text = logistics.value.trackingNo
  if (navigator.clipboard) {
    navigator.clipboard.writeText(text)
  }
  showSuccessToast('已复制')
}
</script>

<style scoped>
.head {
  margin: 12px;
  padding: 16px;
  background: linear-gradient(135deg, #5b8c6f, #2e7d5b);
  color: #fff;
  border-radius: 8px;
}
.company { font-size: 18px; font-weight: 600; }
.no { margin: 6px 0 10px; font-size: 13px; }
.copy { margin-left: 8px; text-decoration: underline; }
.block { margin-top: 10px !important; }
.steps { padding: 16px; }
.step {
  position: relative;
  display: flex;
  padding-bottom: 22px;
  color: #86909c;
}
.step:last-child { padding-bottom: 0; }
.step::before {
  content: '';
  position: absolute;
  left: 5px;
  top: 14px;
  bottom: 0;
  width: 1px;
  background: #e5e6eb;
}
.step:last-child::before { display: none; }
.dot {
  width: 11px;
  height: 11px;
  margin-top: 4px;
  margin-right: 12px;
  border-radius: 50%;
  background: #c9cdd4;
}
.step.active { color: #1d2129; }
.step.active .dot { background: #2e7d5b; box-shadow: 0 0 0 4px rgba(46, 125, 91, 0.15); }
.text { font-size: 15px; }
.time { margin-top: 2px; font-size: 12px; }
</style>
