<template>
  <AdminPageLayout
    title="Quản lý Khuyến mãi"
    description="Quản lý các chương trình khuyến mãi và giảm giá sản phẩm"
    table-title="Danh sách khuyến mãi"
    :columns="tableColumns"
    :data="promotions"
    :loading="false"
    :current-page="currentPage"
    :total-pages="totalPages"
    :total="promotions.length"
    :page-size="pageSize"
    item-name="khuyến mãi"
    @page-change="changePage"
    @refresh="fetchPromotions"
  >
    <!-- Header Actions -->
    <template #header-actions>
      <button class="admin-btn admin-btn-ghost" @click="fetchPromotions">
        <i class="bi bi-arrow-clockwise"></i>
        <span>Làm mới</span>
      </button>
      <button class="admin-btn admin-btn-primary" @click="openModal()">
        <i class="bi bi-plus-lg"></i>
        <span>Thêm khuyến mãi</span>
      </button>
    </template>

    <!-- Filters -->
    <template #filters>
      <input
        v-model="filters.discountMin"
        type="number"
        placeholder="% giảm từ"
        min="0"
        max="100"
        class="filter-select"
        @input="applyFilters"
      />

      <input
        v-model="filters.discountMax"
        type="number"
        placeholder="% giảm đến"
        min="0"
        max="100"
        class="filter-select"
        @input="applyFilters"
      />

      <select v-model="filters.status" class="filter-select" @change="applyFilters">
        <option value="">Tất cả trạng thái</option>
        <option :value="true">Đang hoạt động</option>
        <option :value="false">Ngừng hoạt động</option>
      </select>
    </template>

    <!-- STT Column -->
    <template #cell-stt="{ row }">
      {{ row.id }}
    </template>

    <!-- Code Column -->
    <template #cell-code="{ row }">
      <strong class="promo-code">{{ row.code }}</strong>
    </template>

    <!-- Description Column -->
    <template #cell-description="{ row }">
      {{ row.description }}
    </template>

    <!-- Discount Column -->
    <template #cell-discountAmount="{ row }">
      <span class="discount-badge">{{ row.discountAmount }}%</span>
    </template>

    <!-- Date Range Column -->
    <template #cell-dateRange="{ row }">
      <div class="date-range">
        <div>{{ formatDate(row.startDate) }}</div>
        <div class="date-separator">→</div>
        <div>{{ formatDate(row.endDate) }}</div>
      </div>
    </template>

    <!-- Status Column -->
    <template #cell-status="{ row }">
      <span
        :class="[
          'status-badge',
          isCurrentlyActive(row) ? 'status-active' : 'status-inactive'
        ]"
      >
        {{ isCurrentlyActive(row) ? 'Đang hoạt động' : 'Ngừng hoạt động' }}
      </span>
    </template>

    <!-- Actions Column -->
    <template #cell-actions="{ row }">
      <div class="action-group">
        <button class="admin-btn admin-btn-sm admin-btn-warning" @click="openModal(row.id)">
          <i class="bi bi-pencil-square"></i>
          <span>Sửa</span>
        </button>
        <button class="admin-btn admin-btn-sm admin-btn-danger" @click="deletePromotion(row.id)">
          <i class="bi bi-trash"></i>
          <span>Xóa</span>
        </button>
        <button
          class="admin-btn admin-btn-sm admin-btn-info"
          @click="goToPromotionProducts(row.id)"
        >
          <i class="bi bi-box-seam"></i>
          <span>Sản phẩm</span>
        </button>
      </div>
    </template>

    <!-- Modals -->
    <template #modals>
      <div v-if="showModal" class="modal-backdrop">
        <div class="modal-dialog modal-dialog-large">
          <div class="modal-content">
            <div class="modal-header">
              <h3>{{ isEdit ? 'Chỉnh sửa' : 'Thêm' }} khuyến mãi</h3>
              <button class="close-btn" @click="closeModal">
                <i class="bi bi-x-lg"></i>
              </button>
            </div>
            <form @submit.prevent="savePromotion">
              <div class="modal-body">
                <div class="form-grid">
                  <div class="form-group">
                    <label class="form-label">Mã khuyến mãi</label>
                    <input
                      v-model="form.code"
                      @input="clearError('code')"
                      class="form-input"
                      :class="{ 'is-invalid': errors.code }"
                    />
                    <span v-if="errors.code" class="error-text">{{ errors.code }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Phần trăm giảm (%)</label>
                    <input
                      v-model="form.discountAmount"
                      type="number"
                      @input="clearError('discountAmount')"
                      class="form-input"
                      :class="{ 'is-invalid': errors.discountAmount }"
                      min="0"
                      max="100"
                    />
                    <span v-if="errors.discountAmount" class="error-text">{{
                      errors.discountAmount
                    }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Ngày bắt đầu</label>
                    <input
                      v-model="form.startDate"
                      type="datetime-local"
                      @input="clearError('startDate')"
                      class="form-input"
                      :class="{ 'is-invalid': errors.startDate }"
                    />
                    <span v-if="errors.startDate" class="error-text">{{
                      errors.startDate
                    }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Ngày kết thúc</label>
                    <input
                      v-model="form.endDate"
                      type="datetime-local"
                      @input="clearError('endDate')"
                      class="form-input"
                      :class="{ 'is-invalid': errors.endDate }"
                    />
                    <span v-if="errors.endDate" class="error-text">{{ errors.endDate }}</span>
                  </div>

                  <div class="form-group form-group-full">
                    <label class="form-label">Tên chương trình</label>
                    <textarea
                      v-model="form.description"
                      class="form-input"
                      rows="3"
                      :class="{ 'is-invalid': errors.description }"
                    ></textarea>
                    <span v-if="errors.description" class="error-text">{{
                      errors.description
                    }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Trạng thái</label>
                    <select v-model="form.status" class="form-input">
                      <option :value="true">Đang hoạt động</option>
                      <option :value="false">Ngừng hoạt động</option>
                    </select>
                  </div>
                </div>
              </div>
              <div class="modal-footer">
                <button type="button" class="admin-btn admin-btn-ghost" @click="closeModal">
                  Hủy
                </button>
                <button type="submit" class="admin-btn admin-btn-primary">
                  {{ isEdit ? 'Cập nhật' : 'Thêm mới' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </template>
  </AdminPageLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import Swal from 'sweetalert2'
import iziToast from 'izitoast'
import 'izitoast/dist/css/iziToast.min.css'
import AdminPageLayout from '@/components/admin/shared/AdminPageLayout.vue'

const router = useRouter()
const token = localStorage.getItem('token')

// Table columns
const tableColumns = [
  { key: 'stt', label: 'STT', width: '80px' },
  { key: 'code', label: 'Mã', minWidth: '120px' },
  { key: 'description', label: 'Tên chương trình', minWidth: '250px' },
  { key: 'discountAmount', label: 'Giảm %', width: '100px' },
  { key: 'dateRange', label: 'Thời gian', minWidth: '200px' },
  { key: 'status', label: 'Trạng thái', width: '150px' },
  { key: 'actions', label: 'Hành động', width: '320px' }
]

// State
const promotions = ref([])
const currentPage = ref(0)
const pageSize = ref(8)
const totalPages = ref(0)

// Modal state
const showModal = ref(false)
const isEdit = ref(false)
const currentId = ref(null)

const form = ref({
  code: '',
  description: '',
  discountAmount: 0,
  startDate: '',
  endDate: '',
  status: true
})

const errors = ref({})

// Filters
const filters = ref({
  searchType: 'code',
  searchKeyword: '',
  status: '',
  discountMin: '',
  discountMax: ''
})

// Fetch promotions
const fetchPromotions = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/admin/promotions/paging`, {
      headers: { Authorization: `Bearer ${token}` },
      params: { page: currentPage.value, size: pageSize.value }
    })
    promotions.value = res.data.content
    totalPages.value = res.data.totalPages
  } catch (err) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không thể tải danh sách khuyến mãi',
      position: 'topRight'
    })
  }
}

// Apply filters
const applyFilters = async () => {
  currentPage.value = 0
  await fetchPromotions()

  let filtered = [...promotions.value]

  if (filters.value.searchKeyword) {
    if (filters.value.searchType === 'code') {
      filtered = filtered.filter((p) =>
        p.code.toLowerCase().includes(filters.value.searchKeyword.toLowerCase())
      )
    } else if (filters.value.searchType === 'description') {
      filtered = filtered.filter((p) =>
        p.description.toLowerCase().includes(filters.value.searchKeyword.toLowerCase())
      )
    }
  }

  if (filters.value.status !== '')
    filtered = filtered.filter((p) => p.status === JSON.parse(filters.value.status))

  if (filters.value.discountMin)
    filtered = filtered.filter((p) => p.discountAmount >= +filters.value.discountMin)

  if (filters.value.discountMax)
    filtered = filtered.filter((p) => p.discountAmount <= +filters.value.discountMax)

  promotions.value = filtered
}

// Clear filters
const clearFilters = async () => {
  filters.value = {
    searchType: 'code',
    searchKeyword: '',
    status: '',
    discountMin: '',
    discountMax: ''
  }
  await fetchPromotions()
}

// Change page
const changePage = (page) => {
  if (page >= 0 && page < totalPages.value) {
    currentPage.value = page
    fetchPromotions()
  }
}

// Check if currently active
const isCurrentlyActive = (promo) => {
  const now = new Date()
  return (
    promo.status === true &&
    new Date(promo.startDate) <= now &&
    new Date(promo.endDate) >= now
  )
}

// Convert to datetime-local format
const toDateTimeLocal = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toISOString().slice(0, 16)
}

// Open modal
const openModal = async (id = null) => {
  currentId.value = id
  isEdit.value = !!id
  errors.value = {}

  if (id) {
    try {
      const res = await axios.get(`http://localhost:8080/api/admin/promotions/${id}`, {
        headers: { Authorization: `Bearer ${token}` }
      })
      const promo = res.data
      form.value = {
        ...promo,
        startDate: toDateTimeLocal(promo.startDate),
        endDate: toDateTimeLocal(promo.endDate)
      }
    } catch (err) {
      iziToast.error({
        title: 'Lỗi',
        message: 'Không tìm thấy khuyến mãi',
        position: 'topRight'
      })
      return
    }
  } else {
    form.value = {
      code: '',
      description: '',
      discountAmount: 0,
      startDate: '',
      endDate: '',
      status: true
    }
  }
  showModal.value = true
}

// Close modal
const closeModal = () => {
  showModal.value = false
}

// Save promotion
const savePromotion = async () => {
  errors.value = {}

  if (form.value.startDate > form.value.endDate) {
    errors.value.startDate = 'Ngày bắt đầu phải trước ngày kết thúc'
    errors.value.endDate = 'Ngày kết thúc phải sau ngày bắt đầu'
    return
  }

  try {
    const config = {
      headers: { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' }
    }

    if (isEdit.value) {
      await axios.put(
        `http://localhost:8080/api/admin/promotions/${currentId.value}`,
        form.value,
        config
      )
      iziToast.success({
        title: 'Thành công',
        message: 'Cập nhật khuyến mãi thành công',
        position: 'topRight'
      })
    } else {
      await axios.post('http://localhost:8080/api/admin/promotions', form.value, config)
      iziToast.success({
        title: 'Thành công',
        message: 'Thêm khuyến mãi thành công',
        position: 'topRight'
      })
    }

    closeModal()
    await fetchPromotions()
  } catch (err) {
    const res = err.response?.data
    if (Array.isArray(res)) {
      res.forEach((msg) => {
        if (msg.includes('Mã')) errors.value.code = msg
        if (msg.includes('giảm')) errors.value.discountAmount = msg
        if (msg.includes('bắt đầu')) errors.value.startDate = msg
        if (msg.includes('kết thúc')) errors.value.endDate = msg
        if (msg.includes('Mô tả')) errors.value.description = msg
      })
    } else {
      iziToast.error({
        title: 'Lỗi',
        message: 'Lưu khuyến mãi thất bại',
        position: 'topRight'
      })
    }
  }
}

// Delete promotion
const deletePromotion = async (id) => {
  const result = await Swal.fire({
    title: 'Xác nhận xóa',
    text: 'Khuyến mãi sẽ bị xóa vĩnh viễn!',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonText: 'Xóa',
    cancelButtonText: 'Hủy',
    confirmButtonColor: '#ef4444',
    cancelButtonColor: '#6b7280'
  })

  if (result.isConfirmed) {
    try {
      await axios.delete(`http://localhost:8080/api/admin/promotions/${id}`, {
        headers: { Authorization: `Bearer ${token}` }
      })
      await fetchPromotions()
      iziToast.success({
        title: 'Thành công',
        message: 'Xóa khuyến mãi thành công',
        position: 'topRight'
      })
    } catch {
      iziToast.error({
        title: 'Lỗi',
        message: 'Xóa khuyến mãi thất bại',
        position: 'topRight'
      })
    }
  }
}

// Navigate to promotion products
const goToPromotionProducts = (id) => {
  router.push(`/admin/ProductPromotions/${id}`)
}

// Format date
const formatDate = (d) =>
  new Date(d).toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })

// Clear error
const clearError = (field) => {
  errors.value[field] = null
}

onMounted(fetchPromotions)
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

.range-inputs {
  display: flex;
  align-items: center;
  gap: 12px;
  max-width: 500px;
}

.range-separator {
  color: #64748b;
  font-size: 14px;
  font-weight: 500;
}

.filter-row-grid {
  display: grid;
  grid-template-columns: 1fr 2fr 1fr;
  gap: 16px;
  margin-bottom: 20px;
}

.filter-group {
  display: flex;
  flex-direction: column;
}

.filter-actions {
  display: flex;
  gap: 12px;
}

/* Custom Styles */
.promo-code {
  color: #0f172a;
  font-weight: 700;
  font-size: 14px;
  letter-spacing: 0.5px;
}

.discount-badge {
  display: inline-block;
  padding: 6px 12px;
  background: #fef3c7;
  color: #92400e;
  border-radius: 6px;
  font-weight: 700;
  font-size: 14px;
}

.date-range {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
  color: #64748b;
}

.date-range .date-separator {
  text-align: center;
  color: #94a3b8;
}

.status-badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
}

.status-badge.status-active {
  background: #d1fae5;
  color: #065f46;
}

.status-badge.status-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.action-group {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* Form Styles */
.form-input {
  width: 100%;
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

.form-input.is-invalid {
  border-color: #ef4444;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group-full {
  grid-column: 1 / -1;
}

.form-label {
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}

.error-text {
  display: block;
  margin-top: 6px;
  font-size: 13px;
  color: #ef4444;
}

/* Modal */
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  z-index: 9999;
  backdrop-filter: blur(2px);
}

.modal-dialog {
  width: 100%;
  max-width: 500px;
}

.modal-dialog-large {
  max-width: 800px;
}

.modal-content {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #e2e8f0;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #0f172a;
}

.close-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f1f5f9;
  border: none;
  border-radius: 6px;
  color: #64748b;
  cursor: pointer;
  transition: all 0.15s ease;
}

.close-btn:hover {
  background: #e2e8f0;
  color: #334155;
}

.modal-body {
  padding: 24px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #e2e8f0;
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
}

.admin-btn-sm {
  padding: 6px 12px;
  font-size: 13px;
}

.admin-btn-ghost {
  background: #ffffff;
  border: 1px solid #e2e8f0 !important;
  color: #334155;
}

.admin-btn-ghost:hover {
  background: #F8FAFC !important;
  border-color: #CBD5E1 !important;
}

.admin-btn-ghost:hover {
  background: #f8fafc;
  border-color: #cbd5e1;
}

.admin-btn-primary {
  background: #0f172a;
  color: #ffffff;
}

.admin-btn-primary:hover {
  background: #1e293b;
}

.admin-btn-warning {
  background: #fbbf24;
  color: #78350f;
}

.admin-btn-warning:hover {
  background: #f59e0b;
}

.admin-btn-danger {
  background: #ef4444;
  color: #ffffff;
}

.admin-btn-danger:hover {
  background: #dc2626;
}

.admin-btn-info {
  background: #3b82f6;
  color: #ffffff;
}

.admin-btn-info:hover {
  background: #2563eb;
}

/* Filter Select - No borders */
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

input.filter-select[type="number"] {
  appearance: textfield !important;
  -moz-appearance: textfield !important;
}

input.filter-select[type="number"]::-webkit-outer-spin-button,
input.filter-select[type="number"]::-webkit-inner-spin-button {
  -webkit-appearance: none !important;
  margin: 0 !important;
}

@media (max-width: 768px) {
  .filter-row-grid {
    grid-template-columns: 1fr;
  }

  .range-inputs {
    flex-direction: column;
    align-items: stretch;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .action-group {
    flex-direction: column;
  }
}
</style>
