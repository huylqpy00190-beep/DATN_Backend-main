<template>
  <div class="flash-sale-product-management">
    <!-- Header with Flash Sale Info -->
    <div class="page-header">
      <button @click="goBack" class="btn-back">
        <i class="fas fa-arrow-left"></i> Quay lại
      </button>
      <div v-if="flashSale" class="flash-sale-info">
        <h1>⚡ {{ flashSale.name }}</h1>
        <div class="flash-sale-meta">
          <span :class="['status-badge', getStatusClass(flashSale.status)]">
            {{ getStatusText(flashSale.status) }}
          </span>
          <FlashSaleCountdown
            v-if="flashSale.status === 'ACTIVE'"
            :endTime="flashSale.endTime"
            :compact="true"
          />
        </div>
      </div>
      <button @click="showAddModal = true" class="btn-add-product">
        <i class="fas fa-plus"></i> Thêm Sản Phẩm
      </button>
    </div>

    <!-- Product List -->
    <FlashSaleProductList
      :products="products"
      :loading="loading"
      @edit="handleEdit"
      @remove="handleRemove"
    />

    <!-- Add/Edit Product Modal -->
    <AddProductModal
      v-if="showAddModal || showEditModal"
      :show="showAddModal || showEditModal"
      :flashSaleId="flashSaleId"
      :editingProduct="editingProduct"
      @close="closeModals"
      @success="handleSuccess"
    />
  </div>
</template>

<script>
import FlashSaleCountdown from '@/components/user/FlashSaleCountdown.vue'
import FlashSaleProductList from '@/components/admin/flashsale/FlashSaleProductList.vue'
import AddProductModal from '@/components/admin/flashsale/AddProductModal.vue'
import { getFlashSaleById, getFlashSaleProducts } from '@/api/admin/flashSaleAPI'

export default {
  name: 'FlashSaleProductManagementView',
  components: {
    FlashSaleCountdown,
    FlashSaleProductList,
    AddProductModal
  },
  data() {
    return {
      flashSaleId: null,
      flashSale: null,
      products: [],
      loading: false,
      showAddModal: false,
      showEditModal: false,
      editingProduct: null
    }
  },
  mounted() {
    this.flashSaleId = parseInt(this.$route.params.id)
    this.loadFlashSale()
    this.loadProducts()
  },
  methods: {
    async loadFlashSale() {
      const token = localStorage.getItem('token')
      try {
        const response = await getFlashSaleById(this.flashSaleId, token)
        this.flashSale = response.data
      } catch (error) {
        console.error('Error loading flash sale:', error)
        alert('Không thể tải thông tin Flash Sale')
      }
    },

    async loadProducts() {
      this.loading = true
      const token = localStorage.getItem('token')

      try {
        const response = await getFlashSaleProducts(this.flashSaleId, token)
        this.products = response.data || []
      } catch (error) {
        console.error('Error loading products:', error)
        alert('Không thể tải danh sách sản phẩm')
      } finally {
        this.loading = false
      }
    },

    handleEdit(product) {
      this.editingProduct = product
      this.showEditModal = true
    },

    async handleRemove(product) {
      if (!confirm(`Xóa sản phẩm "${product.productName}" khỏi Flash Sale?`)) {
        return
      }

      const token = localStorage.getItem('token')
      const { removeProductFromFlashSale } = await import('@/api/admin/flashSaleAPI')

      try {
        await removeProductFromFlashSale(this.flashSaleId, product.flashSaleProductId, token)
        alert('Xóa sản phẩm thành công!')
        this.loadProducts()
      } catch (error) {
        console.error('Error removing product:', error)
        alert(error.response?.data?.message || 'Không thể xóa sản phẩm')
      }
    },

    handleSuccess() {
      this.closeModals()
      this.loadProducts()
    },

    closeModals() {
      this.showAddModal = false
      this.showEditModal = false
      this.editingProduct = null
    },

    goBack() {
      this.$router.push('/admin/flash-sales')
    },

    getStatusClass(status) {
      const statusMap = {
        'UPCOMING': 'upcoming',
        'ACTIVE': 'active',
        'ENDED': 'ended',
        'SOLD_OUT': 'sold-out',
        'CANCELLED': 'cancelled'
      }
      return statusMap[status] || 'default'
    },

    getStatusText(status) {
      const textMap = {
        'UPCOMING': 'Sắp diễn ra',
        'ACTIVE': 'Đang diễn ra',
        'ENDED': 'Đã kết thúc',
        'SOLD_OUT': 'Đã bán hết',
        'CANCELLED': 'Đã hủy'
      }
      return textMap[status] || status
    }
  }
}
</script>

<style scoped>
.flash-sale-product-management {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 32px;
}

.btn-back {
  padding: 12px 20px;
  background: #f5f5f5;
  color: #1a1a1a;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.2s;
}

.btn-back:hover {
  background: #e5e5e5;
}

.flash-sale-info {
  flex: 1;
}

.flash-sale-info h1 {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
  color: #1a1a1a;
}

.flash-sale-meta {
  display: flex;
  align-items: center;
  gap: 16px;
}

.status-badge {
  display: inline-block;
  padding: 6px 14px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
}

.status-badge.upcoming {
  background: #2196f3;
  color: #fff;
}

.status-badge.active {
  background: #4caf50;
  color: #fff;
}

.status-badge.ended {
  background: #666;
  color: #fff;
}

.status-badge.sold-out {
  background: #ff9800;
  color: #fff;
}

.status-badge.cancelled {
  background: #f44336;
  color: #fff;
}

.btn-add-product {
  padding: 12px 24px;
  background: #1a1a1a;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.2s;
  white-space: nowrap;
}

.btn-add-product:hover {
  background: #2a2a2a;
  transform: translateY(-2px);
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .btn-add-product {
    width: 100%;
    justify-content: center;
  }
}
</style>
