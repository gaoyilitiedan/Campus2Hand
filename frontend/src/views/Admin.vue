<template>
  <div class="admin-page">
    <h2 class="page-title">🛡️ 管理员控制台</h2>

    <div class="stats-row" v-if="stats">
      <div class="stat-card"><span class="stat-num">{{ stats.totalUsers }}</span><span class="stat-label">总用户</span></div>
      <div class="stat-card"><span class="stat-num">{{ stats.totalProducts }}</span><span class="stat-label">总商品</span></div>
      <div class="stat-card"><span class="stat-num">{{ stats.onSaleProducts }}</span><span class="stat-label">在售商品</span></div>
      <div class="stat-card"><span class="stat-num">{{ stats.totalOrders }}</span><span class="stat-label">总订单</span></div>
      <div class="stat-card"><span class="stat-num">{{ stats.completedOrders }}</span><span class="stat-label">已完成</span></div>
      <div class="stat-card"><span class="stat-num">{{ stats.pendingDisputes }}</span><span class="stat-label">待处理工单</span></div>
    </div>

    <div class="tabs">
      <span v-for="t in tabs" :key="t.key" class="tab-item" :class="{ active: activeTab === t.key }" @click="switchTab(t.key)">{{ t.label }}</span>
    </div>

    <!-- 待审核商品 -->
    <div v-if="activeTab === 'products'" class="tab-content">
      <div v-if="loading" class="loading-state"><p>加载中...</p></div>
      <div v-else-if="pendingProducts.length" class="list">
        <div v-for="p in pendingProducts" :key="p.id" class="list-item card">
          <div class="item-main">
            <h4>{{ p.title }}</h4>
            <p class="item-meta">{{ formatPrice(p.price) }} · {{ getCategoryLabel(p.category) }} · {{ getConditionLabel((p.condition || p.itemCondition) ?? '') || (p.condition || p.itemCondition) }}</p>
            <p class="item-meta">发布者ID: {{ p.userId }} · {{ relativeTime(p.createdAt) }}</p>
          </div>
          <div class="item-actions">
            <button class="btn btn-success btn-sm" @click="auditProduct(p.id, 'approve')">✅ 通过</button>
            <button class="btn btn-danger btn-sm" @click="showRejectModal(p)">❌ 驳回</button>
            <button class="btn btn-outline btn-sm" @click="deleteProduct(p.id)">🗑️ 删除</button>
          </div>
        </div>
      </div>
      <div v-else class="empty-state"><p>没有待审核的商品</p></div>
      <Pagination v-if="productPages > 1" v-model="productPage" :total-pages="productPages" @update:model-value="fetchPendingProducts" />
    </div>

    <!-- 评价管理 -->
    <div v-if="activeTab === 'reviews'" class="tab-content">
      <div v-if="loading" class="loading-state"><p>加载中...</p></div>
      <div v-else-if="reviews.length" class="list">
        <div v-for="r in reviews" :key="r.id" class="list-item card">
          <div class="item-main">
            <div class="review-header">
              <span class="review-rating">⭐ {{ r.rating }}</span>
              <span class="review-user">评价人ID: {{ r.reviewerId }}</span>
              <span class="review-target">被评人ID: {{ r.targetId }}</span>
            </div>
            <p class="review-content">{{ r.content }}</p>
            <p class="item-meta">{{ relativeTime(r.createdAt) }}</p>
          </div>
          <div class="item-actions">
            <button class="btn btn-danger btn-sm" @click="removeReview(r.id)">🗑️ 删除评价</button>
          </div>
        </div>
      </div>
      <div v-else class="empty-state"><p>暂无评价记录</p></div>
      <Pagination v-if="reviewPages > 1" v-model="reviewPage" :total-pages="reviewPages" @update:model-value="fetchReviews" />
    </div>

    <!-- 用户管理 -->
    <div v-if="activeTab === 'users'" class="tab-content">
      <div class="search-row">
        <input v-model="userKeyword" placeholder="搜索用户(学号/昵称)..." class="search-input" @input="debounceSearch" />
      </div>
      <div v-if="loading" class="loading-state"><p>加载中...</p></div>
      <div v-else-if="users.length" class="list">
        <div v-for="u in users" :key="u.id" class="list-item card">
          <div class="item-main">
            <h4>{{ u.nickname }} <span :class="'role-tag role-' + u.role">{{ u.role === 'admin' ? '管理员' : '用户' }}</span></h4>
            <p class="item-meta">学号: {{ u.studentId }} · 邮箱: {{ u.email }}</p>
            <p class="item-meta">校区: {{ u.campus }} · 信誉分: {{ u.reputationScore }}</p>
            <p class="item-meta">状态: <span :class="u.status === 'active' ? 'text-success' : 'text-danger'">{{ u.status === 'active' ? '正常' : u.status === 'locked' ? '已封禁' : u.status }}</span></p>
          </div>
          <div class="item-actions">
            <button v-if="u.status === 'active'" class="btn btn-warning btn-sm" @click="toggleUserLock(u)">🔒 封禁</button>
            <button v-if="u.status === 'locked'" class="btn btn-success btn-sm" @click="toggleUserLock(u)">🔓 解封</button>
          </div>
        </div>
      </div>
      <div v-else class="empty-state"><p>暂无匹配用户</p></div>
      <Pagination v-if="userPages > 1" v-model="userPage" :total-pages="userPages" @update:model-value="fetchUsers" />
    </div>

    <!-- 驳回弹窗 -->
    <div v-if="rejectTarget" class="modal-overlay" @click.self="rejectTarget = null">
      <div class="modal-content">
        <h3 class="modal-title">驳回商品</h3>
        <p>请输入驳回原因：</p>
        <textarea v-model="rejectReason" rows="3" class="modal-textarea" placeholder="驳回原因..."></textarea>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="rejectTarget = null">取消</button>
          <button class="btn btn-danger" @click="confirmReject" :disabled="!rejectReason">确认驳回</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getPendingProducts, auditProduct as auditProductApi, forceDeleteProduct, getReviews, deleteReview, getUsers, updateUserStatus, getStatistics, UserItem, ProductItem, ReviewItem, StatisticsResponse } from '@/api/admin'
import { formatPrice, getCategoryLabel, getConditionLabel, relativeTime } from '@/utils/format'
import { useAbortController } from '@/composables/useAbortController'
import Pagination from '@/components/Pagination.vue'

const { signal } = useAbortController()

const tabs = [
  { key: 'products', label: '📦 待审核商品' },
  { key: 'reviews', label: '💬 评价管理' },
  { key: 'users', label: '👥 用户管理' },
]

const activeTab = ref('products')
const loading = ref(false)
const stats = ref<StatisticsResponse | null>(null)

const pendingProducts = ref<ProductItem[]>([])
const productPage = ref(1)
const productPages = ref(1)

const reviews = ref<ReviewItem[]>([])
const reviewPage = ref(1)
const reviewPages = ref(1)

const users = ref<UserItem[]>([])
const userPage = ref(1)
const userPages = ref(1)
const userKeyword = ref('')

const rejectTarget = ref<ProductItem | null>(null)
const rejectReason = ref('')

let searchTimer: ReturnType<typeof setTimeout> | null = null

function switchTab(key: string) {
  activeTab.value = key
  if (key === 'products') fetchPendingProducts()
  else if (key === 'reviews') fetchReviews()
  else if (key === 'users') fetchUsers()
}

async function fetchStats() {
  try { stats.value = await getStatistics(signal.value) } catch (e) { /* ignore */ }
}

async function fetchPendingProducts() {
  loading.value = true
  try {
    const result = await getPendingProducts(productPage.value, 20, signal.value)
    pendingProducts.value = result.list
    productPages.value = result.pages
  } catch (e) { pendingProducts.value = [] } finally { loading.value = false }
}

async function fetchReviews() {
  loading.value = true
  try {
    const result = await getReviews(reviewPage.value, 20, undefined, signal.value)
    reviews.value = result.list
    reviewPages.value = result.pages
  } catch (e) { reviews.value = [] } finally { loading.value = false }
}

async function fetchUsers() {
  loading.value = true
  try {
    const result = await getUsers(userPage.value, 20, userKeyword.value || undefined, undefined, signal.value)
    users.value = result.list
    userPages.value = result.pages
  } catch (e) { users.value = [] } finally { loading.value = false }
}

function debounceSearch() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => { userPage.value = 1; fetchUsers() }, 300)
}

async function auditProduct(id: number, action: 'approve' | 'reject') {
  try {
    await auditProductApi(id, { action })
    fetchPendingProducts()
  } catch (e: any) { alert(e.message || '操作失败') }
}

function showRejectModal(p: ProductItem) {
  rejectTarget.value = p
  rejectReason.value = ''
}

async function confirmReject() {
  if (!rejectTarget.value || !rejectReason.value) return
  try {
    await auditProductApi(rejectTarget.value.id, { action: 'reject', reason: rejectReason.value })
    rejectTarget.value = null
    fetchPendingProducts()
  } catch (e: any) { alert(e.message || '操作失败') }
}

async function deleteProduct(id: number) {
  if (!confirm('确认永久删除此商品？')) return
  try {
    await forceDeleteProduct(id)
    fetchPendingProducts()
  } catch (e: any) { alert(e.message || '操作失败') }
}

async function removeReview(id: number) {
  if (!confirm('确认删除此评价？')) return
  try {
    await deleteReview(id)
    fetchReviews()
  } catch (e: any) { alert(e.message || '操作失败') }
}

async function toggleUserLock(u: UserItem) {
  const newStatus = u.status === 'active' ? 'locked' : 'active'
  const actionText = newStatus === 'locked' ? '封禁' : '解封'
  if (!confirm(`确认${actionText}用户 ${u.nickname}？`)) return
  try {
    await updateUserStatus(u.id, newStatus)
    fetchUsers()
  } catch (e: any) { alert(e.message || '操作失败') }
}

onMounted(() => {
  fetchStats()
  fetchPendingProducts()
})
</script>

<style scoped>
.admin-page { max-width: 1200px; margin: 0 auto; }
.page-title { font-size: 20px; margin-bottom: 16px; }
.stats-row { display: flex; gap: 12px; margin-bottom: 20px; flex-wrap: wrap; }
.stat-card { flex: 1; min-width: 140px; background: var(--bg-card); border-radius: var(--radius); padding: 16px; text-align: center; box-shadow: var(--shadow); }
.stat-num { display: block; font-size: 28px; font-weight: 700; color: var(--primary); }
.stat-label { font-size: 12px; color: var(--text-muted); margin-top: 4px; }
.tabs { display: flex; gap: 0; border-bottom: 2px solid var(--border-light); margin-bottom: 20px; }
.tab-item { padding: 10px 24px; cursor: pointer; color: var(--text-muted); border-bottom: 2px solid transparent; margin-bottom: -2px; transition: all var(--transition); }
.tab-item.active { color: var(--primary); border-bottom-color: var(--primary); font-weight: 500; }
.search-row { margin-bottom: 16px; }
.search-input { width: 100%; padding: 10px 14px; border: 1px solid var(--border); border-radius: var(--radius-sm); font-size: 14px; }
.list-item { display: flex; justify-content: space-between; align-items: center; padding: 16px; margin-bottom: 10px; }
.item-main { flex: 1; }
.item-main h4 { font-size: 15px; margin-bottom: 4px; }
.item-meta { font-size: 12px; color: var(--text-muted); margin-top: 2px; }
.item-actions { display: flex; gap: 8px; flex-shrink: 0; margin-left: 16px; }
.review-header { display: flex; gap: 12px; align-items: center; margin-bottom: 6px; }
.review-rating { font-weight: 600; color: #f59e0b; }
.review-user, .review-target { font-size: 12px; color: var(--text-muted); }
.review-content { font-size: 14px; color: var(--text-secondary); line-height: 1.5; margin-bottom: 4px; }
.role-tag { font-size: 11px; padding: 1px 6px; border-radius: 4px; margin-left: 8px; }
.role-admin { background: #fef3c7; color: #d97706; }
.role-user { background: #e0e7ff; color: #4f46e5; }
.text-success { color: var(--success); }
.text-danger { color: var(--danger); }
.modal-textarea { width: 100%; padding: 10px; border: 1px solid var(--border); border-radius: var(--radius-sm); font-size: 14px; resize: vertical; margin: 10px 0; }
</style>