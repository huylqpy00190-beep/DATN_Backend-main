<template>
  <AdminPageLayout
    title="Quản lý đơn hàng"
    description="Quản lý và theo dõi tất cả đơn hàng trong hệ thống"
    table-title="Danh sách đơn hàng"
    :columns="tableColumns"
    :data="filteredOrders"
    :loading="loading"
    :current-page="currentPage"
    :total-pages="totalPages"
    :total="orders.length"
    :page-size="pageSize"
    item-name="đơn hàng"
    @page-change="changePage"
    @refresh="fetchOrders(currentPage)"
  >
    <!-- Header Actions -->
    <template #header-actions>
      <button class="admin-btn admin-btn-ghost" @click="fetchOrders(currentPage)">
        <i class="bi bi-arrow-clockwise"></i>
        <span>Làm mới</span>
      </button>
    </template>

    <!-- Filters -->
    <template #filters>
      <select v-model="selectedStatuses" multiple size="1" class="filter-select" @change="applyStatusFilter">
        <option v-for="(status, index) in statusOptions" :key="index" :value="index">
          {{ status }}
        </option>
      </select>

      <Datepicker
        v-model="filters.startDate"
        format="yyyy-MM-dd"
        placeholder="Từ ngày"
        class="filter-select"
        @update:model-value="applyFilters"
      />

      <Datepicker
        v-model="filters.endDate"
        format="yyyy-MM-dd"
        placeholder="Đến ngày"
        class="filter-select"
        @update:model-value="applyFilters"
      />
    </template>

    <!-- Order ID Column -->
    <template #cell-orderId="{ row }">
      <span class="order-id-badge">#{{ row.orderId }}</span>
    </template>

    <!-- User Name Column -->
    <template #cell-userFullName="{ row }">
      {{ row.userFullName || 'Không xác định' }}
    </template>

    <!-- Order Date Column -->
    <template #cell-orderDate="{ row }">
      {{ formatDate(row.orderDate) }}
    </template>

    <!-- Phone Column -->
    <template #cell-phone="{ row }">
      {{ extractPhone(row.address) }}
    </template>

    <!-- Total Amount Column -->
    <template #cell-totalAmount="{ row }">
      <span class="amount-value">{{ formatPrice(row.totalAmount) }}</span>
    </template>

    <!-- Payment Method Column -->
    <template #cell-paymentMethod="{ row }">
      <span :class="['payment-badge', getPaymentClass(row.paymentMethod)]">
        {{ row.paymentMethod }}
      </span>
    </template>

    <!-- Status Column -->
    <template #cell-status="{ row }">
      <span :class="['status-badge', getStatusClass(row.status)]">
        {{ orderStatus(row.status) }}
      </span>
    </template>

    <!-- Actions Column -->
    <template #cell-actions="{ row }">
      <div class="action-group">
        <router-link
          :to="`/admin/order/${row.orderId}`"
          class="admin-btn admin-btn-sm admin-btn-info"
        >
          <i class="bi bi-eye-fill"></i>
          <span>Xem</span>
        </router-link>
        <button
          v-if="canCancelOrder(row)"
          class="admin-btn admin-btn-sm admin-btn-danger"
          @click="cancelOrder(row.orderId)"
        >
          <i class="bi bi-x-circle-fill"></i>
          <span>Hủy</span>
        </button>
      </div>
    </template>
  </AdminPageLayout>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { getAllOrders, getOrderById, updateOrder } from '@/api/admin/orderAPI'
import Datepicker from 'vue3-datepicker'
import Swal from 'sweetalert2'
import iziToast from 'izitoast'
import 'izitoast/dist/css/iziToast.min.css'
import AdminPageLayout from '@/components/admin/shared/AdminPageLayout.vue'

const token = localStorage.getItem('token') || ''

// Table columns
const tableColumns = [
  { key: 'orderId', label: 'Mã đơn hàng', width: '120px' },
  { key: 'userFullName', label: 'Tên người đặt', minWidth: '150px' },
  { key: 'orderDate', label: 'Ngày đặt hàng', width: '120px' },
  { key: 'phone', label: 'Số điện thoại', width: '120px' },
  { key: 'totalAmount', label: 'Tổng tiền', width: '130px' },
  { key: 'paymentMethod', label: 'Thanh toán', width: '120px' },
  { key: 'status', label: 'Trạng thái', width: '150px' },
  { key: 'actions', label: 'Hành động', width: '200px' }
]

// Status options
const statusOptions = [
  'Chờ xác nhận', // 0
  'Chờ lấy hàng', // 1
  'Chờ giao hàng', // 2
  'Đã giao', // 3
  'Yêu cầu trả hàng', // 4
  'Đã hủy', // 5
  'Trả hàng đã duyệt', // 6
  'Từ chối trả hàng' // 7
]

// State
const orders = ref([])
const loading = ref(false)
const totalPages = ref(0)
const currentPage = ref(0)
const pageSize = ref(8)

const selectedStatuses = ref([])

const filters = ref({
  status: [],
  startDate: null,
  endDate: null,
  userFullName: ''
})

// Apply status filter from multi-select
const applyStatusFilter = () => {
  filters.value.status = selectedStatuses.value
  applyFilters()
}

// Fetch orders
const fetchOrders = async (page = 0) => {
  loading.value = true
  try {
    const res = await getAllOrders(page, pageSize.value)
    orders.value = res.content
    totalPages.value = res.totalPages
    currentPage.value = res.currentPage || page
  } catch (err) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không thể tải danh sách đơn hàng',
      position: 'topRight'
    })
  } finally {
    loading.value = false
  }
}

// Change page
const changePage = (page) => {
  if (page >= 0 && page < totalPages.value) {
    fetchOrders(page)
  }
}

// Filtered orders
const filteredOrders = computed(() => {
  let result = [...orders.value]

  if (filters.value.status.length > 0) {
    result = result.filter((o) => filters.value.status.includes(o.status))
  }

  if (filters.value.startDate && filters.value.endDate) {
    const start = new Date(filters.value.startDate)
    const end = new Date(filters.value.endDate)
    end.setHours(23, 59, 59, 999)
    result = result.filter((o) => {
      const orderDate = new Date(o.orderDate)
      return orderDate >= start && orderDate <= end
    })
  }

  if (filters.value.userFullName.trim()) {
    const search = filters.value.userFullName.trim().toLowerCase()
    result = result.filter((o) => (o.userFullName || '').toLowerCase().includes(search))
  }

  // Sort by status ascending
  result.sort((a, b) => a.status - b.status)

  return result
})

// Apply filters
const applyFilters = () => {
  // Filters are applied via computed property
}

// Clear filters
const clearFilters = () => {
  selectedStatuses.value = []
  filters.value = {
    status: [],
    startDate: null,
    endDate: null,
    userFullName: ''
  }
}

// Watch filters
watch(
  filters,
  () => {
    currentPage.value = 0
    fetchOrders(0)
  },
  { deep: true }
)

// Extract phone
const extractPhone = (address) => {
  return address?.split(' - ')[0] || 'Không xác định'
}

// Format price
const formatPrice = (price) => {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND'
  }).format(price)
}

// Format date
const formatDate = (date) => {
  return new Date(date).toLocaleDateString('vi-VN')
}

// Order status
const orderStatus = (status) => {
  return statusOptions[status] || 'Không xác định'
}

// Get status class
const getStatusClass = (status) => {
  if (status === 0) return 'status-pending'
  if (status === 1 || status === 2) return 'status-processing'
  if (status === 3 || status === 6) return 'status-success'
  if (status === 4 || status === 5 || status === 7) return 'status-danger'
  return 'status-default'
}

// Get payment class
const getPaymentClass = (method) => {
  if (method === 'VNPAY') return 'payment-vnpay'
  if (method === 'COD') return 'payment-cod'
  return 'payment-default'
}

// Can cancel order
const canCancelOrder = (order) => {
  return (
    (order.status === 0 || order.status === 1) && order.paymentMethod !== 'VNPAY'
  )
}

// Cancel order
const cancelOrder = async (orderId) => {
  const result = await Swal.fire({
    title: 'Xác nhận hủy đơn',
    text: 'Đơn hàng sẽ bị hủy vĩnh viễn!',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonText: 'Hủy đơn',
    cancelButtonText: 'Không',
    confirmButtonColor: '#ef4444',
    cancelButtonColor: '#6b7280'
  })

  if (result.isConfirmed) {
    loading.value = true
    try {
      const order = await getOrderById(orderId)
      if (![0, 1].includes(order.status)) {
        iziToast.warning({
          title: 'Cảnh báo',
          message: 'Chỉ có thể hủy đơn hàng ở trạng thái "Chờ xác nhận" hoặc "Chờ lấy hàng"',
          position: 'topRight'
        })
        return
      }
      if (order.paymentMethod && order.paymentMethod.toUpperCase() === 'VNPAY') {
        iziToast.warning({
          title: 'Cảnh báo',
          message: 'Đơn hàng thanh toán qua VNPAY không thể tự hủy',
          position: 'topRight'
        })
        return
      }

      await updateOrder(orderId, { ...order, status: 5 })
      await fetchOrders(currentPage.value)
      iziToast.success({
        title: 'Thành công',
        message: 'Đơn hàng đã được hủy',
        position: 'topRight'
      })
    } catch (err) {
      iziToast.error({
        title: 'Lỗi',
        message: err.message || 'Lỗi khi hủy đơn hàng',
        position: 'topRight'
      })
    } finally {
      loading.value = false
    }
  }
}

onMounted(() => {
  if (!token) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Vui lòng đăng nhập tài khoản admin',
      position: 'topRight'
    })
  } else {
    fetchOrders(0)
  }
})
</script>

<style scoped>
/* Filters */
.filter-row {
  margin-bottom: 20px;
}

.filter-label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}

.status-checkboxes {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 12px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.status-checkbox {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-checkbox input[type='checkbox'] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #0f172a;
}

.checkbox-label {
  font-size: 14px;
  color: #475569;
  cursor: pointer;
  margin: 0;
}

.date-range-inputs {
  display: flex;
  align-items: center;
  gap: 12px;
  max-width: 600px;
}

.date-input {
  flex: 1;
}

.date-separator {
  color: #64748b;
  font-size: 14px;
  font-weight: 500;
}

.filter-actions {
  display: flex;
  gap: 12px;
}

.form-input {
  width: 100%;
  max-width: 400px;
  padding: 10px 14px;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  color: #0f172a;
  font-size: 14px;
  transition: all 0.15s ease;
}

.form-input:focus {
  outline: none;
  border-color: #94a3b8;
  box-shadow: 0 0 0 3px rgba(148, 163, 184, 0.1);
}

/* Custom Styles */
.order-id-badge {
  display: inline-block;
  padding: 6px 12px;
  background: #f1f5f9;
  border-radius: 6px;
  font-weight: 700;
  font-size: 13px;
  color: #0f172a;
  font-family: 'Courier New', monospace;
}

.amount-value {
  font-weight: 700;
  font-size: 14px;
  color: #059669;
}

.payment-badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
}

.payment-badge.payment-vnpay {
  background: #dbeafe;
  color: #1e40af;
}

.payment-badge.payment-cod {
  background: #fef3c7;
  color: #92400e;
}

.payment-badge.payment-default {
  background: #f1f5f9;
  color: #475569;
}

.status-badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
}

.status-badge.status-pending {
  background: #fef3c7;
  color: #92400e;
}

.status-badge.status-processing {
  background: #dbeafe;
  color: #1e40af;
}

.status-badge.status-success {
  background: #d1fae5;
  color: #065f46;
}

.status-badge.status-danger {
  background: #fee2e2;
  color: #991b1b;
}

.status-badge.status-default {
  background: #f1f5f9;
  color: #475569;
}

.action-group {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* Buttons */
.admin-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
  border: none;
  text-decoration: none;
}

.admin-btn-sm {
  padding: 6px 12px;
  font-size: 13px;
}

.admin-btn-ghost {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  color: #334155;
}

.admin-btn-ghost:hover {
  background: #f8fafc;
  border-color: #cbd5e1;
}

.admin-btn-info {
  background: #3b82f6;
  color: #ffffff;
}

.admin-btn-info:hover {
  background: #2563eb;
}

.admin-btn-danger {
  background: #ef4444;
  color: #ffffff;
}

.admin-btn-danger:hover {
  background: #dc2626;
}

/* Filter Select */
.filter-select {
  min-width: 180px !important;
  width: 180px !important;
  height: 44px !important;
  padding: 0 14px !important;
  background: #FFFFFF !important;
  border: 1px solid #E5E7EB !important;
  border-radius: 12px !important;
  color: #0F172A !important;
  font-size: 14px !important;
  font-weight: 400 !important;
  cursor: pointer !important;
  transition: all 0.15s ease !important;
  flex-shrink: 0 !important;
  outline: none !important;
  box-shadow: none !important;
}

.filter-select:hover {
  border-color: #D1D5DB !important;
}

.filter-select:focus {
  outline: none !important;
  border-color: #9CA3AF !important;
  box-shadow: 0 0 0 3px rgba(156, 163, 175, 0.1) !important;
}

input.filter-select[type="text"],
input.filter-select[type="date"] {
  appearance: textfield !important;
}

/* Datepicker override */
:deep(.v3dp__datepicker) {
  min-width: 180px !important;
  width: 180px !important;
}

:deep(.v3dp__input_wrapper input) {
  min-width: 180px !important;
  width: 180px !important;
  height: 44px !important;
  padding: 0 14px !important;
  background: #FFFFFF !important;
  border: 1px solid #E5E7EB !important;
  border-radius: 12px !important;
  color: #0F172A !important;
  font-size: 14px !important;
  font-weight: 400 !important;
  outline: none !important;
  box-shadow: none !important;
}

:deep(.v3dp__input_wrapper input:hover) {
  border-color: #D1D5DB !important;
}

:deep(.v3dp__input_wrapper input:focus) {
  border-color: #9CA3AF !important;
  box-shadow: 0 0 0 3px rgba(156, 163, 175, 0.1) !important;
}

@media (max-width: 768px) {
  .status-checkboxes {
    grid-template-columns: 1fr 1fr;
  }

  .date-range-inputs {
    flex-direction: column;
    align-items: stretch;
  }

  .action-group {
    flex-direction: column;
  }
}
</style>
