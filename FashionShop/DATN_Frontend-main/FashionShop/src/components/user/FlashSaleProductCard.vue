<template>
  <div class="flash-sale-card" @click="handleClick">
    <div class="product-image">
      <img :src="getImageUrl(product.productImage)" :alt="product.productName" />
      <div class="discount-badge">-{{ Math.round(product.discountPercent) }}%</div>
      <div v-if="product.isSoldOut" class="sold-out-overlay">
        <span>ĐÃ BÁN HẾT</span>
      </div>
    </div>

    <div class="product-info">
      <h3 class="product-name">{{ product.productName }}</h3>
      <div class="product-variant">{{ product.colorName }} - {{ product.sizeName }}</div>

      <div class="price-section">
        <span class="flash-price">₫{{ formatPrice(product.flashSalePrice) }}</span>
        <span class="original-price">₫{{ formatPrice(product.originalPrice) }}</span>
      </div>

      <div class="sold-progress">
        <div class="progress-bar">
          <div
            class="progress-fill"
            :style="{ width: product.soldPercentage + '%' }"
          ></div>
        </div>
        <div class="sold-text">
          Đã bán {{ product.soldQuantity }}/{{ product.totalQuantity }}
        </div>
      </div>

      <button
        v-if="!product.isSoldOut"
        class="buy-button"
        :disabled="!product.isAvailable"
        @click.stop="handleBuy"
      >
        {{ product.isAvailable ? 'Mua ngay' : 'Hết hàng' }}
      </button>
      <div v-else class="sold-out-badge">Đã bán hết</div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FlashSaleProductCard',
  props: {
    product: {
      type: Object,
      required: true
    }
  },
  methods: {
    getImageUrl(imageName) {
      return imageName
        ? `http://localhost:8080/images/${imageName}`
        : '/images/placeholder.jpg'
    },
    formatPrice(price) {
      return new Intl.NumberFormat('vi-VN').format(price)
    },
    handleBuy() {
      this.$emit('buy', this.product)
    },
    handleClick() {
      this.$emit('click', this.product)
    }
  }
}
</script>

<style scoped>
.flash-sale-card {
  background: #fff;
  border: 1px solid #e5e5e5;
  border-radius: 12px;
  overflow: hidden;
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
}

.flash-sale-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.product-image {
  position: relative;
  padding-top: 100%;
  overflow: hidden;
  background: #f5f5f5;
}

.product-image img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.discount-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: #ff4444;
  color: #fff;
  padding: 6px 12px;
  border-radius: 6px;
  font-weight: 700;
  font-size: 14px;
  z-index: 2;
}

.sold-out-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 3;
}

.sold-out-overlay span {
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  text-transform: uppercase;
}

.product-info {
  padding: 16px;
}

.product-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: 48px;
}

.product-variant {
  font-size: 13px;
  color: #666;
  margin-bottom: 12px;
}

.price-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.flash-price {
  font-size: 20px;
  font-weight: 700;
  color: #ff4444;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.sold-progress {
  margin-bottom: 16px;
}

.progress-bar {
  height: 8px;
  background: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff4444, #ff6666);
  transition: width 0.3s ease;
}

.sold-text {
  font-size: 12px;
  color: #666;
}

.buy-button {
  width: 100%;
  padding: 12px;
  background: #1a1a1a;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
}

.buy-button:hover:not(:disabled) {
  background: #2a2a2a;
}

.buy-button:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.sold-out-badge {
  text-align: center;
  padding: 12px;
  background: #f5f5f5;
  color: #999;
  border-radius: 8px;
  font-weight: 600;
}

@media (max-width: 768px) {
  .product-name {
    font-size: 14px;
    min-height: 42px;
  }

  .flash-price {
    font-size: 18px;
  }

  .discount-badge {
    font-size: 12px;
    padding: 4px 8px;
  }
}
</style>
