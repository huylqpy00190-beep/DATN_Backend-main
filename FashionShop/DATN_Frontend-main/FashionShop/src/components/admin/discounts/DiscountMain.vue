<template>
  <AdminPageLayout
    title="Quản lý Mã Giảm Giá"
    description="Quản lý các mã giảm giá và chương trình khuyến mãi"
    table-title="Danh sách mã giảm giá"
    :columns="tableColumns"
    :data="filteredDiscounts"
    :loading="false"
    :current-page="currentPage"
    :total-pages="totalPages"
    :total="discounts.length"
    :page-size="pageSize"
    item-name="mã giảm giá"
    @page-change="changePage"
    @refresh="fetchDiscounts(currentPage)"
  >
    <!-- Header Actions -->
    <template #header-actions>
      <button class="admin-btn admin-btn-ghost" @click="fetchDiscounts(currentPage)">
        <i class="bi bi-arrow-clockwise"></i>
        <span>Làm mới</span>
      </button>
      <button class="admin-btn admin-btn-primary" @click="openModal()">
        <i class="bi bi-plus-lg"></i>
        <span>Thêm mã giảm giá</span>
      </button>
    </template>

    <!-- Filters -->
    <template #filters>
      <input
        v-model.number="filters.percentMin"
        type="number"
        placeholder="% giảm từ"
        min="0"
        max="100"
        class="filter-select"
        @input="applyFilters"
      />

      <input
        v-model.number="filters.percentMax"
        type="number"
        placeholder="% giảm đến"
        min="0"
        max="100"
        class="filter-select"
        @input="applyFilters"
      />

      <select v-model="filters.status" class="filter-select" @change="applyFilters">
        <option value="">Tất cả trạng thái</option>
        <option value="active">Đang hoạt động</option>
        <option value="inactive">Ngừng hoạt động</option>
      </select>

      <button class="admin-btn admin-btn-ghost" @click="clearFilters">
        <i class="bi bi-x-circle"></i>
        Xóa lọc
      </button>
    </template>

    <!-- STT Column -->
    <template #cell-stt="{ row }">
      {{ row.discountId }}
    </template>

    <!-- Code Column -->
    <template #cell-discountCode="{ row }">
      <strong class="discount-code">{{ row.discountCode }}</strong>
    </template>

    <!-- Percent Column -->
    <template #cell-discountPercent="{ row }">
      <span class="percent-badge">{{ row.discountPercent }}%</span>
    </template>

    <!-- Min Order Column -->
    <template #cell-minOrderAmount="{ row }">
      {{ formatCurrency(row.minOrderAmount) }}
    </template>

    <!-- Max Discount Column -->
    <template #cell-maxDiscountAmount="{ row }">
      {{ formatCurrency(row.maxDiscountAmount) }}
    </template>

    <!-- Quantity Column -->
    <template #cell-quantityLimit="{ row }">
      <span :class="['quantity-badge', row.quantityLimit > 0 ? 'available' : 'empty']">
        {{ row.quantityLimit }}
      </span>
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
      <span :class="['status-badge', isActive(row) ? 'status-active' : 'status-inactive']">
        {{ isActive(row) ? 'Đang hoạt động' : 'Ngừng hoạt động' }}
      </span>
    </template>

    <!-- Actions Column -->
    <template #cell-actions="{ row }">
      <AdminActionButtons
        :show-view="false"
        show-edit
        show-delete
        @edit="openModal(row.discountId)"
        @delete="deleteDiscount(row.discountId)"
      />
    </template>

    <!-- Modals -->
    <template #modals>
      <div v-if="showModal" class="modal-backdrop">
        <div class="modal-dialog modal-dialog-large">
          <div class="modal-content">
            <div class="modal-header">
              <h3>{{ isEdit ? 'Chỉnh sửa' : 'Thêm' }} Mã Giảm Giá</h3>
              <button class="close-btn" @click="closeModal">
                <i class="bi bi-x-lg"></i>
              </button>
            </div>
            <form @submit.prevent="saveDiscount">
              <div class="modal-body">
                <div class="form-grid">
                  <div class="form-group">
                    <label class="form-label">Mã giảm giá</label>
                    <input
                      v-model="form.discountCode"
                      @input="clearError('discountCode')"
                      class="form-input"
                      :class="{ 'is-invalid': errors.discountCode }"
                    />
                    <span v-if="errors.discountCode" class="error-text">{{
                      errors.discountCode
                    }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Phần trăm giảm (%)</label>
                    <input
                      v-model="form.discountPercent"
                      type="number"
                      @input="clearError('discountPercent')"
                      class="form-input"
                      :class="{ 'is-invalid': errors.discountPercent }"
                      min="0"
                      max="100"
                    />
                    <span v-if="errors.discountPercent" class="error-text">{{
                      errors.discountPercent
                    }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Đơn hàng tối thiểu</label>
                    <input
                      v-model="form.minOrderAmount"
                      type="number"
                      @input="clearError('minOrderAmount')"
                      class="form-input"
                      :class="{ 'is-invalid': errors.minOrderAmount }"
                      min="0"
                    />
                    <span v-if="errors.minOrderAmount" class="error-text">{{
                      errors.minOrderAmount
                    }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Giảm tối đa</label>
                    <input
                      v-model="form.maxDiscountAmount"
                      type="number"
                      @input="clearError('maxDiscountAmount')"
                      class="form-input"
                      :class="{ 'is-invalid': errors.maxDiscountAmount }"
                      min="0"
                    />
                    <span v-if="errors.maxDiscountAmount" class="error-text">{{
                      errors.maxDiscountAmount
                    }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Số lượng giới hạn</label>
                    <input
                      v-model="form.quantityLimit"
                      type="number"
                      @input="clearError('quantityLimit')"
                      class="form-input"
                      :class="{ 'is-invalid': errors.quantityLimit }"
                      min="0"
                    />
                    <span v-if="errors.quantityLimit" class="error-text">{{
                      errors.quantityLimit
                    }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Trạng thái</label>
                    <select v-model="form.status" class="form-input">
                      <option :value="true">Đang hoạt động</option>
                      <option :value="false">Ngừng hoạt động</option>
                    </select>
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
import { ref, onMounted, computed, watch } from 'vue'
import axios from 'axios'
import Swal from 'sweetalert2'
import iziToast from 'izitoast'
import 'izitoast/dist/css/iziToast.min.css'
import AdminPageLayout from '@/components/admin/shared/AdminPageLayout.vue'
import AdminActionButtons from '@/components/admin/shared/AdminActionButtons.vue'

const token = localStorage.getItem('token') || ''

// Table columns
const tableColumns = [
  { key: 'stt', label: 'STT', width: '80px' },
  { key: 'discountCode', label: 'Mã', minWidth: '150px' },
  { key: 'discountPercent', label: 'Giảm (%)', width: '100px' },
  { key: 'minOrderAmount', label: 'Đơn tối thiểu', width: '150px' },
  { key: 'maxDiscountAmount', label: 'Giảm tối đa', width: '150px' },
  { key: 'quantityLimit', label: 'Số lượng', width: '100px' },
  { key: 'dateRange', label: 'Hiệu lực', minWidth: '200px' },
  { key: 'status', label: 'Trạng thái', width: '150px' },
  { key: 'actions', label: 'Hành động', width: '220px' }
]

// State
const discounts = ref([])
const currentPage = ref(0)
const pageSize = ref(8)
const totalPages = ref(0)

// Modal state
const showModal = ref(false)
const isEdit = ref(false)
const currentEditId = ref(null)

const form = ref({
  discountCode: '',
  discountPercent: null,
  minOrderAmount: null,
  maxDiscountAmount: null,
  quantityLimit: null,
  startDate: null,
  endDate: null,
  status: true
})

const errors = ref({})

// Filters
const filters = ref({
  code: '',
  percentMin: null,
  percentMax: null,
  status: ''
})

// Fetch discounts
const fetchDiscounts = async (page = 0) => {
  try {
    const res = await axios.get(
      `http://localhost:8080/api/admin/discount/paging?page=${page}&size=${pageSize.value}`,
      { headers: { Authorization: `Bearer ${token}` } }
    )
    discounts.value = res.data.content
    totalPages.value = res.data.totalPages
    currentPage.value = res.data.number
  } catch (err) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không thể tải mã giảm giá',
      position: 'topRight'
    })
  }
}

// Change page
const changePage = (page) => {
  if (page >= 0 && page < totalPages.value) {
    fetchDiscounts(page)
  }
}

// Check if discount is active
const isActive = (discount) => {
  const now = new Date()
  return (
    discount.status === true &&
    discount.quantityLimit > 0 &&
    new Date(discount.startDate) <= now &&
    new Date(discount.endDate) >= now
  )
}

// Filtered discounts
const filteredDiscounts = computed(() => {
  return discounts.value.filter((d) => {
    const matchCode = filters.value.code
      ? d.discountCode.toLowerCase().includes(filters.value.code.toLowerCase())
      : true

    const matchPercentMin =
      filters.value.percentMin !== null && filters.value.percentMin !== ''
        ? d.discountPercent >= Number(filters.value.percentMin)
        : true

    const matchPercentMax =
      filters.value.percentMax !== null && filters.value.percentMax !== ''
        ? d.discountPercent <= Number(filters.value.percentMax)
        : true

    const matchStatus =
      filters.value.status === 'active'
        ? isActive(d)
        : filters.value.status === 'inactive'
        ? !isActive(d)
        : true

    return matchCode && matchPercentMin && matchPercentMax && matchStatus
  })
})

// Apply filters
const applyFilters = () => {
  // Filters are applied via computed property
}

// Clear filters
const clearFilters = () => {
  filters.value = {
    code: '',
    percentMin: null,
    percentMax: null,
    status: ''
  }
}

// Watch filters for auto-refresh
watch(
  filters,
  () => {
    currentPage.value = 0
    fetchDiscounts(0)
  },
  { deep: true }
)

// Open modal
const openModal = async (id = null) => {
  currentEditId.value = id
  isEdit.value = !!id
  errors.value = {}

  if (id) {
    try {
      const res = await axios.get(
        `http://localhost:8080/api/admin/discount/findById/${id}`,
        { headers: { Authorization: `Bearer ${token}` } }
      )
      form.value = res.data
    } catch {
      iziToast.error({
        title: 'Lỗi',
        message: 'Không tìm thấy mã giảm giá',
        position: 'topRight'
      })
      return
    }
  } else {
    form.value = {
      discountCode: '',
      discountPercent: null,
      minOrderAmount: null,
      maxDiscountAmount: null,
      quantityLimit: null,
      startDate: null,
      endDate: null,
      status: true
    }
  }

  showModal.value = true
}

// Close modal
const closeModal = () => {
  showModal.value = false
}

// Save discount
const saveDiscount = async () => {
  errors.value = {}

  // Validate start date for new discount
  if (!isEdit.value) {
    const today = new Date().toISOString().split('T')[0]
    if (form.value.startDate && form.value.startDate < today) {
      errors.value.startDate = 'Ngày bắt đầu phải từ hôm nay trở đi'
      return
    }
  }

  try {
    const config = {
      headers: {
        Authorization: `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    }
    const payload = { ...form.value }

    if (isEdit.value) {
      await axios.put(
        `http://localhost:8080/api/admin/discount/update/${currentEditId.value}`,
        payload,
        config
      )
      iziToast.success({
        title: 'Thành công',
        message: 'Cập nhật mã giảm giá thành công',
        position: 'topRight'
      })
    } else {
      await axios.post(`http://localhost:8080/api/admin/discount/create`, payload, config)
      iziToast.success({
        title: 'Thành công',
        message: 'Thêm mã giảm giá thành công',
        position: 'topRight'
      })
    }

    closeModal()
    await fetchDiscounts(currentPage.value)
  } catch (err) {
    if (err.response && err.response.status === 400 && Array.isArray(err.response.data)) {
      err.response.data.forEach((e) => {
        const [field, msg] = e.split(': ')
        errors.value[field] = msg
      })
    } else {
      iziToast.error({
        title: 'Lỗi',
        message: 'Có lỗi xảy ra khi lưu',
        position: 'topRight'
      })
    }
  }
}

// Delete discount
const deleteDiscount = async (id) => {
  const result = await Swal.fire({
    title: 'Xác nhận xóa',
    text: 'Mã giảm giá sẽ bị xóa vĩnh viễn!',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonText: 'Xóa',
    cancelButtonText: 'Hủy',
    confirmButtonColor: '#ef4444',
    cancelButtonColor: '#6b7280'
  })

  if (result.isConfirmed) {
    try {
      await axios.delete(`http://localhost:8080/api/admin/discount/delete/${id}`, {
        headers: { Authorization: `Bearer ${token}` }
      })
      await fetchDiscounts(currentPage.value)
      iziToast.success({
        title: 'Thành công',
        message: 'Xóa mã giảm giá thành công',
        position: 'topRight'
      })
    } catch {
      iziToast.error({
        title: 'Lỗi',
        message: 'Xóa mã giảm giá thất bại',
        position: 'topRight'
      })
    }
  }
}

// Format currency
const formatCurrency = (value) =>
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value)

// Format date
const formatDate = (dateStr) =>
  new Date(dateStr).toLocaleString('vi-VN', {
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

onMounted(() => fetchDiscounts(0))
</script>

<style scoped>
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
  grid-template-columns: 2fr 1fr;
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
.discount-code {
  color: #0f172a;
  font-weight: 600;
  font-size: 14px;
}

.percent-badge {
  display: inline-block;
  padding: 6px 12px;
  background: #dbeafe;
  color: #1e40af;
  border-radius: 6px;
  font-weight: 700;
  font-size: 14px;
}

.quantity-badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 6px;
  font-weight: 700;
  font-size: 14px;
}

.quantity-badge.available {
  background: #d1fae5;
  color: #065f46;
}

.quantity-badge.empty {
  background: #fee2e2;
  color: #991b1b;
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

.admin-btn-ghost {
  background: #ffffff;
  border: 1px solid #e2e8f0 !important;
  color: #334155;
}

.admin-btn-ghost:hover {
  background: #ffffff;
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
}
</style>
