import request from './request'

export interface OrderItem {
  id: number
  orderNo: string
  buyerId: number
  sellerId: number
  productId: number
  amount: number
  bidAmount: number | null
  bidMessage: string | null
  status: string
  completedAt: string | null
  cancelledAt: string | null
  createdAt: string
  updatedAt: string
  productTitle?: string
  productCoverImage?: string
  buyerNickname?: string
  sellerNickname?: string
  counterpartyName?: string
}

export function createOrder(productId: number, bidAmount?: number, bidMessage?: string): Promise<OrderItem> {
  return request.post('/orders', { productId, bidAmount, bidMessage }).then(res => res.data)
}

export function getMyOrders(page: number, size: number, role?: string, status?: string): Promise<any> {
  return request.get('/orders/my', { params: { page, size, role, status } }).then(res => res.data)
}

export function getOrderDetail(id: number): Promise<OrderItem> {
  return request.get(`/orders/${id}`).then(res => res.data)
}

export function confirmOrder(id: number): Promise<void> {
  return request.post(`/orders/${id}/confirm`).then(res => res.data)
}

export function completeOrder(id: number): Promise<void> {
  return request.post(`/orders/${id}/complete`).then(res => res.data)
}

export function cancelOrder(id: number): Promise<void> {
  return request.post(`/orders/${id}/cancel`).then(res => res.data)
}

export function getProductBids(productId: number): Promise<OrderItem[]> {
  return request.get(`/products/${productId}/bids`).then(res => res.data)
}