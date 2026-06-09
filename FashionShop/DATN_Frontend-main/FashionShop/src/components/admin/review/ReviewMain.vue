<template>
  <AdminPageLayout
    title="Quản lý Đánh giá sản phẩm"
    description="Quản lý và xem danh sách đánh giá từ khách hàng"
    table-title="Danh sách đánh giá"
    :columns="tableColumns"
    :data="paginatedReviews"
    :loading="loading"
    :current-page="currentPage - 1"
    :total-pages="totalPages"
    :total="filteredReviews.length"
    :page-size="pageSize"
    item-name="đánh giá"
    @page-change="changePage"
    @refresh="fetchReviews(0)"
  >
    <!-- Header Actions -->
    <template #header-actions>
      <button class="admin-btn admin-btn-ghost" @click="fetchReviews(0)">
        <i class="bi bi-arrow-clockwise"></i>
        <span>Làm mới</span>
      </button>
    </template>

    <!-- Filters -->
    <template #filters>
      <input
        type="date"
        v-model="filters.startDate"
        placeholder="Từ ngày"
        class="filter-select"
        @change="applyFilters"
      />

      <input
        type="date"
        v-model="filters.endDate"
        placeholder="Đến ngày"
        class="filter-select"
        @change="applyFilters"
      />

      <select v-model="filters.rating" class="filter-select" @change="applyFilters">
        <option value="">Tất cả sao</option>
        <option v-for="star in [1, 2, 3, 4, 5]" :key="star" :value="star">
          {{ star }} sao
        </option>
      </select>

      <button class="admin-btn admin-btn-ghost" @click="resetFilter">
        <i class="bi bi-x-circle"></i>
        Xóa lọc
      </button>
    </template>

    <!-- STT Column -->
    <template #cell-stt="{ index }">
      {{ (currentPage - 1) * pageSize + index + 1 }}
    </template>

    <!-- Product Name Column -->
    <template #cell-productName="{ row }">
      {{ row.productName || 'Không xác định' }}
    </template>

    <!-- User Name Column -->
    <template #cell-userFullName="{ row }">
      {{ row.userFullName || 'Không xác định' }}
    </template>

    <!-- Rating Column -->
    <template #cell-rating="{ row }">
      <span class="rating-stars">{{ displayStars(row.rating) }}</span>
    </template>

    <!-- Comment Column -->
    <template #cell-comment="{ row }">
      {{ truncateComment(row.comment) }}
    </template>

    <!-- Date Column -->
    <template #cell-reviewDate="{ row }">
      {{ formatDate(row.reviewDate) }}
    </template>

    <!-- Actions Column -->
    <template #cell-actions="{ row }">
      <button class="admin-btn admin-btn-primary admin-btn-sm" @click="viewReview(row.reviewId)">
        <i class="bi bi-eye-fill"></i>
        <span>Xem chi tiết</span>
      </button>
    </template>
  </AdminPageLayout>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getAllReviews } from '@/api/admin/reviewAPI'
import iziToast from 'izitoast'
import 'izitoast/dist/css/iziToast.min.css'
import AdminPageLayout from '@/components/admin/shared/AdminPageLayout.vue'

const emit = defineEmits(['view-review'])

// Table columns
const tableColumns = [
  { key: 'stt', label: 'STT', width: '80px' },
  { key: 'productName', label: 'Sản phẩm', minWidth: '200px' },
  { key: 'userFullName', label: 'Khách hàng', minWidth: '150px' },
  { key: 'rating', label: 'Đánh giá', width: '120px' },
  { key: 'comment', label: 'Nội dung', minWidth: '250px' },
  { key: 'reviewDate', label: 'Ngày', width: '120px' },
  { key: 'actions', label: 'Hành động', width: '180px' }
]

// State
const reviews = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(8)

const filters = ref({
  rating: '',
  startDate: '',
  endDate: '',
  searchType: 'userFullName',
  searchKeyword: ''
})

// Fetch reviews
const fetchReviews = async () => {
  loading.value = true
  try {
    reviews.value = await getAllReviews()
    applyFilters()
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: error.message.includes('Access denied')
        ? 'Bạn không có quyền truy cập'
        : 'Không thể tải danh sách đánh giá',
      position: 'topRight'
    })
  } finally {
    loading.value = false
  }
}

// Filtered reviews
const filteredReviews = computed(() => {
  let result = [...reviews.value]

  if (filters.value.rating) {
    result = result.filter((r) => r.rating === Number(filters.value.rating))
  }

  if (filters.value.startDate) {
    const start = new Date(filters.value.startDate)
    result = result.filter((r) => new Date(r.reviewDate) >= start)
  }

  if (filters.value.endDate) {
    const end = new Date(filters.value.endDate + 'T23:59:59')
    result = result.filter((r) => new Date(r.reviewDate) <= end)
  }

  if (filters.value.searchKeyword.trim()) {
    const search = filters.value.searchKeyword.trim().toLowerCase()
    if (filters.value.searchType === 'userFullName') {
      result = result.filter((r) => (r.userFullName || '').toLowerCase().includes(search))
    } else if (filters.value.searchType === 'productName') {
      result = result.filter((r) => (r.productName || '').toLowerCase().includes(search))
    }
  }

  return result
})

// Paginated reviews
const paginatedReviews = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredReviews.value.slice(start, end)
})

const totalPages = computed(() => Math.ceil(filteredReviews.value.length / pageSize.value))

// Apply filters
const applyFilters = () => {
  currentPage.value = 1
}

// Change page
const changePage = (page) => {
  if (page >= 0 && page < totalPages.value) {
    currentPage.value = page + 1
  }
}

// View review
const viewReview = (reviewId) => {
  emit('view-review', reviewId)
}

// Reset filters
const resetFilter = () => {
  filters.value = {
    rating: '',
    startDate: '',
    endDate: '',
    searchType: 'userFullName',
    searchKeyword: ''
  }
  currentPage.value = 1
  applyFilters()
}

// Format date
const formatDate = (date) => {
  return new Intl.DateTimeFormat('vi-VN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  }).format(new Date(date))
}

// Truncate comment
const truncateComment = (comment) => {
  return comment.length > 50 ? comment.slice(0, 47) + '...' : comment
}

// Display stars
const displayStars = (rating) => {
  return '★'.repeat(rating) + '☆'.repeat(5 - rating)
}

onMounted(() => {
  fetchReviews()
})
</script>

<style scoped>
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
}

.filter-select:hover {
  border-color: #D1D5DB !important;
}

.filter-select:focus {
  outline: none !important;
  border-color: #9CA3AF !important;
  box-shadow: 0 0 0 3px rgba(156, 163, 175, 0.1) !important;
}

input.filter-select[type="date"] {
  appearance: textfield !important;
}

.rating-stars {
  color: #ffc107;
  font-size: 18px;
  letter-spacing: 2px;
}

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

.date-range-inputs {
  display: flex;
  align-items: center;
  gap: 12px;
  max-width: 500px;
}

.date-separator {
  color: #64748B;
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

.form-input {
  width: 100%;
  padding: 10px 14px;
  background: #FFFFFF;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  color: #0F172A;
  font-size: 14px;
  transition: all 0.15s ease;
}

.form-input:focus {
  outline: none;
  border-color: #94A3B8;
  box-shadow: 0 0 0 3px rgba(148, 163, 184, 0.1);
}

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
  background: #FFFFFF;
  border: 1px solid #E2E8F0 !important;
  color: #334155;
}

.admin-btn-ghost:hover {
  background: #F8FAFC;
  border-color: #CBD5E1 !important;
}

.admin-btn-primary {
  background: #0F172A;
  color: #FFFFFF;
}

.admin-btn-primary:hover {
  background: #1E293B;
}

.admin-btn-sm {
  padding: 6px 12px;
  font-size: 13px;
}

@media (max-width: 768px) {
  .filter-row-grid {
    grid-template-columns: 1fr;
  }

  .date-range-inputs {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
