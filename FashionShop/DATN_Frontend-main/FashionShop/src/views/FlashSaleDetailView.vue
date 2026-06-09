<template>
  <div class="flash-sale-detail-page">
    <Header />

    <div class="container">
      <!-- Loading State -->
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>Đang tải...</p>
      </div>

      <!-- Error State -->
      <div v-else-if="error" class="error-state">
        <div class="error-icon">⚠️</div>
        <h3>Không thể tải Flash Sale</h3>
        <p>{{ error }}</p>
        <button @click="loadFlashSale" class="retry-btn">Thử lại</button>
      </div>

      <!-- Flash Sale Content -->
      <div v-else-if="flashSale" class="flash-sale-content">
        <!-- Flash Sale Header -->
        <div class="flash-sale-header">
          <div class="header-left">
            <h1 class="flash-sale-title">{{ flashSale.name }}</h1>
            <p class="flash-sale-description">{{ flashSale.description }}</p>
            <div class="flash-sale-meta">
              <span class="meta-item">
                <i class="fas fa-box"></i>
                {{ flashSale.productCount }} sản phẩm
              </span>
              <span class="meta-item">
                <i class="fas fa-shopping-cart"></i>
                Đã bán {{ flashSale.totalSoldQuantity }}
              </span>
            </div>
          </div>

          <div class="header-right">
            <div class="countdown-box">
              <div class="countdown-label">Kết thúc sau:</div>
              <FlashSaleCountdown
                :endTime="flashSale.endTime"
                @ended="handleFlashSaleEnded"
              />
            </div>
          </div>
        </div>

        <!-- Products Grid -->
        <div class="products-section">
          <h2 class="section-title">Sản phẩm Flash Sale</h2>

          <!-- Loading Products -->
          <div v-if="loadingProducts" class="loading-products">
            <div class="spinner"></div>
          </div>

          <!-- Empty Products -->
          <div v-else-if="products.length === 0" class="empty-products">
            <div class="empty-icon">📦</div>
            <p>Chưa có sản phẩm nào trong Flash Sale này</p>
          </div>

          <!-- Products Grid -->
          <div v-else class="products-grid">
            <FlashSaleProductCard
              v-for="product in products"
              :key="product.flashSaleProductId"
              :product="product"
              @buy="handleBuyProduct"
              @click="goToProductDetail"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- Purchase Modal -->
    <div v-if="showPurchaseModal" class="modal-overlay" @click="closePurchaseModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>Mua Flash Sale</h3>
          <button class="close-btn" @click="closePurchaseModal">×</button>
        </div>

        <div class="modal-body">
          <div class="product-info">
            <img :src="getImageUrl(selectedProduct.productImage)" :alt="selectedProduct.productName" />
            <div>
              <h4>{{ selectedProduct.productName }}</h4>
              <p>{{ selectedProduct.colorName }} - {{ selectedProduct.sizeName }}</p>
              <div class="price">
                <span class="flash-price">₫{{ formatPrice(selectedProduct.flashSalePrice) }}</span>
                <span class="original-price">₫{{ formatPrice(selectedProduct.originalPrice) }}</span>
              </div>
            </div>
          </div>

          <div class="quantity-selector">
            <label>Số lượng:</label>
            <div class="quantity-controls">
              <button @click="decreaseQuantity" :disabled="purchaseQuantity <= 1">-</button>
              <input v-model.number="purchaseQuantity" type="number" min="1" :max="selectedProduct.maxQuantityPerUser" />
              <button @click="increaseQuantity" :disabled="purchaseQuantity >= selectedProduct.maxQuantityPerUser">+</button>
            </div>
            <p class="quantity-note">Tối đa {{ selectedProduct.maxQuantityPerUser }} sản phẩm</p>
          </div>

          <div class="total-price">
            <span>Tổng tiền:</span>
            <span class="total-amount">₫{{ formatPrice(selectedProduct.flashSalePrice * purchaseQuantity) }}</span>
          </div>
        </div>

        <div class="modal-footer">
          <button @click="closePurchaseModal" class="cancel-btn">Hủy</button>
          <button @click="confirmPurchase" class="confirm-btn" :disabled="purchasing">
            {{ purchasing ? 'Đang xử lý...' : 'Xác nhận mua' }}
          </button>
        </div>
      </div>
    </div>

    <Footer />
  </div>
</template>

<script>
import Header from '@/components/user/Header.vue'
import Footer from '@/components/user/Footer.vue'
import FlashSaleCountdown from '@/components/user/FlashSaleCountdown.vue'
import FlashSaleProductCard from '@/components/user/FlashSaleProductCard.vue'
import { getFlashSaleById, getFlashSaleProducts } from '@/api/flashSaleAPI'
import { purchaseFlashSaleProduct } from '@/api/user/flashSaleAPI'

export default {
  name: 'FlashSaleDetailView',
  components: {
    Header,
    Footer,
    FlashSaleCountdown,
    FlashSaleProductCard
  },
  data() {
    return {
      flashSale: null,
      products: [],
      loading: false,
      loadingProducts: false,
      error: null,
      showPurchaseModal: false,
      selectedProduct: null,
      purchaseQuantity: 1,
      purchasing: false
    }
  },
  mounted() {
    this.loadFlashSale()
  },
  methods: {
    async loadFlashSale() {
      const flashSaleId = this.$route.params.id
      this.loading = true
      this.error = null

      try {
        const [flashSaleRes, productsRes] = await Promise.all([
          getFlashSaleById(flashSaleId),
          getFlashSaleProducts(flashSaleId)
        ])

        this.flashSale = flashSaleRes.data
        this.products = productsRes.data || []
      } catch (error) {
        console.error('Error loading flash sale:', error)
        this.error = error.response?.data?.message || 'Không thể tải Flash Sale'
      } finally {
        this.loading = false
      }
    },
    handleBuyProduct(product) {
      const token = localStorage.getItem('token')
      if (!token) {
        this.$router.push('/login')
        return
      }

      this.selectedProduct = product
      this.purchaseQuantity = 1
      this.showPurchaseModal = true
    },
    closePurchaseModal() {
      this.showPurchaseModal = false
      this.selectedProduct = null
      this.purchaseQuantity = 1
    },
    increaseQuantity() {
      if (this.purchaseQuantity < this.selectedProduct.maxQuantityPerUser) {
        this.purchaseQuantity++
      }
    },
    decreaseQuantity() {
      if (this.purchaseQuantity > 1) {
        this.purchaseQuantity--
      }
    },
    async confirmPurchase() {
      const token = localStorage.getItem('token')
      if (!token) {
        this.$router.push('/login')
        return
      }

      this.purchasing = true

      try {
        const response = await purchaseFlashSaleProduct({
          flashSaleProductId: this.selectedProduct.flashSaleProductId,
          quantity: this.purchaseQuantity
        }, token)

        alert('Đặt hàng Flash Sale thành công!')
        this.closePurchaseModal()
        this.loadFlashSale() // Reload to update inventory
      } catch (error) {
        console.error('Error purchasing:', error)
        alert(error.response?.data?.message || 'Không thể đặt hàng. Vui lòng thử lại.')
      } finally {
        this.purchasing = false
      }
    },
    handleFlashSaleEnded() {
      alert('Flash Sale đã kết thúc!')
      this.loadFlashSale()
    },
    goToProductDetail(product) {
      this.$router.push(`/product-detail/${product.productId}`)
    },
    getImageUrl(imageName) {
      return imageName
        ? `http://localhost:8080/images/${imageName}`
        : '/images/placeholder.jpg'
    },
    formatPrice(price) {
      return new Intl.NumberFormat('vi-VN').format(price)
    }
  }
}
</script>

<style scoped>
.flash-sale-detail-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.loading-state,
.error-state {
  text-align: center;
  padding: 80px 20px;
  background: #fff;
  border-radius: 16px;
  margin-top: 24px;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #ff4444;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.retry-btn {
  margin-top: 16px;
  padding: 12px 24px;
  background: #1a1a1a;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
}

.flash-sale-content {
  margin-top: 24px;
}

.flash-sale-header {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 32px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 32px;
}

.header-left {
  flex: 1;
}

.flash-sale-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 12px;
  color: #1a1a1a;
}

.flash-sale-description {
  font-size: 16px;
  color: #666;
  margin-bottom: 16px;
  line-height: 1.6;
}

.flash-sale-meta {
  display: flex;
  gap: 24px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #666;
  font-size: 14px;
}

.meta-item i {
  color: #ff4444;
}

.countdown-box {
  background: #f9f9f9;
  padding: 20px;
  border-radius: 12px;
  text-align: center;
}

.countdown-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
  font-weight: 600;
}

.products-section {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
}

.section-title {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 24px;
  color: #1a1a1a;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.empty-products {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  background: #fff;
  border-radius: 16px;
  max-width: 500px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #e5e5e5;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 32px;
  cursor: pointer;
  color: #666;
  line-height: 1;
}

.modal-body {
  padding: 24px;
}

.product-info {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.product-info img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
}

.product-info h4 {
  margin: 0 0 8px;
  font-size: 16px;
}

.product-info p {
  margin: 0 0 8px;
  font-size: 14px;
  color: #666;
}

.price {
  display: flex;
  gap: 12px;
  align-items: center;
}

.flash-price {
  font-size: 18px;
  font-weight: 700;
  color: #ff4444;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.quantity-selector {
  margin-bottom: 24px;
}

.quantity-selector label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
}

.quantity-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.quantity-controls button {
  width: 36px;
  height: 36px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 6px;
  cursor: pointer;
  font-size: 18px;
}

.quantity-controls button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.quantity-controls input {
  width: 60px;
  height: 36px;
  text-align: center;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 16px;
}

.quantity-note {
  margin-top: 8px;
  font-size: 12px;
  color: #666;
}

.total-price {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f9f9f9;
  border-radius: 8px;
}

.total-amount {
  font-size: 24px;
  font-weight: 700;
  color: #ff4444;
}

.modal-footer {
  display: flex;
  gap: 12px;
  padding: 20px 24px;
  border-top: 1px solid #e5e5e5;
}

.cancel-btn,
.confirm-btn {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-btn {
  background: #f5f5f5;
  color: #666;
}

.confirm-btn {
  background: #1a1a1a;
  color: #fff;
}

.confirm-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .flash-sale-header {
    flex-direction: column;
  }

  .products-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 16px;
  }
}
</style>
