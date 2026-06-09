<script setup>
// Force reload - Updated filters to 180x44px uniform style
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { getAllCategories } from '@/api/adminCategoryAPI'
import { addProduct, updateProduct, getProductById } from '@/api/adminProductAPI'
import {
  getTotalStockByProductId,
  getSystemProductStats
} from '@/api/admin/ProductStockAPI'
import iziToast from 'izitoast'
import 'izitoast/dist/css/iziToast.min.css'
import Editor from '@tinymce/tinymce-vue'
import AdminPageLayout from '@/components/admin/shared/AdminPageLayout.vue'

const errors = ref({})
const router = useRouter()
const products = ref([])
const token = localStorage.getItem('token')

const showModal = ref(false)
const isEditing = ref(false)
const currentProductId = ref(null)

const product = ref({
  name: '',
  description: '',
  status: true,
  categoryId: ''
})

const productImages = ref([null, null, null])
const imagePreviews = ref([null, null, null])

// Table columns
const tableColumns = [
  { key: 'stt', label: 'STT', width: '80px' },
  { key: 'image', label: 'Ảnh', width: '100px' },
  { key: 'name', label: 'Tên', minWidth: '200px' },
  { key: 'categoryName', label: 'Danh mục', width: '150px' },
  { key: 'variants', label: 'Biến thể', width: '100px' },
  { key: 'totalStock', label: 'Tồn kho', width: '100px' },
  { key: 'interactions', label: 'Tương tác', width: '150px' },
  { key: 'price', label: 'Giá từ', width: '130px' },
  { key: 'status', label: 'Trạng thái', width: '120px' },
  { key: 'dateCreated', label: 'Ngày tạo', width: '120px' },
  { key: 'actions', label: 'Hành động', width: '220px' }
]

// Filters
const filters = ref({
  searchType: 'product',
  keyword: '',
  minPrice: '',
  maxPrice: '',
  status: '',
  interactionSort: '',
  priceSort: ''
})

const categories = ref([])
const totalPages = ref(0)
const currentPage = ref(0)
const pageSize = ref(8)

const systemStats = ref({
  totalVariants: 0,
  totalStock: 0
})

// Reset filter
const resetFilter = () => {
  filters.value = {
    searchType: 'product',
    keyword: '',
    minPrice: '',
    maxPrice: '',
    status: '',
    interactionSort: '',
    priceSort: ''
  }
  iziToast.info({
    title: 'Thông báo',
    message: 'Đã xóa tất cả bộ lọc',
    position: 'topRight'
  })
}

// Apply filters
const applyFilters = () => {
  // Filters applied via computed property
}

// Fetch products
const fetchProducts = async (page = 0) => {
  try {
    const response = await axios.get(
      `http://localhost:8080/api/admin/products?page=${page}&size=${pageSize.value}`,
      {
        headers: { Authorization: `Bearer ${token}` }
      }
    )

    products.value = response.data.products
    totalPages.value = response.data.totalPages
    currentPage.value = response.data.currentPage

    // Fetch stock in parallel
    await Promise.all(
      products.value.map(async (p) => {
        try {
          const stockData = await getTotalStockByProductId(p.productId)
          p.totalStock = stockData.totalStock
        } catch {
          p.totalStock = 0
        }
      })
    )
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không thể tải danh sách sản phẩm',
      position: 'topRight'
    })
  }
}

// Filtered products
const filteredProducts = computed(() => {
  let list = [...products.value]

  if (filters.value.keyword.trim()) {
    const keyword = filters.value.keyword.trim().toLowerCase()

    if (filters.value.searchType === 'product') {
      list = list.filter((p) => (p.name || '').toLowerCase().includes(keyword))
    } else if (filters.value.searchType === 'category') {
      list = list.filter((p) => (p.categoryName || '').toLowerCase().includes(keyword))
    }
  }

  list = list.filter((p) => {
    const price = getMinPrice(p.variants)
    const minOk = !filters.value.minPrice || price >= Number(filters.value.minPrice)
    const maxOk = !filters.value.maxPrice || price <= Number(filters.value.maxPrice)
    return minOk && maxOk
  })

  if (filters.value.status !== '') {
    const isActive = filters.value.status === 'true'
    list = list.filter((p) => p.status === isActive)
  }

  if (filters.value.interactionSort) {
    list.sort((a, b) => {
      const totalA = (a.viewCount || 0) + (a.favoriteCount || 0) + (a.cartCount || 0)
      const totalB = (b.viewCount || 0) + (b.favoriteCount || 0) + (b.cartCount || 0)
      return filters.value.interactionSort === 'desc' ? totalB - totalA : totalA - totalB
    })
  }

  if (filters.value.priceSort) {
    list.sort((a, b) => {
      const priceA = getMinPrice(a.variants)
      const priceB = getMinPrice(b.variants)
      return filters.value.priceSort === 'asc' ? priceA - priceB : priceB - priceA
    })
  }

  return list
})

// Change page
const changePage = (page) => {
  if (page >= 0 && page < totalPages.value) {
    currentPage.value = page
    fetchProducts(page)
  }
}

// Watch filters
watch(
  filters,
  () => {
    currentPage.value = 0
    fetchProducts(0)
  },
  { deep: true }
)

// Fetch categories
const fetchCategories = async () => {
  try {
    categories.value = await getAllCategories()
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không tải được danh mục',
      position: 'topRight'
    })
  }
}

// Open add modal
const openAddModal = async () => {
  isEditing.value = false
  currentProductId.value = null
  product.value = { name: '', description: '', status: true, categoryId: '' }
  productImages.value = [null, null, null]
  imagePreviews.value = [null, null, null]
  errors.value = {}
  await fetchCategories()
  showModal.value = true
}

// Handle image change
const handleImageChange = (index, event) => {
  const file = event.target.files[0]
  if (file) {
    productImages.value[index] = file
    const reader = new FileReader()
    reader.onload = (e) => {
      imagePreviews.value[index] = e.target.result
    }
    reader.readAsDataURL(file)
  }
}

// Remove image
const removeImage = (index) => {
  productImages.value[index] = null
  imagePreviews.value[index] = null
  const input = document.querySelector(`#image-upload-${index}`)
  if (input) input.value = ''
}

// Open edit modal
const openEditModal = async (id) => {
  isEditing.value = true
  currentProductId.value = id
  errors.value = {}
  productImages.value = [null, null, null]
  imagePreviews.value = [null, null, null]
  await fetchCategories()
  try {
    const productData = await getProductById(id)
    product.value = productData

    // Load existing images if available
    if (productData.imageUrls && Array.isArray(productData.imageUrls)) {
      productData.imageUrls.forEach((imageUrl, index) => {
        if (index < 3 && imageUrl) {
          imagePreviews.value[index] = `http://localhost:8080/images/${imageUrl}`
        }
      })
    }

    showModal.value = true
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không tải được thông tin sản phẩm',
      position: 'topRight'
    })
  }
}

// Handle submit
const handleSubmit = async () => {
  errors.value = {}

  try {
    if (!product.value.name?.trim())
      errors.value.name = 'Tên sản phẩm không được để trống'
    if (!product.value.categoryId) errors.value.categoryId = 'Vui lòng chọn danh mục'
    if (!product.value.description?.trim())
      errors.value.description = 'Mô tả không được để trống'
    else if (product.value.description.length > 850)
      errors.value.description = 'Mô tả không được vượt quá 850 ký tự'

    if (Object.keys(errors.value).length > 0) return

    // Create FormData for product with images
    const formData = new FormData()
    formData.append('name', product.value.name)
    formData.append('description', product.value.description)
    formData.append('status', product.value.status)
    formData.append('categoryId', product.value.categoryId)

    // Append images
    productImages.value.forEach((image, index) => {
      if (image) {
        formData.append('images', image)
      }
    })

    if (isEditing.value) {
      await axios.put(
        `http://localhost:8080/api/admin/products/${currentProductId.value}`,
        formData,
        {
          headers: {
            Authorization: `Bearer ${token}`,
            'Content-Type': 'multipart/form-data'
          }
        }
      )
      iziToast.success({
        title: 'Thành công',
        message: 'Cập nhật sản phẩm thành công',
        position: 'topRight'
      })
    } else {
      await axios.post('http://localhost:8080/api/admin/products', formData, {
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'multipart/form-data'
        }
      })
      iziToast.success({
        title: 'Thành công',
        message: 'Thêm sản phẩm thành công',
        position: 'topRight'
      })
    }

    showModal.value = false
    await fetchProducts(currentPage.value)
  } catch (error) {
    if (error.response?.status === 400 && typeof error.response.data === 'string') {
      const lines = error.response.data.split('\n')
      lines.forEach((line) => {
        const [field, message] = line.split(':').map((s) => s.trim())
        if (field && message) errors.value[field] = message
      })
    } else {
      iziToast.error({
        title: 'Lỗi',
        message: error.message || 'Đã xảy ra lỗi không xác định',
        position: 'topRight'
      })
    }
  }
}

// Close modal
const closeModal = () => {
  showModal.value = false
  productImages.value = [null, null, null]
  imagePreviews.value = [null, null, null]
  product.value = { name: '', description: '', status: true, categoryId: '' }
  errors.value = {}
}

// Go to variant list
const goToVariantList = (productId) => {
  router.push(`/admin/product/${productId}/variants`)
}

// Format price
const formatPrice = (value) => {
  if (!value) return '0đ'
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(
    value
  )
}

// Get min price
const getMinPrice = (variants) => {
  if (!variants || variants.length === 0) return 0
  return Math.min(...variants.map((v) => v.price))
}

// Get stock class
const getStockClass = (stock) => {
  if (stock === 0) return 'stock-out'
  if (stock <= 10) return 'stock-low'
  return 'stock-good'
}

// Format date
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${String(d.getDate()).padStart(2, '0')}/${String(d.getMonth() + 1).padStart(
    2,
    '0'
  )}/${d.getFullYear()}`
}

// Fetch system stats
const fetchSystemStats = async () => {
  try {
    const data = await getSystemProductStats()
    systemStats.value.totalVariants = data.totalVariants
    systemStats.value.totalStock = data.totalStock
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không tải được thống kê hệ thống',
      position: 'topRight'
    })
  }
}

onMounted(async () => {
  await fetchProducts(0)
  await fetchSystemStats()
})
</script>

<template>
  <AdminPageLayout
    title="Quản lý sản phẩm"
    description="Quản lý danh sách sản phẩm, biến thể và tồn kho trong hệ thống"
    table-title="Danh sách sản phẩm"
    :columns="tableColumns"
    :data="filteredProducts"
    :loading="false"
    :current-page="currentPage"
    :total-pages="totalPages"
    :total="products.length"
    :page-size="pageSize"
    item-name="sản phẩm"
    @page-change="changePage"
    @refresh="fetchProducts(currentPage)"
  >
    <!-- Header Actions -->
    <template #header-actions>
      <button class="admin-btn admin-btn-ghost" @click="fetchProducts(currentPage)">
        <i class="bi bi-arrow-clockwise"></i>
        <span>Làm mới</span>
      </button>
      <button class="admin-btn admin-btn-primary" @click="openAddModal">
        <i class="bi bi-plus-lg"></i>
        <span>Thêm sản phẩm</span>
      </button>
    </template>

    <!-- Stats -->
    <template #stats>
      <div class="stats-row">
        <div class="stat-card stat-card-green">
          <i class="bi bi-box-seam-fill"></i>
          <div class="stat-content">
            <span class="stat-label">Tổng biến thể</span>
            <strong class="stat-value">{{ systemStats.totalVariants }}</strong>
          </div>
        </div>
        <div class="stat-card stat-card-blue">
          <i class="bi bi-tags-fill"></i>
          <div class="stat-content">
            <span class="stat-label">Tổng tồn kho</span>
            <strong class="stat-value">{{ systemStats.totalStock }}</strong>
          </div>
        </div>
      </div>
    </template>

    <!-- Filters -->
    <template #filters>
      <input
        v-model="filters.minPrice"
        type="number"
        placeholder="Giá từ"
        class="filter-select"
        @input="applyFilters"
      />
      <input
        v-model="filters.maxPrice"
        type="number"
        placeholder="Giá đến"
        class="filter-select"
        @input="applyFilters"
      />

      <select v-model="filters.status" class="filter-select" @change="applyFilters">
        <option value="">Tất cả trạng thái</option>
        <option value="true">Đang bán</option>
        <option value="false">Ngừng bán</option>
      </select>

      <select v-model="filters.priceSort" class="filter-select" @change="applyFilters">
        <option value="">Sắp xếp giá</option>
        <option value="asc">Giá tăng dần</option>
        <option value="desc">Giá giảm dần</option>
      </select>

      <select v-model="filters.interactionSort" class="filter-select" @change="applyFilters">
        <option value="">Sắp xếp tương tác</option>
        <option value="desc">Nhiều nhất</option>
        <option value="asc">Ít nhất</option>
      </select>
    </template>

    <!-- STT Column -->
    <template #cell-stt="{ index }">
      {{ index + 1 + currentPage * pageSize }}
    </template>

    <!-- Image Column -->
    <template #cell-image="{ row }">
      <div class="product-images">
        <img
          v-if="row.imageUrls && row.imageUrls.length > 0"
          :src="`http://localhost:8080/images/${row.imageUrls[0]}`"
          class="product-image main-image"
          alt="Ảnh sản phẩm"
        />
        <img
          v-else-if="row.variants?.[0]?.imageName"
          :src="`http://localhost:8080/images/${row.variants[0].imageName}`"
          class="product-image main-image"
          alt="Ảnh sản phẩm"
        />
        <img
          v-else
          src="https://via.placeholder.com/60"
          class="product-image main-image"
          alt="Ảnh sản phẩm"
        />
        <span v-if="row.imageUrls && row.imageUrls.length > 1" class="image-count">
          +{{ row.imageUrls.length - 1 }}
        </span>
      </div>
    </template>

    <!-- Name Column -->
    <template #cell-name="{ row }">
      <strong class="product-name">{{ row.name }}</strong>
    </template>

    <!-- Category Column -->
    <template #cell-categoryName="{ row }">
      {{ row.categoryName || '---' }}
    </template>

    <!-- Variants Column -->
    <template #cell-variants="{ row }">
      <span class="variant-badge">{{ row.variants?.length || 0 }}</span>
    </template>

    <!-- Stock Column -->
    <template #cell-totalStock="{ row }">
      <span :class="['stock-badge', getStockClass(row.totalStock)]">
        {{ row.totalStock }}
      </span>
    </template>

    <!-- Interactions Column -->
    <template #cell-interactions="{ row }">
      <div class="interaction-stats">
        <span class="stat-item stat-view">
          <i class="bi bi-eye"></i>
          <span>{{ row.viewCount || 0 }}</span>
        </span>
        <span class="stat-item stat-favorite">
          <i class="bi bi-heart-fill"></i>
          <span>{{ row.favoriteCount || 0 }}</span>
        </span>
        <span class="stat-item stat-cart">
          <i class="bi bi-cart-fill"></i>
          <span>{{ row.cartCount || 0 }}</span>
        </span>
      </div>
    </template>

    <!-- Price Column -->
    <template #cell-price="{ row }">
      <span class="price-value">{{ formatPrice(getMinPrice(row.variants)) }}</span>
    </template>

    <!-- Status Column -->
    <template #cell-status="{ row }">
      <span :class="['status-badge', row.status ? 'status-active' : 'status-inactive']">
        {{ row.status ? 'Đang bán' : 'Ngừng bán' }}
      </span>
    </template>

    <!-- Date Column -->
    <template #cell-dateCreated="{ row }">
      {{ formatDate(row.dateCreated) }}
    </template>

    <!-- Actions Column -->
    <template #cell-actions="{ row }">
      <div class="action-group">
        <button
          class="admin-btn admin-btn-sm admin-btn-warning"
          @click="openEditModal(row.productId)"
        >
          <i class="bi bi-pencil-square"></i>
          <span>Sửa</span>
        </button>
        <button
          class="admin-btn admin-btn-sm admin-btn-info"
          @click="goToVariantList(row.productId)"
        >
          <i class="bi bi-box-seam"></i>
          <span>Biến thể</span>
        </button>
      </div>
    </template>

    <!-- Modals -->
    <template #modals>
      <div v-if="showModal" class="modal-backdrop">
        <div class="modal-dialog modal-dialog-large">
          <div class="modal-content">
            <div class="modal-header">
              <h3>{{ isEditing ? 'Chỉnh sửa' : 'Thêm' }} sản phẩm</h3>
              <button class="close-btn" @click="closeModal">
                <i class="bi bi-x-lg"></i>
              </button>
            </div>
            <form @submit.prevent="handleSubmit">
              <div class="modal-body">
                <div class="form-grid">
                  <div class="form-group">
                    <label class="form-label">Tên sản phẩm</label>
                    <input
                      v-model="product.name"
                      @input="errors.name = ''"
                      type="text"
                      class="form-input"
                      :class="{ 'is-invalid': errors.name }"
                    />
                    <span v-if="errors.name" class="error-text">{{ errors.name }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Danh mục</label>
                    <select
                      v-model="product.categoryId"
                      @change="errors.categoryId = ''"
                      class="form-input"
                      :class="{ 'is-invalid': errors.categoryId }"
                    >
                      <option value="">-- Chọn danh mục --</option>
                      <optgroup
                        v-for="cat in categories"
                        :key="cat.categoryId"
                        :label="cat.categoryName"
                      >
                        <option
                          v-for="child in cat.children"
                          :key="child.categoryId"
                          :value="child.categoryId"
                        >
                          {{ child.categoryName }}
                        </option>
                      </optgroup>
                    </select>
                    <span v-if="errors.categoryId" class="error-text">{{
                      errors.categoryId
                    }}</span>
                  </div>

                  <div class="form-group form-group-full">
                    <label class="form-label">Mô tả</label>
                    <Editor
                      api-key="uq49m95egvz7u4v198d5akt3drd5bc4f4h3h6tjdcz80d5wo"
                      v-model="product.description"
                      :init="{
                        height: 300,
                        menubar: false,
                        plugins: [
                          'advlist',
                          'autolink',
                          'lists',
                          'link',
                          'image',
                          'charmap',
                          'preview',
                          'anchor',
                          'searchreplace',
                          'visualblocks',
                          'code',
                          'fullscreen',
                          'insertdatetime',
                          'media',
                          'table',
                          'code',
                          'help',
                          'wordcount'
                        ],
                        toolbar:
                          'undo redo | blocks | bold italic forecolor | alignleft aligncenter alignright alignjustify | bullist numlist outdent indent | removeformat | help'
                      }"
                    />
                    <span v-if="errors.description" class="error-text">{{
                      errors.description
                    }}</span>
                  </div>

                  <div class="form-group">
                    <label class="form-label">Trạng thái</label>
                    <select class="form-input" v-model="product.status">
                      <option :value="true">Đang bán</option>
                      <option :value="false">Ngừng bán</option>
                    </select>
                  </div>

                  <!-- Product Images -->
                  <div class="form-group form-group-full">
                    <label class="form-label">Ảnh sản phẩm (tối đa 3 ảnh)</label>
                    <div class="image-upload-grid">
                      <div v-for="index in 3" :key="index" class="image-upload-item">
                        <div class="image-preview-box">
                          <img
                            v-if="imagePreviews[index - 1]"
                            :src="imagePreviews[index - 1]"
                            alt="Preview"
                            class="preview-image"
                          />
                          <div v-else class="placeholder-box">
                            <i class="bi bi-image"></i>
                            <span>Ảnh {{ index }}</span>
                          </div>
                          <button
                            v-if="imagePreviews[index - 1]"
                            type="button"
                            class="remove-image-btn"
                            @click="removeImage(index - 1)"
                          >
                            <i class="bi bi-x-lg"></i>
                          </button>
                        </div>
                        <input
                          :id="`image-upload-${index - 1}`"
                          type="file"
                          accept="image/*"
                          class="image-input"
                          @change="handleImageChange(index - 1, $event)"
                        />
                        <label :for="`image-upload-${index - 1}`" class="upload-label">
                          <i class="bi bi-upload"></i>
                          Chọn ảnh
                        </label>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="modal-footer">
                <button type="button" class="admin-btn admin-btn-ghost" @click="closeModal">
                  Hủy
                </button>
                <button type="submit" class="admin-btn admin-btn-primary">
                  {{ isEditing ? 'Cập nhật' : 'Thêm mới' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </template>
  </AdminPageLayout>
</template>

<style scoped>
/* Stats */
.stats-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border-left: 4px solid;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-card i {
  font-size: 32px;
}

.stat-card-green {
  border-color: #10b981;
}

.stat-card-green i {
  color: #10b981;
}

.stat-card-blue {
  border-color: #3b82f6;
}

.stat-card-blue i {
  color: #3b82f6;
}

.stat-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
  font-weight: 600;
  text-transform: uppercase;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #0f172a;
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
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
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

/* Custom Styles */
.product-images {
  position: relative;
  display: inline-block;
}

.product-image {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
  border: 2px solid #e5e7eb;
}

.product-image.main-image {
  display: block;
}

.image-count {
  position: absolute;
  bottom: 4px;
  right: 4px;
  background: rgba(15, 23, 42, 0.8);
  color: white;
  font-size: 11px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 4px;
}

.product-name {
  color: #0f172a;
  font-weight: 600;
  font-size: 14px;
}

.variant-badge {
  display: inline-block;
  padding: 6px 12px;
  background: #f3f4f6;
  border-radius: 6px;
  font-weight: 700;
  font-size: 13px;
  color: #374151;
}

.stock-badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 6px;
  font-weight: 700;
  font-size: 14px;
}

.stock-badge.stock-good {
  background: #d1fae5;
  color: #065f46;
}

.stock-badge.stock-low {
  background: #fef3c7;
  color: #92400e;
}

.stock-badge.stock-out {
  background: #fee2e2;
  color: #991b1b;
}

.interaction-stats {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 10px;
  background: #f9fafb;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  transition: all 0.2s ease;
}

.stat-item:hover {
  background: #f3f4f6;
  transform: translateX(2px);
}

.stat-item i {
  font-size: 14px;
}

.stat-item.stat-view i {
  color: #3b82f6;
}

.stat-item.stat-favorite i {
  color: #ef4444;
}

.stat-item.stat-cart i {
  color: #10b981;
}

.price-value {
  font-weight: 700;
  font-size: 14px;
  color: #059669;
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

/* Form Grid */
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
  max-width: 600px;
}

.modal-dialog-large {
  max-width: 900px;
}

.modal-content {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  max-height: 90vh;
  overflow-y: auto;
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
  border: 1px solid #e2e8f0;
  color: #334155;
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

/* Image Upload */
.image-upload-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.image-upload-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.image-preview-box {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  border: 2px dashed #e2e8f0;
  border-radius: 8px;
  overflow: hidden;
  background: #f8fafc;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.placeholder-box {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  gap: 8px;
}

.placeholder-box i {
  font-size: 32px;
}

.placeholder-box span {
  font-size: 13px;
  font-weight: 600;
}

.remove-image-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: rgba(239, 68, 68, 0.9);
  border: none;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.remove-image-btn:hover {
  background: rgba(220, 38, 38, 1);
  transform: scale(1.1);
}

.image-input {
  display: none;
}

.upload-label {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 8px 16px;
  background: #f1f5f9;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  color: #334155;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.upload-label:hover {
  background: #e2e8f0;
  border-color: #cbd5e1;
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

  .interaction-stats {
    flex-direction: row;
    flex-wrap: wrap;
  }

  .image-upload-grid {
    grid-template-columns: 1fr;
  }
}
</style>
