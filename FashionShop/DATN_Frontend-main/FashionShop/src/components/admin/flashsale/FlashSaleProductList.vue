<template>
  <div class="flash-sale-product-list">
    <!-- Loading -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>Đang tải sản phẩm...</p>
    </div>

    <!-- Empty -->
    <div v-else-if="products.length === 0" class="empty-state">
      <div class="empty-icon">📦</div>
      <h3>Chưa có sản phẩm nào</h3>
      <p>Thêm sản phẩm vào Flash Sale để bắt đầu</p>
    </div>

    <!-- Table -->
    <div v-else class="table-container">
      <table class="product-table">
        <thead>
          <tr>
            <th>Sản phẩm</th>
            <th>Biến thể</th>
            <th>Giá gốc</th>
            <th>Giá Flash Sale</th>
            <th>Giảm giá</th>
            <th>Tổng SL</th>
            <th>Còn lại</th>
            <th>Đã bán</th>
            <th>Max/User</th>
            <th>Thứ tự</th>
            <th>Thao tác</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="product in products" :key="product.flashSaleProductId">
            <td>
              <div class="product-info">
                <img
                  v-if="product.productImage"
                  :src="product.productImage"
                  :alt="product.productName"
                  class="product-image"
                />
                <div class="product-details">
                  <strong>{{ product.productName }}</strong>
                  <small>ID: {{ product.productId }}</small>
                </div>
              </div>
            </td>
            <td>
              <div class="variant-info">
                <span v-if="product.colorName" class="variant-badge">
                  {{ product.colorName }}
                </span>
                <span v-if="product.sizeName" class="variant-badge">
                  {{ product.sizeName }}
                </span>
              </div>
            </td>
            <td class="price">{{ formatPrice(product.originalPrice) }}</td>
            <td class="price flash-price">{{ formatPrice(product.flashSalePrice) }}</td>
            <td>
              <span class="discount-badge">
                -{{ calculateDiscount(product.originalPrice, product.flashSalePrice) }}%
              </span>
            </td>
            <td class="text-center">{{ product.totalQuantity }}</td>
            <td class="text-center">
              <span :class="['quantity-badge', getQuantityClass(product)]">
                {{ product.remainingQuantity }}
              </span>
            </td>
            <td class="text-center">{{ product.soldQuantity || 0 }}</td>
            <td class="text-center">{{ product.maxQuantityPerUser }}</td>
            <td class="text-center">{{ product.displayOrder || '-' }}</td>
            <td>
              <div class="action-buttons">
                <button
                  @click="$emit('edit', product)"
                  class="btn-action btn-edit"
                  title="Chỉnh sửa"
                >
                  <i class="fas fa-edit"></i>
                </button>
                <button
                  @click="$emit('remove', product)"
                  class="btn-action btn-delete"
                  title="Xóa"
                >
                  <i class="fas fa-trash"></i>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FlashSaleProductList',
  props: {
    products: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  methods: {
    formatPrice(price) {
      if (!price) return '0₫'
      return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
      }).format(price)
    },

    calculateDiscount(originalPrice, flashPrice) {
      if (!originalPrice || !flashPrice) return 0
      const discount = ((originalPrice - flashPrice) / originalPrice) * 100
      return Math.round(discount)
    },

    getQuantityClass(product) {
      const percentage = (product.remainingQuantity / product.totalQuantity) * 100
      if (percentage === 0) return 'sold-out'
      if (percentage < 20) return 'low'
      if (percentage < 50) return 'medium'
      return 'high'
    }
  }
}
</script>

<style scoped>
.flash-sale-product-list {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.loading-state,
.empty-state {
  text-align: center;
  padding: 60px 20px;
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

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-state h3 {
  margin: 0 0 8px 0;
  color: #1a1a1a;
}

.empty-state p {
  margin: 0;
  color: #666;
}

.table-container {
  overflow-x: auto;
}

.product-table {
  width: 100%;
  border-collapse: collapse;
  min-width: 1200px;
}

.product-table th {
  background: #f5f5f5;
  padding: 12px;
  text-align: left;
  font-weight: 600;
  border-bottom: 2px solid #e5e5e5;
  white-space: nowrap;
  font-size: 13px;
}

.product-table td {
  padding: 12px;
  border-bottom: 1px solid #e5e5e5;
  font-size: 14px;
}

.product-table tr:hover {
  background: #f9f9f9;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-image {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #e5e5e5;
}

.product-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.product-details strong {
  font-size: 14px;
  color: #1a1a1a;
}

.product-details small {
  font-size: 12px;
  color: #666;
}

.variant-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.variant-badge {
  display: inline-block;
  padding: 4px 8px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 12px;
  color: #666;
  border: 1px solid #e5e5e5;
}

.price {
  font-weight: 600;
  color: #666;
  white-space: nowrap;
}

.flash-price {
  color: #ff4444;
  font-size: 15px;
}

.discount-badge {
  display: inline-block;
  padding: 4px 10px;
  background: #ff4444;
  color: #fff;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 700;
}

.text-center {
  text-align: center;
}

.quantity-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 4px;
  font-weight: 600;
  font-size: 13px;
}

.quantity-badge.high {
  background: #e8f5e9;
  color: #4caf50;
}

.quantity-badge.medium {
  background: #fff3e0;
  color: #ff9800;
}

.quantity-badge.low {
  background: #ffebee;
  color: #f44336;
}

.quantity-badge.sold-out {
  background: #f5f5f5;
  color: #999;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.btn-action {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.btn-edit {
  background: #ff9800;
  color: #fff;
}

.btn-edit:hover {
  background: #f57c00;
  transform: scale(1.1);
}

.btn-delete {
  background: #f44336;
  color: #fff;
}

.btn-delete:hover {
  background: #d32f2f;
  transform: scale(1.1);
}

@media (max-width: 768px) {
  .table-container {
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  }
}
</style>
