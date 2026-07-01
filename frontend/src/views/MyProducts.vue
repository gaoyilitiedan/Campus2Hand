<template>
  <div class="my-products">
    <div class="page-header">
      <h2>📋 我的商品</h2>
      <button class="btn btn-primary" @click="$router.push('/publish')">+ 发布商品</button>
    </div>
    <div class="tabs">
      <span
        v-for="tab in tabs"
        :key="tab.value"
        class="tab-item"
        :class="{ active: activeTab === tab.value }"
        @click="switchTab(tab.value)"
      >{{ tab.label }}</span>
    </div>

    <div v-if="loading" class="loading-state"><p>加载中...</p></div>

    <div v-else-if="products.length" class="product-list">
      <div v-for="p in products" :key="p.id" class="product-card card">
        <div class="card-main">
          <div class="thumb" v-if="p.coverImage">
            <img :src="p.coverImage" :alt="p.title" />
          </div>
          <div class="info">
            <h4>{{ p.title }}</h4>
            <p class="meta">{{ formatPrice(p.price) }} · {{ getCategoryLabel(p.category) }} · {{ getConditionLabel(p.condition) || p.condition }}</p>
            <p class="meta">浏览 {{ p.viewCount }} · 收藏 {{ p.favoriteCount }} · {{ relativeTime(p.createdAt) }}</p>
          </div>
        </div>
        <div class="card-actions">
          <StatusBadge :status="p.status" />
          <button v-if="['on_sale', 'pending_review'].includes(p.status)" class="btn btn-sm btn-outline" @click="editProduct(p.id)">编辑</button>
          <button v-if="p.status === 'on_sale'" class="btn btn-sm btn-warning" @click="delistProduct(p.id)">下架</button>
          <button v-if="p.status === 'on_sale'" class="btn btn-sm btn-success" @click="markSoldProduct(p.id)">标售出</button>
          <button v-if="p.status === 'delisted'" class="btn btn-sm btn-outline" @click="editProduct(p.id)">编辑</button>
        </div>
      </div>
    </div>

    <div v-else-if="!loading" class="empty-state">
      <span class="icon">📦</span>
      <p>{{ activeTab === 'on_sale' ? '还没有在售商品，快去发布吧' : '暂无' + tabLabel + '商品' }}</p>
      <button v-if="activeTab === 'on_sale'" class="btn btn-primary" @click="$router.push('/publish')">去发布一个吧~</button>
    </div>

    <Pagination v-if="totalPages > 1" v-model="page" :total-pages="totalPages" @update:model-value="fetchProducts" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { getMyProducts, delistProduct as delistApi, markSoldProduct as markSoldApi } from '@/api/product'
import { formatPrice, getCategoryLabel, getConditionLabel, relativeTime } from '@/utils/format'
import StatusBadge from '@/components/StatusBadge.vue'
import Pagination from '@/components/Pagination.vue'

const router = useRouter()
const activeTab = ref('on_sale')
const loading = ref(false)
const products = ref<any[]>([])
const page = ref(1)
const totalPages = ref(1)

const tabs = [
  { value: 'on_sale', label: '在售' },
  { value: 'pending_review', label: '审核中' },
  { value: 'sold', label: '已售出' },
  { value: 'delisted', label: '已下架' },
]

const tabLabel = computed(() => {
  const t = tabs.find(t => t.value === activeTab.value)
  return t ? t.label : ''
})

function switchTab(key: string) {
  activeTab.value = key
  page.value = 1
  fetchProducts()
}

async function fetchProducts() {
  loading.value = true
  try {
    const result = await getMyProducts(page.value, 20, activeTab.value)
    products.value = result.list || []
    totalPages.value = result.pages || 1
  } catch (e) {
    console.error('获取商品列表失败', e)
    products.value = []
  } finally {
    loading.value = false
  }
}

function editProduct(id: number) {
  router.push(`/publish?edit=${id}`)
}

async function delistProduct(id: number) {
  if (!confirm('确认下架此商品？')) return
  try {
    await delistApi(id)
    fetchProducts()
  } catch (e: any) { alert(e.message || '操作失败') }
}

async function markSoldProduct(id: number) {
  if (!confirm('确认将此商品标记为已售出？')) return
  try {
    await markSoldApi(id)
    fetchProducts()
  } catch (e: any) { alert(e.message || '操作失败') }
}

fetchProducts()
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h2 { font-size: 20px; }
.tabs { display: flex; gap: 16px; border-bottom: 2px solid var(--border-light); margin-bottom: 20px; }
.tab-item { padding: 10px 16px; cursor: pointer; color: var(--text-muted); border-bottom: 2px solid transparent; margin-bottom: -2px; transition: all var(--transition); font-size: 14px; }
.tab-item:hover { color: var(--primary); }
.tab-item.active { color: var(--primary); border-bottom-color: var(--primary); font-weight: 500; }
.product-list { display: flex; flex-direction: column; gap: 10px; }
.product-card { display: flex; align-items: center; justify-content: space-between; padding: 16px; gap: 12px; }
.card-main { display: flex; align-items: center; gap: 14px; flex: 1; min-width: 0; }
.thumb { width: 64px; height: 64px; border-radius: var(--radius-sm); overflow: hidden; flex-shrink: 0; background: var(--bg-main); }
.thumb img { width: 100%; height: 100%; object-fit: cover; }
.info { flex: 1; min-width: 0; }
.info h4 { margin: 0 0 4px; font-size: 15px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.meta { font-size: 12px; color: var(--text-muted); margin: 2px 0; }
.card-actions { display: flex; align-items: center; gap: 8px; flex-shrink: 0; }
</style>