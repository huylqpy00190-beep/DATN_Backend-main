<template>
  <div class="inventory-container">
    <!-- FORCE RELOAD v4 - Added filter frame back -->
    <!-- Header -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">📦 Quản lý tồn kho</h1>
        <p class="page-subtitle">
          Quản lý số lượng tồn kho theo sản phẩm, màu sắc và kích thước
        </p>
      </div>
      <div class="header-actions">
        <button class="admin-btn admin-btn-ghost" @click="refreshData">
          <i class="bi bi-arrow-clockwise"></i>
          <span>Làm mới</span>
        </button>
      </div>
    </div>

    <!-- Filters -->
    <div class="filters-section">
      <div class="filter-group">
        <div class="search-box">
          <i class="search-icon bi bi-search"></i>
          <input
            type="text"
            v-model="searchQuery"
            placeholder="Tìm kiếm sản phẩm, màu, size..."
            class="search-input"
          />
        </div>
      </div>

      <div class="filter-group">
        <select v-model="selectedStatus" class="filter-select">
          <option value="all">Tất cả trạng thái</option>
          <option value="in-stock">Còn hàng</option>
          <option value="low-stock">Sắp hết</option>
          <option value="out-of-stock">Hết hàng</option>
        </select>
      </div>

      <div class="filter-group">
        <select v-model="selectedColor" class="filter-select">
          <option value="all">Tất cả màu</option>
          <option v-for="color in colors" :key="color.colorId" :value="color.colorId">
            {{ color.colorName }}
          </option>
        </select>
      </div>

      <div class="filter-group">
        <select v-model="selectedSize" class="filter-select">
          <option value="all">Tất cả size</option>
          <option v-for="size in sizes" :key="size.sizeId" :value="size.sizeId">
            {{ size.sizeName }}
          </option>
        </select>
      </div>

      <div class="filter-group">
        <button class="admin-btn admin-btn-ghost" @click="resetFilters">
          <i class="bi bi-x-circle"></i>
          <span>Xóa bộ lọc</span>
        </button>
      </div>
    </div>

    <!-- Stats Cards -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon in-stock">
          <i class="bi bi-check-circle-fill"></i>
        </div>
        <div class="stat-content">
          <p class="stat-label">Còn hàng</p>
          <h3 class="stat-value">
            {{ inventoryList.filter((i) => i.quantity > 10).length }}
          </h3>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon low-stock">
          <i class="bi bi-exclamation-triangle-fill"></i>
        </div>
        <div class="stat-content">
          <p class="stat-label">Sắp hết</p>
          <h3 class="stat-value">
            {{
              inventoryList.filter((i) => i.quantity > 0 && i.quantity <= 10).length
            }}
          </h3>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon out-of-stock">
          <i class="bi bi-x-circle-fill"></i>
        </div>
        <div class="stat-content">
          <p class="stat-label">Hết hàng</p>
          <h3 class="stat-value">
            {{ inventoryList.filter((i) => i.quantity === 0).length }}
          </h3>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon total">
          <i class="bi bi-boxes"></i>
        </div>
        <div class="stat-content">
          <p class="stat-label">Tổng sản phẩm</p>
          <h3 class="stat-value">{{ filteredInventory.length }}</h3>
        </div>
      </div>
    </div>

    <!-- Table -->
    <div class="table-container">
      <table class="inventory-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Sản phẩm</th>
            <th>Màu sắc</th>
            <th>Kích thước</th>
            <th>Số lượng</th>
            <th>Trạng thái</th>
            <th>Hành động</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="7" class="text-center loading-cell">
              <div class="spinner-border" role="status">
                <span class="visually-hidden">Đang tải...</span>
              </div>
            </td>
          </tr>
          <tr v-else-if="paginatedInventory.length === 0">
            <td colspan="7" class="text-center empty-cell">
              <i class="bi bi-inbox"></i>
              <p>Không có dữ liệu tồn kho</p>
            </td>
          </tr>
          <tr v-else v-for="item in paginatedInventory" :key="item.variantId">
            <td>
              <span class="id-badge">{{ item.variantId }}</span>
            </td>
            <td>
              <div class="product-info">
                <img
                  v-if="item.imageName"
                  :src="`http://localhost:8080/images/${item.imageName}`"
                  :alt="item.productName"
                  class="product-image"
                />
                <strong>{{ item.productName }}</strong>
              </div>
            </td>
            <td>
              <div class="color-display">
                <span class="color-badge" :style="{ backgroundColor: item.colorName }">
                  {{ item.colorName }}
                </span>
              </div>
            </td>
            <td>
              <span class="size-badge">{{ item.sizeName }}</span>
            </td>
            <td>
              <span class="quantity-value">{{ item.quantity }}</span>
            </td>
            <td>
              <span
                class="status-badge"
                :class="getStockStatus(item.quantity).class"
              >
                {{ getStockStatus(item.quantity).label }}
              </span>
            </td>
            <td>
              <div class="action-buttons">
                <button
                  class="btn-icon btn-success"
                  @click="updateStock(item, 1)"
                  title="Tăng 1"
                >
                  <i class="bi bi-plus-lg"></i>
                </button>
                <button
                  class="btn-icon btn-warning"
                  @click="updateStock(item, 10)"
                  title="Tăng 10"
                >
                  <i class="bi bi-plus-square-fill"></i>
                </button>
                <button
                  class="btn-icon btn-danger"
                  @click="updateStock(item, -1)"
                  title="Giảm 1"
                  :disabled="item.quantity === 0"
                >
                  <i class="bi bi-dash-lg"></i>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Pagination -->
    <div class="pagination-container" v-if="totalPages > 1">
      <button
        class="pagination-btn"
        @click="currentPage--"
        :disabled="currentPage === 1"
      >
        <i class="bi bi-chevron-left"></i>
        <span>Trước</span>
      </button>
      <div class="pagination-pages">
        <div
          v-for="page in totalPages"
          :key="page"
          class="pagination-page"
          :class="{ active: page === currentPage }"
          @click="currentPage = page"
        >
          {{ page }}
        </div>
      </div>
      <button
        class="pagination-btn"
        @click="currentPage++"
        :disabled="currentPage === totalPages"
      >
        <span>Sau</span>
        <i class="bi bi-chevron-right"></i>
      </button>
    </div>
  </div>
</template>

<script setup>
// Force reload - Updated action buttons gap to 16px - v5.0
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import iziToast from 'izitoast'
import 'izitoast/dist/css/iziToast.min.css'

const token = localStorage.getItem('token')
const inventoryList = ref([])
const loading = ref(false)
const searchQuery = ref('')
const currentPage = ref(1)
const itemsPerPage = 10

// Filters
const selectedStatus = ref('all')
const selectedColor = ref('all')
const selectedSize = ref('all')

// Colors and Sizes
const colors = ref([])
const sizes = ref([])

// Fetch inventory data
const fetchInventory = async () => {
  try {
    loading.value = true
    // Get all products first
    const productsResponse = await axios.get('http://localhost:8080/api/admin/productss', {
      headers: { Authorization: `Bearer ${token}` }
    })

    // For each product, get its variants
    const allVariants = []
    for (const product of productsResponse.data) {
      try {
        const variantsResponse = await axios.get(
          `http://localhost:8080/api/admin/products/${product.productId}/variants`,
          { headers: { Authorization: `Bearer ${token}` } }
        )
        // Add product name to each variant
        variantsResponse.data.forEach(variant => {
          allVariants.push({
            ...variant,
            productName: product.name
          })
        })
      } catch (error) {
        console.error(`Error fetching variants for product ${product.productId}:`, error)
      }
    }

    inventoryList.value = allVariants
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không thể tải dữ liệu tồn kho',
      position: 'topRight'
    })
  } finally {
    loading.value = false
  }
}

// Fetch colors
const fetchColors = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/admin/attributes/colors', {
      headers: { Authorization: `Bearer ${token}` }
    })
    colors.value = response.data.content || response.data
  } catch (error) {
    console.error('Error fetching colors:', error)
  }
}

// Fetch sizes
const fetchSizes = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/admin/attributes/sizes', {
      headers: { Authorization: `Bearer ${token}` }
    })
    sizes.value = response.data.content || response.data
  } catch (error) {
    console.error('Error fetching sizes:', error)
  }
}

// Filtered inventory
const filteredInventory = computed(() => {
  let result = inventoryList.value

  // Search filter
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(
      (item) =>
        item.productName?.toLowerCase().includes(query) ||
        item.colorName?.toLowerCase().includes(query) ||
        item.sizeName?.toLowerCase().includes(query)
    )
  }

  // Status filter
  if (selectedStatus.value !== 'all') {
    result = result.filter((item) => {
      if (selectedStatus.value === 'in-stock') return item.quantity > 10
      if (selectedStatus.value === 'low-stock')
        return item.quantity > 0 && item.quantity <= 10
      if (selectedStatus.value === 'out-of-stock') return item.quantity === 0
      return true
    })
  }

  // Color filter
  if (selectedColor.value !== 'all') {
    result = result.filter((item) => item.colorId === parseInt(selectedColor.value))
  }

  // Size filter
  if (selectedSize.value !== 'all') {
    result = result.filter((item) => item.sizeId === parseInt(selectedSize.value))
  }

  return result
})

// Paginated inventory
const paginatedInventory = computed(() => {
  const start = (currentPage.value - 1) * itemsPerPage
  const end = start + itemsPerPage
  return filteredInventory.value.slice(start, end)
})

const totalPages = computed(() =>
  Math.ceil(filteredInventory.value.length / itemsPerPage)
)

// Get stock status
const getStockStatus = (quantity) => {
  if (quantity === 0) return { label: 'Hết hàng', class: 'out-of-stock' }
  if (quantity <= 10) return { label: 'Sắp hết', class: 'low-stock' }
  return { label: 'Còn hàng', class: 'in-stock' }
}

// Update stock quantity
const updateStock = async (item, change) => {
  const newQuantity = item.quantity + change
  if (newQuantity < 0) {
    iziToast.warning({
      title: 'Cảnh báo',
      message: 'Số lượng không thể âm',
      position: 'topRight'
    })
    return
  }

  try {
    await axios.put(
      `http://localhost:8080/api/admin/variants/${item.variantId}`,
      { ...item, quantity: newQuantity },
      { headers: { Authorization: `Bearer ${token}` } }
    )
    item.quantity = newQuantity
    iziToast.success({
      title: 'Thành công',
      message: 'Cập nhật tồn kho thành công',
      position: 'topRight'
    })
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không thể cập nhật tồn kho',
      position: 'topRight'
    })
  }
}

// Reset filters
const resetFilters = () => {
  searchQuery.value = ''
  selectedStatus.value = 'all'
  selectedColor.value = 'all'
  selectedSize.value = 'all'
  currentPage.value = 1
}

// Refresh data
const refreshData = () => {
  fetchInventory()
  fetchColors()
  fetchSizes()
}

onMounted(() => {
  fetchInventory()
  fetchColors()
  fetchSizes()
})
</script>

<style scoped>
.inventory-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
  padding: 24px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.header-content h1 {
  font-size: 28px;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 8px 0;
}

.header-content p {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.admin-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 44px !important;
  padding: 0 18px !important;
  background: #FFFFFF;
  border: 1px solid #E2E8F0 !important;
  border-radius: 8px !important;
  color: #334155;
  font-size: 14px !important;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
  flex-shrink: 0;
}

.admin-btn:hover {
  background: #F8FAFC !important;
  border-color: #CBD5E1 !important;
}

.admin-btn-ghost {
  background: #FFFFFF !important;
}

.filters-section {
  position: -webkit-sticky !important;
  position: sticky !important;
  top: 0 !important;
  z-index: 100 !important;
  display: flex;
  flex-wrap: nowrap;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px 20px !important;
  background: #FFFFFF !important;
  border: none !important;
  border-radius: 0 !important;
  overflow: visible !important;
  box-shadow: none !important;
  outline: none !important;
}

/* Hide all scrollbars */
.filters-section::-webkit-scrollbar {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
}

.filters-section {
  -ms-overflow-style: none !important;
  scrollbar-width: none !important;
}

.filter-group {
  display: flex;
  flex-shrink: 0;
  margin-right: 0 !important;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
  border: none !important;
  background: transparent !important;
  border-radius: 0 !important;
  padding: 0 !important;
  margin-right: 16px !important;
  flex-shrink: 0;
}

.search-icon {
  position: absolute;
  left: 14px;
  color: #9ca3af;
  font-size: 16px;
  pointer-events: none;
}

.search-input {
  min-width: 220px !important;
  width: 220px !important;
  max-width: 220px !important;
  height: 44px !important;
  padding: 0 14px 0 42px !important;
  background: #FFFFFF !important;
  border: 1px solid #E5E7EB !important;
  border-radius: 12px !important;
  color: #0F172A !important;
  font-size: 14px !important;
  font-weight: 400 !important;
  transition: all 0.15s ease !important;
  flex-shrink: 0 !important;
  outline: none !important;
}

.search-input:hover {
  border-color: #D1D5DB !important;
}

.search-input:focus {
  border-color: #9CA3AF !important;
  box-shadow: 0 0 0 3px rgba(156, 163, 175, 0.1) !important;
  outline: none !important;
}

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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #ffffff;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #ffffff;
}

.stat-icon.in-stock {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.stat-icon.low-stock {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.stat-icon.out-of-stock {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
}

.stat-icon.total {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.stat-content {
  flex: 1;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
  margin: 0 0 4px 0;
  font-weight: 600;
  text-transform: uppercase;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #0f172a;
  margin: 0;
}

.table-container {
  background: #ffffff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 24px;
}

.inventory-table {
  width: 100%;
  border-collapse: collapse;
}

.inventory-table thead {
  background: #f9fafb;
  border-bottom: 2px solid #e5e7eb;
}

.inventory-table th {
  padding: 16px;
  text-align: left;
  font-size: 13px;
  font-weight: 700;
  color: #374151;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.inventory-table tbody tr {
  border-bottom: 1px solid #f3f4f6;
  transition: all 0.3s ease;
}

.inventory-table tbody tr:hover {
  background: #f9fafb;
}

.inventory-table td {
  padding: 16px;
  font-size: 14px;
  color: #1f2937;
}

.id-badge {
  display: inline-block;
  padding: 4px 10px;
  background: #f3f4f6;
  border-radius: 6px;
  font-weight: 600;
  font-size: 13px;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-image {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  object-fit: cover;
  border: 2px solid #e5e7eb;
}

.color-badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 6px;
  font-weight: 600;
  font-size: 12px;
  border: 2px solid #e5e7eb;
}

.size-badge {
  display: inline-block;
  padding: 6px 12px;
  background: #f3f4f6;
  border-radius: 6px;
  font-weight: 600;
  font-size: 13px;
  color: #374151;
}

.quantity-value {
  font-size: 18px;
  font-weight: 700;
  color: #0f172a;
}

.status-badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
}

.status-badge.in-stock {
  background: #d1fae5;
  color: #065f46;
}

.status-badge.low-stock {
  background: #fef3c7;
  color: #92400e;
}

.status-badge.out-of-stock {
  background: #fee2e2;
  color: #991b1b;
}

.action-buttons {
  display: flex;
  gap: 16px !important;
}

.btn-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 16px;
  color: #ffffff;
}

.btn-icon.btn-success {
  background: #10b981;
}

.btn-icon.btn-success:hover {
  background: #059669;
}

.btn-icon.btn-warning {
  background: #f59e0b;
}

.btn-icon.btn-warning:hover {
  background: #d97706;
}

.btn-icon.btn-danger {
  background: #ef4444;
}

.btn-icon.btn-danger:hover {
  background: #dc2626;
}

.btn-icon:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  padding: 20px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.pagination-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: #ffffff;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.pagination-btn:hover:not(:disabled) {
  background: #f9fafb;
  border-color: #0f172a;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-pages {
  display: flex;
  gap: 8px;
}

.pagination-page {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ffffff;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.pagination-page:hover {
  background: #f9fafb;
  border-color: #0f172a;
}

.pagination-page.active {
  background: #0f172a;
  color: #ffffff;
  border-color: #0f172a;
}

.loading-cell,
.empty-cell {
  padding: 60px 20px;
  text-align: center;
  color: #6b7280;
}

.empty-cell i {
  font-size: 48px;
  color: #d1d5db;
  margin-bottom: 12px;
}

.empty-cell p {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

@media (max-width: 1024px) {
  .filters-section {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 768px) {
  .filters-section {
    grid-template-columns: 1fr;
  }

  .page-header {
    flex-direction: column;
    gap: 16px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
