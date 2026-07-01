<template>
  <div v-if="product" class="detail-page">
    <div class="detail-main">
      <div class="detail-gallery">
        <ImageCarousel :images="product.imageUrls" />
      </div>
      <div class="detail-info">
        <h1 class="detail-title">{{ product.title }}</h1>
        <p class="detail-price">{{ formatPrice(product.price) }}</p>
        <div v-if="product.bidCount" class="bid-summary">
          <span class="bid-count">🔥 {{ product.bidCount }}人出价</span>
          <span v-if="product.currentBid" class="bid-highest">最高出价: {{ formatPrice(product.currentBid) }}</span>
        </div>
        <div class="detail-tags">
          <span class="tag">{{ getConditionLabel(product.condition) }}</span>
          <span class="tag">{{ getCategoryLabel(product.category) }}</span>
          <span class="tag">{{ product.campus }}</span>
        </div>
        <div class="detail-desc">
          <h3>商品描述</h3>
          <p>{{ product.description }}</p>
        </div>
        <div class="seller-card card">
          <div class="seller-header">
            <div class="seller-avatar">{{ product.sellerNickname?.charAt(0) }}</div>
            <div class="seller-info">
              <h4>{{ product.sellerNickname }}</h4>
              <StarRating :rating="product.sellerReputationScore || 3" size="16px" />
            </div>
          </div>
          <div class="seller-stats">
            <div class="stat"><span class="stat-num">{{ product.totalSold || 0 }}</span><span class="stat-label">成交</span></div>
            <div class="stat"><span class="stat-num">{{ product.reviewCount || 0 }}</span><span class="stat-label">评价</span></div>
            <div class="stat"><span class="stat-num">{{ product.campus }}</span><span class="stat-label">校区</span></div>
          </div>
        </div>

        <div v-if="canBid" class="bid-form card">
          <h4>💰 我要出价</h4>
          <div v-if="product.currentBid" class="bid-hint">
            当前最高出价 {{ formatPrice(product.currentBid) }}，您的出价需高于此金额
          </div>
          <div class="bid-row">
            <div class="bid-amount-input">
              <span class="bid-prefix">¥</span>
              <input v-model.number="bidAmountYuan" type="number" min="0" step="0.01" placeholder="输入出价金额" class="bid-input" />
            </div>
            <button class="btn btn-danger btn-lg" @click="submitBid" :disabled="bidding || !bidAmountYuan">
              {{ bidding ? '出价中...' : '确认出价' }}
            </button>
          </div>
          <div class="bid-msg-row">
            <textarea v-model="bidMessage" placeholder="给卖家留言（选填）" rows="2" class="bid-msg"></textarea>
          </div>
        </div>

        <div v-if="!canBid && !isLoggedIn" class="not-available card">
          <p>🔒 请先<a href="/login" class="link">登录</a>后再出价</p>
        </div>

        <div v-if="!canBid && isLoggedIn && isOwner" class="not-available card">
          <p>📦 这是您的商品，不能给自己的商品出价</p>
        </div>

        <div v-if="!canBid && isLoggedIn && !isOwner && product?.status !== 'on_sale'" class="not-available card">
          <p>该商品暂不接受出价</p>
        </div>
      </div>
    </div>

    <div v-if="bids.length" class="bids-section card">
      <h3>📋 出价记录 ({{ bids.length }})</h3>
      <div class="bid-list">
        <div v-for="b in bids" :key="b.id" class="bid-item">
          <div class="bid-user">
            <span class="bid-avatar">{{ b.buyerNickname?.charAt(0) || '?' }}</span>
            <span class="bid-name">{{ b.buyerNickname }}</span>
          </div>
          <div class="bid-amount">{{ formatPrice(b.bidAmount ?? 0) }}</div>
          <div class="bid-status">
            <span :class="'status-badge status-' + b.status">{{ getStatusLabel(b.status) }}</span>
          </div>
          <div v-if="b.bidMessage" class="bid-msg-text">"{{ b.bidMessage }}"</div>
          <div class="bid-time">{{ relativeTime(b.createdAt) }}</div>
        </div>
      </div>
    </div>

    <div class="reviews-section card">
      <h3>卖家评价 ({{ sellerReviews.length }})</h3>
      <div v-if="sellerReviews.length" class="review-list">
        <div v-for="r in sellerReviews" :key="r.id" class="review-item">
          <div class="review-header">
            <div class="review-avatar">{{ r.reviewerNickname?.charAt(0) || '?' }}</div>
            <div class="review-meta">
              <span class="review-name">{{ r.reviewerNickname }}</span>
              <StarRating :rating="r.rating" size="12px" />
            </div>
            <span class="review-time">{{ relativeTime(r.createdAt) }}</span>
          </div>
          <p class="review-content">{{ r.content }}</p>
          <div v-if="r.tags?.length" class="review-tags">
            <span v-for="t in r.tags" :key="t" class="tag">{{ t }}</span>
          </div>
        </div>
      </div>
      <div v-else class="empty-state"><p>暂无评价</p></div>
    </div>
  </div>
  <div v-else-if="loading" class="loading-state"><p>加载中...</p></div>
  <div v-else class="empty-state"><span class="icon">😕</span><p>商品不存在或已下架</p></div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductDetail, ProductDetail } from '@/api/product'
import { createOrder, getProductBids, OrderItem } from '@/api/order'
import { formatPrice, getConditionLabel, getCategoryLabel, getStatusLabel, relativeTime } from '@/utils/format'
import { authState } from '@/store/auth'
import ImageCarousel from '@/components/ImageCarousel.vue'
import StarRating from '@/components/StarRating.vue'

const route = useRoute()
const router = useRouter()
const product = ref<ProductDetail | null>(null)
const loading = ref(true)
const bidding = ref(false)
const bidAmountYuan = ref<number | null>(null)
const bidMessage = ref('')
const bids = ref<OrderItem[]>([])
const sellerReviews = ref<any[]>([])

const isOwner = computed(() => {
  if (!product.value || !authState.user) return false
  return product.value.userId === authState.user.id
})

const isLoggedIn = computed(() => authState.isLoggedIn && authState.user != null)

const canBid = computed(() => {
  if (!product.value) return false
  if (!isLoggedIn.value) return false
  if (isOwner.value) return false
  return product.value.status === 'on_sale'
})

async function fetchProduct() {
  loading.value = true
  try {
    const id = Number(route.params.id)
    product.value = await getProductDetail(id)
    if (product.value && product.value.status === 'on_sale') {
      bids.value = await getProductBids(id)
    }
  } catch (e) {
    console.error('获取商品详情失败', e)
    product.value = null
  } finally {
    loading.value = false
  }
}

async function submitBid() {
  if (!product.value || !bidAmountYuan.value) return
  if (bidAmountYuan.value <= 0) {
    alert('出价金额必须大于0')
    return
  }
  const bidCents = Math.round(bidAmountYuan.value * 100)
  const priceYuan = product.value.price / 100
  if (bidAmountYuan.value > priceYuan * 10) {
    if (!confirm(`您的出价 ¥${bidAmountYuan.value} 远高于商品标价 ¥${priceYuan}，确认继续？`)) return
  }
  if (product.value.currentBid) {
    const currentBidYuan = product.value.currentBid / 100
    if (bidCents <= product.value.currentBid) {
      alert(`出价必须高于当前最高出价 ¥${currentBidYuan}`)
      return
    }
  }
  bidding.value = true
  try {
    const order = await createOrder(product.value.id, bidCents, bidMessage.value || undefined)
    router.push(`/order/${order.id}`)
  } catch (e: any) {
    alert(e.message || '出价失败')
  } finally {
    bidding.value = false
  }
}

onMounted(() => { fetchProduct() })
</script>

<style scoped>
.detail-page { max-width: 1200px; margin: 0 auto; }
.detail-main { display: flex; gap: 24px; margin-bottom: 24px; }
.detail-gallery { width: 480px; flex-shrink: 0; }
.detail-info { flex: 1; }
.detail-title { font-size: 22px; margin-bottom: 12px; line-height: 1.4; }
.detail-price { font-size: 28px; font-weight: 700; color: var(--danger); margin-bottom: 8px; }
.bid-summary { display: flex; gap: 16px; align-items: center; margin-bottom: 12px; font-size: 14px; }
.bid-count { color: #f59e0b; font-weight: 600; }
.bid-highest { color: var(--text-secondary); font-weight: 500; }
.detail-tags { display: flex; gap: 8px; margin-bottom: 16px; flex-wrap: wrap; }
.detail-desc { margin-bottom: 20px; }
.detail-desc h3 { font-size: 15px; margin-bottom: 8px; }
.detail-desc p { color: var(--text-secondary); line-height: 1.7; white-space: pre-wrap; }
.seller-card { margin-bottom: 20px; }
.seller-header { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.seller-avatar { width: 44px; height: 44px; border-radius: 50%; background: var(--primary-light); color: white; display: flex; align-items: center; justify-content: center; font-size: 18px; font-weight: 600; }
.seller-info h4 { font-size: 15px; }
.seller-stats { display: flex; gap: 24px; }
.stat { display: flex; flex-direction: column; align-items: center; }
.stat-num { font-size: 18px; font-weight: 600; color: var(--primary); }
.stat-label { font-size: 12px; color: var(--text-muted); }
.bid-form { margin-bottom: 20px; }
.bid-form h4 { margin-bottom: 12px; }
.bid-hint { font-size: 13px; color: #f59e0b; margin-bottom: 10px; padding: 8px 12px; background: #fffbeb; border-radius: var(--radius-sm); border: 1px solid #fde68a; }
.bid-row { display: flex; gap: 12px; align-items: stretch; margin-bottom: 10px; }
.bid-amount-input { flex: 1; display: flex; align-items: center; border: 2px solid var(--border); border-radius: var(--radius-sm); overflow: hidden; transition: border-color var(--transition); }
.bid-amount-input:focus-within { border-color: var(--primary); }
.bid-prefix { padding: 0 12px; font-size: 18px; font-weight: 600; color: var(--text-secondary); background: var(--bg-main); }
.bid-input { flex: 1; border: none; padding: 12px; font-size: 18px; font-weight: 600; outline: none; }
.bid-msg-row { margin-bottom: 0; }
.bid-msg { width: 100%; padding: 10px; border: 1px solid var(--border); border-radius: var(--radius-sm); font-size: 14px; resize: vertical; font-family: inherit; }
.not-available { text-align: center; padding: 20px; color: var(--text-muted); }
.not-available .link { color: var(--primary); font-weight: 500; text-decoration: underline; cursor: pointer; }
.bids-section { margin-bottom: 20px; }
.bids-section h3 { margin-bottom: 16px; }
.bid-item { display: flex; align-items: center; gap: 12px; padding: 12px 0; border-bottom: 1px solid var(--border-light); flex-wrap: wrap; }
.bid-item:last-child { border-bottom: none; }
.bid-user { display: flex; align-items: center; gap: 8px; min-width: 120px; }
.bid-avatar { width: 28px; height: 28px; border-radius: 50%; background: var(--bg-main); display: flex; align-items: center; justify-content: center; font-size: 12px; color: var(--text-muted); }
.bid-name { font-size: 13px; font-weight: 500; }
.bid-amount { font-size: 16px; font-weight: 700; color: var(--danger); min-width: 80px; }
.bid-msg-text { font-size: 12px; color: var(--text-muted); font-style: italic; max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.bid-time { font-size: 12px; color: var(--text-muted); margin-left: auto; }
.status-badge { font-size: 12px; padding: 2px 8px; border-radius: 10px; font-weight: 500; }
.status-pending { background: #fef3c7; color: #d97706; }
.status-confirmed { background: #dbeafe; color: #2563eb; }
.status-completed { background: #d1fae5; color: #059669; }
.status-cancelled { background: #fee2e2; color: #dc2626; }
.reviews-section { margin-top: 20px; }
.reviews-section h3 { margin-bottom: 16px; }
.review-item { padding: 14px 0; border-bottom: 1px solid var(--border-light); }
.review-header { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.review-avatar { width: 32px; height: 32px; border-radius: 50%; background: var(--bg-main); display: flex; align-items: center; justify-content: center; font-size: 13px; color: var(--text-muted); }
.review-meta { flex: 1; }
.review-name { font-size: 13px; font-weight: 500; margin-right: 6px; }
.review-time { font-size: 12px; color: var(--text-muted); }
.review-content { font-size: 14px; color: var(--text-secondary); line-height: 1.6; }
.review-tags { display: flex; gap: 6px; margin-top: 6px; flex-wrap: wrap; }
@media (max-width: 900px) { .detail-main { flex-direction: column; } .detail-gallery { width: 100%; } }
</style>