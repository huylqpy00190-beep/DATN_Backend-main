<template>
  <AdminPageLayout
    title="Quản lý đánh giá"
    description="Quản lý và kiểm duyệt đánh giá sản phẩm từ khách hàng."
    table-title="Danh sách đánh giá"
    :columns="tableColumns"
    :data="reviews"
    :loading="isLoading"
    :current-page="currentPage"
    :total-pages="totalPages"
    :total="totalItems"
    :show-search="false"
    :page-size="pageSize"
    item-name="đánh giá"
    @page-change="changePage"
    @refresh="fetchReviews(currentPage)"
  >
    <!-- Header Actions -->
    <template #header-actions>
      <button class="admin-btn admin-btn-ghost" @click="resetFilters">
        <i class="bi bi-arrow-clockwise"></i>
        <span>Làm mới</span>
      </button>
    </template>

    <!-- Filters -->
    <template #filters>
      <div class="date-filter">
        <label class="filter-label">Từ ngày</label>
        <input type="date" class="filter-select" v-model="filters.startDate" @change="fetchReviews(0)" />
      </div>
      <div class="date-filter">
        <label class="filter-label">Đến ngày</label>
        <input type="date" class="filter-select" v-model="filters.endDate" @change="fetchReviews(0)" />
      </div>
      <select class="filter-select" v-model="filters.searchType" @change="fetchReviews(0)">
        <option value="userFullName">Tên khách hàng</option>
        <option value="productName">Tên sản phẩm</option>
      </select>
      <input
        type="text"
        class="filter-input"
        v-model="filters.searchKeyword"
        :placeholder="filters.searchType === 'userFullName' ? 'Tìm khách hàng...' : 'Tìm sản phẩm...'"
        @input="debouncedSearch"
      />
      <select class="filter-select" v-model="filters.rating" @change="fetchReviews(0)">
        <option value="">Tất cả đánh giá</option>
        <option v-for="star in [5,4,3,2,1]" :key="star" :value="star">{{ star }} sao</option>
      </select>
    </template>

    <!-- STT -->
    <template #cell-stt="{ row }">
      {{ reviews.indexOf(row) + 1 + currentPage * pageSize }}
    </template>

    <!-- Product -->
    <template #cell-product="{ row }">
      <div class="product-cell">
        <img :src="row.productImage" :alt="row.productName" class="product-img" />
        <span class="product-name">{{ row.productName }}</span>
      </div>
    </template>

    <!-- Customer -->
    <template #cell-customer="{ row }">
      {{ row.userFullName }}
    </template>

    <!-- Rating -->
    <template #cell-rating="{ row }">
      <div class="rating-stars">
        <i v-for="n in 5" :key="n" :class="n <= row.rating ? 'bi bi-star-fill' : 'bi bi-star'" class="star-icon"></i>
      </div>
    </template>

    <!-- Content -->
    <template #cell-content="{ row }">
      <div class="review-content">{{ row.content || '--' }}</div>
    </template>

    <!-- Date -->
    <template #cell-date="{ row }">
      {{ formatDate(row.createdAt) }}
    </template>

    <!-- Actions -->
    <template #cell-actions="{ row }">
      <AdminActionButtons
        show-view
        :show-edit="false"
        show-delete
        view-title="Xem chi tiết"
        @view="viewReview(row)"
        @delete="deleteReview(row.reviewId)"
      />
    </template>

    <!-- Detail Modal -->
    <template #modals>
      <AdminModal
        v-model="showDetailModal"
        title="Chi tiết đánh giá"
        :show-footer="false"
        width="600px"
      >
        <div v-if="selectedReview" class="review-detail">
          <div class="detail-section">
            <div class="detail-row">
              <span class="detail-label">Sản phẩm:</span>
              <span class="detail-value">{{ selectedReview.productName }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">Khách hàng:</span>
              <span class="detail-value">{{ selectedReview.userFullName }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">Đánh giá:</span>
              <div class="rating-stars">
                <i v-for="n in 5" :key="n" :class="n <= selectedReview.rating ? 'bi bi-star-fill' : 'bi bi-star'" class="star-icon"></i>
                <span class="ml-2">({{ selectedReview.rating }}/5)</span>
              </div>
            </div>
            <div class="detail-row">
              <span class="detail-label">Ngày đánh giá:</span>
              <span class="detail-value">{{ formatDate(selectedReview.createdAt) }}</span>
            </div>
            <div class="detail-row full-width">
              <span class="detail-label">Nội dung:</span>
              <p class="detail-content">{{ selectedReview.content || 'Không có nội dung' }}</p>
            </div>
            <div v-if="selectedReview.images && selectedReview.images.length > 0" class="detail-row full-width">
              <span class="detail-label">Hình ảnh:</span>
              <div class="review-images">
                <img v-for="(img, idx) in selectedReview.images" :key="idx" :src="img" class="review-image" />
              </div>
            </div>
          </div>
        </div>
      </AdminModal>
    </template>
  </AdminPageLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import Swal from 'sweetalert2'
import iziToast from 'izitoast'
import 'izitoast/dist/css/iziToast.min.css'
import AdminPageLayout from '@/components/admin/shared/AdminPageLayout.vue'
import AdminActionButtons from '@/components/admin/shared/AdminActionButtons.vue'
import AdminModal from '@/components/admin/shared/AdminModal.vue'

const token = localStorage.getItem('token')

const tableColumns = [
  { key: 'stt', label: 'STT', width: '80px' },
  { key: 'product', label: 'Sản phẩm', minWidth: '200px' },
  { key: 'customer', label: 'Khách hàng', width: '150px' },
  { key: 'rating', label: 'Đánh giá', width: '140px' },
  { key: 'content', label: 'Nội dung', minWidth: '200px' },
  { key: 'date', label: 'Ngày', width: '140px' },
  { key: 'actions', label: 'Hành động', width: '220px' }
]

const reviews = ref([])
const isLoading = ref(false)
const currentPage = ref(0)
const totalPages = ref(0)
const totalItems = ref(0)
const pageSize = ref(10)

const filters = ref({
  searchType: 'userFullName',
  searchKeyword: '',
  rating: '',
  startDate: '',
  endDate: ''
})

const showDetailModal = ref(false)
const selectedReview = ref(null)

async function fetchReviews(page = 0) {
  isLoading.value = true
  try {
    const params = {
      page,
      size: pageSize.value,
      searchType: filters.value.searchType,
      searchKeyword: filters.value.searchKeyword || undefined,
      rating: filters.value.rating || undefined,
      startDate: filters.value.startDate || undefined,
      endDate: filters.value.endDate || undefined
    }

    const { data } = await axios.get('http://localhost:8080/api/admin/reviews', {
      params,
      headers: { Authorization: `Bearer ${token}` },
      withCredentials: true
    })

    reviews.value = data.content || []
    totalPages.value = data.totalPages || 0
    totalItems.value = data.totalElements || 0
    currentPage.value = data.number || 0
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không thể tải danh sách đánh giá',
      position: 'topRight'
    })
  } finally {
    isLoading.value = false
  }
}

let searchTimeout
function debouncedSearch() {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => fetchReviews(0), 400)
}

function changePage(page) {
  fetchReviews(page)
}

function resetFilters() {
  filters.value = {
    searchType: 'userFullName',
    searchKeyword: '',
    rating: '',
    startDate: '',
    endDate: ''
  }
  fetchReviews(0)
}

function formatDate(value) {
  if (!value) return '--'
  const date = new Date(value)
  return date.toLocaleDateString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  })
}

function viewReview(review) {
  selectedReview.value = review
  showDetailModal.value = true
}

async function deleteReview(id) {
  const result = await Swal.fire({
    title: 'Xác nhận xóa',
    text: 'Bạn có chắc chắn muốn xóa đánh giá này?',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonText: 'Xóa',
    cancelButtonText: 'Hủy',
    confirmButtonColor: '#ef4444',
    cancelButtonColor: '#6b7280'
  })

  if (result.isConfirmed) {
    try {
      await axios.delete(`http://localhost:8080/api/admin/reviews/${id}`, {
        headers: { Authorization: `Bearer ${token}` },
        withCredentials: true
      })

      iziToast.success({
        title: 'Thành công',
        message: 'Xóa đánh giá thành công',
        position: 'topRight'
      })

      await fetchReviews(currentPage.value)
    } catch (error) {
      iziToast.error({
        title: 'Lỗi',
        message: error.response?.data || 'Không thể xóa đánh giá',
        position: 'topRight'
      })
    }
  }
}

onMounted(() => {
  fetchReviews(0)
})
</script>

<style scoped>
.date-filter {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.filter-label {
  font-size: 12px;
  font-weight: 600;
  color: #64748B;
}

.filter-select, .filter-input {
  min-width: 180px;
  height: 44px;
  padding: 0 14px;
  background: #FFFFFF;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  color: #0F172A;
  font-size: 14px;
  cursor: pointer;
}

.filter-input {
  cursor: text;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-img {
  width: 48px;
  height: 48px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #E2E8F0;
}

.product-name {
  font-weight: 500;
}

.rating-stars {
  display: flex;
  gap: 4px;
  align-items: center;
}

.star-icon {
  color: #F59E0B;
  font-size: 14px;
}

.review-content {
  max-width: 300px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.review-detail {
  padding: 8px 0;
}

.detail-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-row {
  display: flex;
  gap: 12px;
}

.detail-row.full-width {
  flex-direction: column;
}

.detail-label {
  font-weight: 600;
  color: #334155;
  min-width: 120px;
}

.detail-value {
  color: #0F172A;
}

.detail-content {
  margin: 8px 0 0;
  padding: 12px;
  background: #F8FAFC;
  border-radius: 8px;
  color: #0F172A;
  line-height: 1.6;
}

.review-images {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 8px;
}

.review-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #E2E8F0;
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
  border: 1px solid #E2E8F0;
  color: #334155;
}

.admin-btn-ghost:hover {
  background: #F8FAFC;
  border-color: #CBD5E1;
}
</style>
