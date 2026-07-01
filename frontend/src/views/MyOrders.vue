<template>
  <div class="orders-page">
    <h2 class="page-title">🛒 我的订单</h2>

    <div class="tabs">
      <span class="tab-item" :class="{ active: role === 'buyer' }" @click="switchRole('buyer')">我买的</span>
      <span class="tab-item" :class="{ active: role === 'seller' }" @click="switchRole('seller')">我卖的</span>
    </div>

    <div class="filter-tabs">
      <span v-for="s in statuses" :key="s.value" class="filter-tab" :class="{ active: statusFilter === s.value }" @click="statusFilter = s.value; fetchOrders()">{{ s.label }}</span>
    </div>

    <div v-if="loading" class="loading-state"><p>加载中...</p></div>

    <div v-else-if="orders.length" class="order-list">
      <div v-for="o in orders" :key="o.id" class="order-card card" @click="$router.push(`/order/${o.id}`)">
        <div class="order-header">
          <span class="order-no">订单号: {{ o.orderNo }}</span>
          <span :class="'status-badge status-' + o.status">{{ getStatusLabel(o.status) }}</span>
        </div>
        <div class="order-body">
          <div class="thumb" :style="{ backgroundImage: o.productCoverImage ? `url(${o.productCoverImage})` : 'none', backgroundColor: o.productCoverImage ? '#f0f0f0' : '#e0e0e0', backgroundSize: 'cover', backgroundPosition: 'center' }">
            <span v-if="!o.productCoverImage" class="no-thumb">📷</span>
          </div>
          <div class="order-info">
            <h4>{{ o.productTitle || '已删除' }}</h4>
            <p class="order-counterparty">{{ role === 'buyer' ? '卖家' : '买家' }}: {{ counterpartyName(o) }}</p>
            <p v-if="o.bidAmount" class="order-bid">出价: {{ formatPrice(o.bidAmount) }}</p>
            <p class="order-time">{{ relativeTime(o.createdAt) }}</p>
          </div>
          <div class="order-amount">{{ formatPrice(o.amount) }}</div>
        </div>
        <div class="order-actions" @click.stop>
          <button v-if="o.status === 'pending' && role === 'seller'" class="btn btn-success btn-sm" @click="handleConfirm(o)">接受出价</button>
          <button v-if="o.status === 'pending' && role === 'seller'" class="btn btn-outline btn-sm" @click="handleCancel(o)">拒绝</button>
          <button v-if="o.status === 'confirmed' && role === 'buyer'" class="btn btn-primary btn-sm" @click="$router.push(`/order/${o.id}`)">查看详情</button>
          <button v-if="o.status === 'confirmed' && role === 'seller'" class="btn btn-outline btn-sm" @click="$router.push(`/order/${o.id}`)">等待交易</button>
          <button v-if="o.status === 'completed'" class="btn btn-outline btn-sm" @click="$router.push('/my-reviews')">去评价</button>
        </div>
      </div>
    </div>

    <div v-else-if="!loading" class="empty-state">
      <span class="icon">📭</span>
      <p>暂无相关订单</p>
    </div>

    <Pagination v-if="totalPages > 1" v-model="page" :total-pages="totalPages" @update:model-value="onPageChange" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMyOrders, confirmOrder, cancelOrder, OrderItem } from '@/api/order'
import { formatPrice, getStatusLabel, relativeTime } from '@/utils/format'
import Pagination from '@/components/Pagination.vue'

const role = ref('buyer')
const statusFilter = ref('')
const page = ref(1)
const pageSize = 10
const totalPages = ref(1)
const loading = ref(false)
const orders = ref<OrderItem[]>([])

const statuses = [
  { value: '', label: '全部' },
  { value: 'pending', label: '待确认' },
  { value: 'confirmed', label: '已确认' },
  { value: 'completed', label: '已完成' },
  { value: 'cancelled', label: '已取消' },
]

function switchRole(r: string) {
  role.value = r
  statusFilter.value = ''
  page.value = 1
  fetchOrders()
}

function counterpartyName(o: OrderItem) {
  return role.value === 'buyer' ? (o.sellerNickname || '未知') : (o.buyerNickname || '未知')
}

async function fetchOrders() {
  loading.value = true
  try {
    const result = await getMyOrders(page.value, pageSize, role.value, statusFilter.value || undefined)
    orders.value = result.list || []
    totalPages.value = result.pages || 1
  } catch (e) {
    console.error('获取订单列表失败', e)
    orders.value = []
  } finally {
    loading.value = false
  }
}

function onPageChange(newPage: number) {
  page.value = newPage
  fetchOrders()
}

async function handleConfirm(o: OrderItem) {
  if (!confirm('确认接受此出价？')) return
  try {
    await confirmOrder(o.id)
    fetchOrders()
  } catch (e: any) {
    alert(e.message || '操作失败')
  }
}

async function handleCancel(o: OrderItem) {
  if (!confirm('确认拒绝此出价？')) return
  try {
    await cancelOrder(o.id)
    fetchOrders()
  } catch (e: any) {
    alert(e.message || '操作失败')
  }
}

onMounted(() => { fetchOrders() })
</script>

<style scoped>
.page-title { font-size: 20px; margin-bottom: 16px; }
.tabs { display: flex; gap: 0; border-bottom: 2px solid var(--border-light); margin-bottom: 12px; }
.tab-item { padding: 10px 24px; cursor: pointer; color: var(--text-muted); border-bottom: 2px solid transparent; margin-bottom: -2px; transition: all var(--transition); }
.tab-item.active { color: var(--primary); border-bottom-color: var(--primary); font-weight: 500; }
.filter-tabs { display: flex; gap: 8px; margin-bottom: 20px; flex-wrap: wrap; }
.filter-tab { padding: 4px 12px; border-radius: 14px; cursor: pointer; font-size: 13px; background: var(--bg-main); transition: all var(--transition); }
.filter-tab:hover { color: var(--primary); }
.filter-tab.active { background: var(--primary); color: white; }
.order-card { margin-bottom: 12px; cursor: pointer; transition: all var(--transition); }
.order-card:hover { box-shadow: var(--shadow-hover); }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; padding-bottom: 12px; border-bottom: 1px solid var(--border-light); }
.order-no { font-size: 13px; color: var(--text-muted); }
.order-body { display: flex; align-items: center; gap: 14px; }
.thumb { width: 56px; height: 56px; border-radius: var(--radius-sm); flex-shrink: 0; display: flex; align-items: center; justify-content: center; }
.no-thumb { font-size: 20px; opacity: 0.4; }
.order-info { flex: 1; }
.order-info h4 { font-size: 15px; margin-bottom: 4px; }
.order-counterparty { font-size: 13px; color: var(--text-muted); }
.order-bid { font-size: 13px; color: var(--danger); font-weight: 500; }
.order-time { font-size: 12px; color: var(--text-muted); margin-top: 2px; }
.order-amount { font-size: 18px; font-weight: 700; color: var(--danger); }
.order-actions { display: flex; gap: 8px; margin-top: 12px; padding-top: 12px; border-top: 1px solid var(--border-light); justify-content: flex-end; }
.status-badge { font-size: 12px; padding: 2px 8px; border-radius: 10px; font-weight: 500; }
.status-pending { background: #fef3c7; color: #d97706; }
.status-confirmed { background: #dbeafe; color: #2563eb; }
.status-completed { background: #d1fae5; color: #059669; }
.status-cancelled { background: #fee2e2; color: #dc2626; }
</style>