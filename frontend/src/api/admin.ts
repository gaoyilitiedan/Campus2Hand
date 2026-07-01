import request from './request'

export interface UserItem {
  id: number
  studentId: string
  nickname: string
  email: string
  campus: string
  role: string
  status: string
  reputationScore: number
  createdAt: string
}

export interface ProductItem {
  id: number
  userId: number
  title: string
  price: number
  category: string
  condition?: string
  itemCondition?: string
  campus: string
  status: string
  bidCount: number
  currentBid: number | null
  viewCount: number
  createdAt: string
}

export interface ReviewItem {
  id: number
  orderId: number
  reviewerId: number
  targetId: number
  rating: number
  content: string
  tags: string | null
  reviewerNickname?: string
  createdAt: string
}

export interface PageResponse<T> {
  page: number
  size: number
  total: number
  pages: number
  list: T[]
}

export interface AuditRequest {
  action: 'approve' | 'reject'
  reason?: string
}

export function getUsers(page: number, size: number, keyword?: string, status?: string, signal?: AbortSignal): Promise<PageResponse<UserItem>> {
  return request.get('/admin/users', { params: { page, size, keyword, status }, signal }).then(res => res.data)
}

export function updateUserStatus(id: number, status: string): Promise<void> {
  return request.put(`/admin/users/${id}/lock`, null, { params: { status } }).then(res => res.data)
}

export function getPendingProducts(page: number, size: number, signal?: AbortSignal): Promise<PageResponse<ProductItem>> {
  return request.get('/admin/products/pending', { params: { page, size }, signal }).then(res => res.data)
}

export function auditProduct(id: number, data: AuditRequest): Promise<void> {
  return request.put(`/admin/products/${id}/audit`, data).then(res => res.data)
}

export function forceDeleteProduct(id: number): Promise<void> {
  return request.delete(`/admin/products/${id}`).then(res => res.data)
}

export function getReviews(page: number, size: number, targetId?: number, signal?: AbortSignal): Promise<PageResponse<ReviewItem>> {
  return request.get('/admin/reviews', { params: { page, size, targetId }, signal }).then(res => res.data)
}

export function deleteReview(id: number): Promise<void> {
  return request.delete(`/admin/reviews/${id}`).then(res => res.data)
}

export interface StatisticsResponse {
  totalUsers: number
  activeUsers: number
  totalProducts: number
  onSaleProducts: number
  totalOrders: number
  completedOrders: number
  pendingDisputes: number
  totalRevenue: number
}

export function getStatistics(signal?: AbortSignal): Promise<StatisticsResponse> {
  return request.get('/admin/statistics', { signal }).then(res => res.data)
}