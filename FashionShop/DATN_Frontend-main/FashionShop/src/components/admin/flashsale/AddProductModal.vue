<template>
  <div v-if="show" class="modal-overlay" @click="$emit('close')">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>{{ editingProduct ? 'Chỉnh Sửa Sản Phẩm' : 'Thêm Sản Phẩm Vào Flash Sale' }}</h3>
        <button class="close-btn" @click="$emit('close')">×</button>
      </div>

      <div class="modal-body">
        <!-- Product Selection -->
        <div v-if="!editingProduct" class="form-group">
          <label>Chọn sản phẩm <span class="required">*</span></label>
          <select
            v-model="selectedProductId"
            @change="loadProductVariants"
            class="form-control"
          >
            <option value="">-- Chọn sản phẩm --</option>
            <option
              v-for="product in products"
              :key="product.productId"
              :value="product.productId"
            >
              {{ product.name }}
            </option>
          </select>
        </div>

        <!-- Variant Selection -->
        <div v-if="!editingProduct && selectedProductId" class="form-group">
          <label>Chọn biến thể <span class="required">*</span></label>
          <select v-model="formData.productVariantId" class="form-control">
            <option value="">-- Chọn biến thể --</option>
            <option
              v-for="variant in variants"
              :key="variant.productVariantId"
              :value="variant.productVariantId"
            >
              {{ variant.colorName }} - {{ variant.sizeName }} (Tồn kho: {{ variant.stockQuantity }})
            </option>
          </select>
        </div>

        <!-- Editing Product Info -->
        <div v-if="editingProduct" class="product-info-display">
          <strong>{{ editingProduct.productName }}</strong>
          <span class="variant-badge">{{ editingProduct.colorName }} - {{ editingProduct.sizeName }}</span>
        </div>

        <!-- Price Inputs -->
        <div class="form-row">
          <div class="form-group">
            <label>Giá gốc <span class="required">*</span></label>
            <input
              v-model.number="formData.originalPrice"
              type="number"
              class="form-control"
              placeholder="VD: 500000"
              min="0"
              step="1000"
            />
          </div>

          <div class="form-group">
            <label>Giá Flash Sale <span class="required">*</span></label>
            <input
              v-model.number="formData.flashSalePrice"
              type="number"
              class="form-control"
              placeholder="VD: 350000"
              min="0"
              step="1000"
            />
          </div>
        </div>

        <!-- Discount Preview -->
        <div v-if="formData.originalPrice && formData.flashSalePrice" class="discount-preview">
          <span class="discount-label">Giảm giá:</span>
          <span class="discount-value">
            {{ calculateDiscount() }}%
          </span>
        </div>

        <!-- Quantity Inputs -->
        <div class="form-row">
          <div class="form-group">
            <label>Tổng số lượng <span class="required">*</span></label>
            <input
              v-model.number="formData.totalQuantity"
              type="number"
              class="form-control"
              placeholder="VD: 100"
              min="1"
            />
          </div>

          <div class="form-group">
            <label>Số lượng tối đa/người <span class="required">*</span></label>
            <input
              v-model.number="formData.maxQuantityPerUser"
              type="number"
              class="form-control"
              placeholder="VD: 5"
              min="1"
            />
          </div>
        </div>

        <!-- Display Order -->
        <div class="form-group">
          <label>Thứ tự hiển thị</label>
          <input
            v-model.number="formData.displayOrder"
            type="number"
            class="form-control"
            placeholder="VD: 1"
            min="0"
          />
          <small class="form-hint">Số nhỏ hơn sẽ hiển thị trước</small>
        </div>
      </div>

      <div class="modal-footer">
        <button @click="$emit('close')" class="btn-cancel">Hủy</button>
        <button @click="handleSubmit" class="btn-submit" :disabled="submitting || !isFormValid">
          {{ submitting ? 'Đang xử lý...' : (editingProduct ? 'Cập nhật' : 'Thêm vào Flash Sale') }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { getAllProducts, getProductVariants } from '@/api/adminProductAPI'
import { addProductToFlashSale, updateFlashSaleProduct } from '@/api/admin/flashSaleAPI'

export default {
  name: 'AddProductModal',
  props: {
    show: {
      type: Boolean,
      default: false
    },
    flashSaleId: {
      type: Number,
      required: true
    },
    editingProduct: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      products: [],
      variants: [],
      selectedProductId: '',
      submitting: false,
      formData: {
        productVariantId: '',
        originalPrice: null,
        flashSalePrice: null,
        totalQuantity: null,
        maxQuantityPerUser: 1,
        displayOrder: 0
      }
    }
  },
  computed: {
    isFormValid() {
      if (this.editingProduct) {
        return (
          this.formData.originalPrice > 0 &&
          this.formData.flashSalePrice > 0 &&
          this.formData.flashSalePrice < this.formData.originalPrice &&
          this.formData.totalQuantity > 0 &&
          this.formData.maxQuantityPerUser > 0
        )
      }

      return (
        this.formData.productVariantId &&
        this.formData.originalPrice > 0 &&
        this.formData.flashSalePrice > 0 &&
        this.formData.flashSalePrice < this.formData.originalPrice &&
        this.formData.totalQuantity > 0 &&
        this.formData.maxQuantityPerUser > 0
      )
    }
  },
  mounted() {
    if (!this.editingProduct) {
      this.loadProducts()
    } else {
      // Pre-fill form for editing
      this.formData = {
        productVariantId: this.editingProduct.productVariantId,
        originalPrice: this.editingProduct.originalPrice,
        flashSalePrice: this.editingProduct.flashSalePrice,
        totalQuantity: this.editingProduct.totalQuantity,
        maxQuantityPerUser: this.editingProduct.maxQuantityPerUser,
        displayOrder: this.editingProduct.displayOrder || 0
      }
    }
  },
  methods: {
    async loadProducts() {
      try {
        this.products = await getAllProducts()
      } catch (error) {
        console.error('Error loading products:', error)
        alert('Không thể tải danh sách sản phẩm')
      }
    },

    async loadProductVariants() {
      if (!this.selectedProductId) {
        this.variants = []
        return
      }

      try {
        this.variants = await getProductVariants(this.selectedProductId)
        this.formData.productVariantId = ''
      } catch (error) {
        console.error('Error loading variants:', error)
        alert('Không thể tải biến thể sản phẩm')
      }
    },

    calculateDiscount() {
      if (!this.formData.originalPrice || !this.formData.flashSalePrice) return 0
      const discount = ((this.formData.originalPrice - this.formData.flashSalePrice) / this.formData.originalPrice) * 100
      return Math.round(discount)
    },

    async handleSubmit() {
      // Validation
      if (!this.isFormValid) {
        alert('Vui lòng điền đầy đủ thông tin hợp lệ')
        return
      }

      if (this.formData.flashSalePrice >= this.formData.originalPrice) {
        alert('Giá Flash Sale phải nhỏ hơn giá gốc')
        return
      }

      this.submitting = true
      const token = localStorage.getItem('token')

      try {
        const data = {
          productVariantId: this.formData.productVariantId,
          originalPrice: this.formData.originalPrice,
          flashSalePrice: this.formData.flashSalePrice,
          totalQuantity: this.formData.totalQuantity,
          maxQuantityPerUser: this.formData.maxQuantityPerUser,
          displayOrder: this.formData.displayOrder
        }

        if (this.editingProduct) {
          await updateFlashSaleProduct(
            this.flashSaleId,
            this.editingProduct.flashSaleProductId,
            data,
            token
          )
          alert('Cập nhật sản phẩm thành công!')
        } else {
          await addProductToFlashSale(this.flashSaleId, data, token)
          alert('Thêm sản phẩm thành công!')
        }

        this.$emit('success')
      } catch (error) {
        console.error('Error submitting product:', error)
        alert(error.response?.data?.message || 'Có lỗi xảy ra')
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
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
  z-index: 2000;
  padding: 20px;
}

.modal-content {
  background: #fff;
  border-radius: 16px;
  max-width: 700px;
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
  font-weight: 700;
}

.close-btn {
  background: none;
  border: none;
  font-size: 32px;
  cursor: pointer;
  color: #666;
  line-height: 1;
  padding: 0;
  width: 32px;
  height: 32px;
}

.modal-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #1a1a1a;
  font-size: 14px;
}

.required {
  color: #ff4444;
}

.form-control {
  width: 100%;
  padding: 12px;
  border: 1px solid #e5e5e5;
  border-radius: 8px;
  font-size: 14px;
  transition: border-color 0.2s;
}

.form-control:focus {
  outline: none;
  border-color: #1a1a1a;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-hint {
  display: block;
  margin-top: 6px;
  font-size: 12px;
  color: #666;
}

.product-info-display {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 16px;
  background: #f5f5f5;
  border-radius: 8px;
  margin-bottom: 20px;
}

.product-info-display strong {
  font-size: 16px;
  color: #1a1a1a;
}

.variant-badge {
  display: inline-block;
  padding: 6px 12px;
  background: #fff;
  border: 1px solid #e5e5e5;
  border-radius: 6px;
  font-size: 13px;
  color: #666;
  width: fit-content;
}

.discount-preview {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: #fff3e0;
  border-radius: 8px;
  margin-bottom: 20px;
}

.discount-label {
  font-weight: 600;
  color: #666;
}

.discount-value {
  font-size: 20px;
  font-weight: 700;
  color: #ff9800;
}

.modal-footer {
  display: flex;
  gap: 12px;
  padding: 20px 24px;
  border-top: 1px solid #e5e5e5;
}

.btn-cancel,
.btn-submit {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel {
  background: #f5f5f5;
  color: #666;
}

.btn-cancel:hover {
  background: #e5e5e5;
}

.btn-submit {
  background: #1a1a1a;
  color: #fff;
}

.btn-submit:hover:not(:disabled) {
  background: #2a2a2a;
}

.btn-submit:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
  }

  .modal-content {
    max-height: 95vh;
  }
}
</style>
