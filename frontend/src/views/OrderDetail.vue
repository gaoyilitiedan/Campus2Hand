<template>
  <div v-if="order" class="order-detail-page">
    <div class="page-header">
      <button class="btn btn-outline btn-sm" @click="$router.back()">← 返回</button>
      <h2>订单详情</h2>
    </div>

    <div class="detail-grid">
      <div class="card order-summary">
        <h3>订单概要</h3>
        <div class="summary-row"><span>订单编号</span><span>{{ order.orderNo }}</span></div>
        <div class="summary-row"><span>商品</span><span>{{ order.productTitle }}</span></div>
        <div class="summary-row"><span>商品标价</span><span class="price">{{ formatPrice(order.amount) }}</span></div>
        <div v-if="order.bidAmount" class="summary-row"><span>我的出价</span><span class="price">{{ formatPrice(order.bidAmount) }}</span></div>
        <div v-if="order.bidMessage" class="summary-row"><span>出价留言</span><span class="bid-msg">"{{ order.bidMessage }}"</span></div>
        <div class="summary-row"><span>买家</span><span>{{ order.buyerNickname }}</span></div>
        <div class="summary-row"><span>卖家</span><span>{{ order.sellerNickname }}</span></div>
        <div class="summary-row"><span>状态</span><span :class="'status-badge status-' + order.status">{{ getStatusLabel(order.status) }}</span></div>
      </div>

      <div class="card timeline-card">
        <h3>状态时间线</h3>
        <div class="timeline">
          <div class="tl-item done">
            <div class="tl-dot"></div>
            <div class="tl-content"><strong>订单创建</strong><span>{{ formatTime(order.createdAt) }}</span></div>
          </div>
          <div v-if="order.status === 'confirmed' || order.status === 'completed'" class="tl-item done">
            <div class="tl-dot"></div>
            <div class="tl-content"><strong>卖家已确认</strong><span>等待双方完成交易</span></div>
          </div>
          <div v-if="order.status === 'completed'" class="tl-item done">
            <div class="tl-dot"></div>
            <div class="tl-content"><strong>已完成</strong><span>{{ order.completedAt ? formatTime(order.completedAt) : '' }}</span></div>
          </div>
          <div v-if="order.status === 'cancelled'" class="tl-item cancelled">
            <div class="tl-dot"></div>
            <div class="tl-content"><strong>已取消</strong><span>{{ order.cancelledAt ? formatTime(order.cancelledAt) : '' }}</span></div>
          </div>
          <div v-if="order.status === 'pending'" class="tl-item pending">
            <div class="tl-dot"></div>
            <div class="tl-content"><strong>等待卖家确认</strong><span>卖家正在查看你的出价</span></div>
          </div>
        </div>
      </div>
    </div>

    <div class="action-area card" v-if="showActions">
      <template v-if="order.status === 'pending' && isSeller">
        <button class="btn btn-success btn-lg" @click="showConfirmAccept = true">✅ 接受出价</button>
        <button class="btn btn-outline btn-lg" @click="showConfirmReject = true">❌ 拒绝出价</button>
      </template>
      <template v-if="order.status === 'pending' && isBuyer">
        <p class="waiting-text">⏳ 等待卖家确认你的出价...</p>
      </template>
      <template v-if="order.status === 'confirmed'">
        <button class="btn btn-success btn-lg" @click="showCompleteModal = true">✅ 确认交易完成</button>
      </template>
      <template v-if="order.status === 'completed'">
        <button class="btn btn-primary btn-lg" @click="$router.push('/my-reviews')">⭐ 去评价</button>
      </template>
    </div>

    <div v-if="showConfirmAccept" class="modal-overlay" @click.self="showConfirmAccept = false">
      <div class="modal-content">
        <h3 class="modal-title">确认接受出价</h3>
        <p>接受此出价后，双方应线下完成交易。</p>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="showConfirmAccept = false">取消</button>
          <button class="btn btn-success" @click="handleConfirm">确认接受</button>
        </div>
      </div>
    </div>

    <div v-if="showConfirmReject" class="modal-overlay" @click.self="showConfirmReject = false">
      <div class="modal-content">
        <h3 class="modal-title">拒绝出价</h3>
        <p>确认拒绝此出价？订单将被取消。</p>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="showConfirmReject = false">取消</button>
          <button class="btn btn-danger" @click="handleCancel">确认拒绝</button>
        </div>
      </div>
    </div>

    <div v-if="showCompleteModal" class="modal-overlay" @click.self="showCompleteModal = false">
      <div class="modal-content">
        <h3 class="modal-title">确认交易完成</h3>
        <p>确认交易已完成？确认后双方可互评。</p>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="showCompleteModal = false">取消</button>
          <button class="btn btn-success" @click="handleComplete">确认完成</button>
        </div>
      </div>
    </div>
  </div>

  <div v-else-if="loading" class="loading-state"><p>加载中...</p></div>
  <div v-else class="empty-state"><span class="icon">😕</span><p>订单不存在</p></div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, confirmOrder, completeOrder, cancelOrder, OrderItem } from '@/api/order'
import { formatPrice, getStatusLabel } from '@/utils/format'
import { authState } from '@/store/auth'

const route = useRoute()
const router = useRouter()
const order = ref<OrderItem | null>(null)
const loading = ref(true)

const showConfirmAccept = ref(false)
const showConfirmReject = ref(false)
const showCompleteModal = ref(false)

const isBuyer = computed(() => order.value?.buyerId === authState.user?.id)
const isSeller = computed(() => order.value?.sellerId === authState.user?.id)

const showActions = computed(() => {
  if (!order.value) return false
  return ['pending', 'confirmed'].includes(order.value.status)
})

function formatTime(t: string) { return new Date(t).toLocaleString('zh-CN') }

async function fetchOrder() {
  loading.value = true
  try {
    const id = Number(route.params.id)
    order.value = await getOrderDetail(id)
  } catch (e) {
    console.error('获取订单详情失败', e)
    order.value = null
  } finally {
    loading.value = false
  }
}

async function handleConfirm() {
  if (!order.value) return
  try {
    await confirmOrder(order.value.id)
    showConfirmAccept.value = false
    fetchOrder()
  } catch (e: any) {
    alert(e.message || '操作失败')
  }
}

async function handleCancel() {
  if (!order.value) return
  try {
    await cancelOrder(order.value.id)
    showConfirmReject.value = false
    fetchOrder()
  } catch (e: any) {
    alert(e.message || '操作失败')
  }
}

async function handleComplete() {
  if (!order.value) return
  try {
    await completeOrder(order.value.id)
    showCompleteModal.value = false
    fetchOrder()
  } catch (e: any) {
    alert(e.message || '操作失败')
  }
}

onMounted(() => { fetchOrder() })
</script>

<style scoped>
.page-header { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; }
.page-header h2 { font-size: 20px; }
.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 20px; }
.summary-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid var(--border-light); font-size: 14px; }
.summary-row:last-child { border-bottom: none; }
.price { color: var(--danger); font-weight: 700; font-size: 16px; }
.bid-msg { color: var(--text-secondary); font-style: italic; font-size: 13px; }
.timeline { padding: 8px 0; }
.tl-item { display: flex; gap: 12px; padding: 8px 0; position: relative; }
.tl-item:not(:last-child)::before { content: ''; position: absolute; left: 5px; top: 24px; bottom: -8px; width: 2px; background: var(--border); }
.tl-item.done .tl-dot { background: var(--success); }
.tl-item.cancelled .tl-dot { background: var(--danger); }
.tl-item.pending .tl-dot { background: var(--warning); animation: pulse 1.5s infinite; }
.tl-dot { width: 12px; height: 12px; border-radius: 50%; flex-shrink: 0; margin-top: 3px; }
@keyframes pulse { 0%, 100% { box-shadow: 0 0 0 0 rgba(250,173,20,0.4); } 50% { box-shadow: 0 0 0 8px rgba(250,173,20,0); } }
.tl-content { display: flex; flex-direction: column; gap: 2px; }
.tl-content strong { font-size: 14px; }
.tl-content span { font-size: 12px; color: var(--text-muted); }
.action-area { display: flex; gap: 12px; align-items: center; }
.waiting-text { font-size: 15px; color: var(--text-muted); }
.status-badge { font-size: 12px; padding: 2px 8px; border-radius: 10px; font-weight: 500; }
.status-pending { background: #fef3c7; color: #d97706; }
.status-confirmed { background: #dbeafe; color: #2563eb; }
.status-completed { background: #d1fae5; color: #059669; }
.status-cancelled { background: #fee2e2; color: #dc2626; }
@media (max-width: 768px) { .detail-grid { grid-template-columns: 1fr; } }
</style>