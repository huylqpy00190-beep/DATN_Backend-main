<template>
  <div class="flash-sale-management">
    <div class="page-header">
      <h1>⚡ Quản Lý Flash Sale</h1>
      <button @click="showCreateModal = true" class="btn-create">
        <i class="fas fa-plus"></i> Tạo Flash Sale
      </button>
    </div>

    <!-- Flash Sale List -->
    <FlashSaleList
      :flashSales="flashSales"
      :loading="loading"
      @create="showCreateModal = true"
      @edit="handleEdit"
      @delete="handleDelete"
      @toggle-enable="handleToggleEnable"
      @view-products="handleViewProducts"
    />

    <!-- Create/Edit Modal -->
    <div v-if="showCreateModal || showEditModal" class="modal-overlay" @click="closeModals">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ showEditModal ? 'Chỉnh Sửa Flash Sale' : 'Tạo Flash Sale Mới' }}</h3>
          <button class="close-btn" @click="closeModals">×</button>
        </div>

        <div class="modal-body">
          <div class="form-group">
            <label>Tên Flash Sale <span class="required">*</span></label>
            <input
              v-model="formData.name"
              type="text"
              class="form-control"
              placeholder="VD: Flash Sale Cuối Tuần"
            />
          </div>

          <div class="form-group">
            <label>Mô tả</label>
            <textarea
              v-model="formData.description"
              class="form-control"
              rows="3"
              placeholder="Mô tả về Flash Sale..."
            ></textarea>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>Thời gian bắt đầu <span class="required">*</span></label>
              <input
                v-model="formData.startTime"
                type="datetime-local"
                class="form-control"
              />
            </div>

            <div class="form-group">
              <label>Thời gian kết thúc <span class="required">*</span></label>
              <input
                v-model="formData.endTime"
                type="datetime-local"
                class="form-control"
              />
            </div>
          </div>

          <div class="form-group">
            <label>Banner Image URL</label>
            <input
              v-model="formData.bannerImage"
              type="text"
              class="form-control"
              placeholder="URL hình ảnh banner"
            />
          </div>
        </div>

        <div class="modal-footer">
          <button @click="closeModals" class="btn-cancel">Hủy</button>
          <button @click="handleSubmit" class="btn-submit" :disabled="submitting">
            {{ submitting ? 'Đang xử lý...' : (showEditModal ? 'Cập nhật' : 'Tạo mới') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import FlashSaleList from '@/components/admin/flashsale/FlashSaleList.vue'
import {
  getAllFlashSales,
  createFlashSale,
  updateFlashSale,
  deleteFlashSale,
  enableFlashSale,
  disableFlashSale
} from '@/api/admin/flashSaleAPI'

export default {
  name: 'FlashSaleManagementView',
  components: {
    FlashSaleList
  },
  data() {
    return {
      flashSales: [],
      loading: false,
      showCreateModal: false,
      showEditModal: false,
      submitting: false,
      editingFlashSale: null,
      formData: {
        name: '',
        description: '',
        startTime: '',
        endTime: '',
        bannerImage: ''
      }
    }
  },
  mounted() {
    this.loadFlashSales()
  },
  methods: {
    async loadFlashSales() {
      this.loading = true
      const token = localStorage.getItem('token')

      try {
        const response = await getAllFlashSales(token)
        this.flashSales = response.data || []
      } catch (error) {
        console.error('Error loading flash sales:', error)
        alert('Không thể tải danh sách Flash Sale')
      } finally {
        this.loading = false
      }
    },

    handleEdit(flashSale) {
      this.editingFlashSale = flashSale
      this.formData = {
        name: flashSale.name,
        description: flashSale.description || '',
        startTime: this.formatDateTimeForInput(flashSale.startTime),
        endTime: this.formatDateTimeForInput(flashSale.endTime),
        bannerImage: flashSale.bannerImage || ''
      }
      this.showEditModal = true
    },

    async handleDelete(flashSale) {
      if (!confirm(`Bạn có chắc muốn xóa Flash Sale "${flashSale.name}"?`)) {
        return
      }

      const token = localStorage.getItem('token')

      try {
        await deleteFlashSale(flashSale.flashSaleId, token)
        alert('Xóa Flash Sale thành công!')
        this.loadFlashSales()
      } catch (error) {
        console.error('Error deleting flash sale:', error)
        alert(error.response?.data?.message || 'Không thể xóa Flash Sale')
      }
    },

    async handleToggleEnable(flashSale) {
      const token = localStorage.getItem('token')

      try {
        if (flashSale.isEnabled) {
          await disableFlashSale(flashSale.flashSaleId, token)
        } else {
          await enableFlashSale(flashSale.flashSaleId, token)
        }
        this.loadFlashSales()
      } catch (error) {
        console.error('Error toggling flash sale:', error)
        alert('Không thể thay đổi trạng thái Flash Sale')
      }
    },

    handleViewProducts(flashSale) {
      this.$router.push(`/admin/flash-sales/${flashSale.flashSaleId}/products`)
    },

    async handleSubmit() {
      // Validation
      if (!this.formData.name || !this.formData.startTime || !this.formData.endTime) {
        alert('Vui lòng điền đầy đủ thông tin bắt buộc')
        return
      }

      if (new Date(this.formData.endTime) <= new Date(this.formData.startTime)) {
        alert('Thời gian kết thúc phải sau thời gian bắt đầu')
        return
      }

      this.submitting = true
      const token = localStorage.getItem('token')

      try {
        const data = {
          name: this.formData.name,
          description: this.formData.description,
          startTime: this.formData.startTime,
          endTime: this.formData.endTime,
          bannerImage: this.formData.bannerImage
        }

        if (this.showEditModal) {
          await updateFlashSale(this.editingFlashSale.flashSaleId, data, token)
          alert('Cập nhật Flash Sale thành công!')
        } else {
          await createFlashSale(data, token)
          alert('Tạo Flash Sale thành công!')
        }

        this.closeModals()
        this.loadFlashSales()
      } catch (error) {
        console.error('Error submitting flash sale:', error)
        alert(error.response?.data?.message || 'Có lỗi xảy ra')
      } finally {
        this.submitting = false
      }
    },

    closeModals() {
      this.showCreateModal = false
      this.showEditModal = false
      this.editingFlashSale = null
      this.formData = {
        name: '',
        description: '',
        startTime: '',
        endTime: '',
        bannerImage: ''
      }
    },

    formatDateTimeForInput(dateTime) {
      if (!dateTime) return ''
      const date = new Date(dateTime)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day}T${hours}:${minutes}`
    }
  }
}
</script>

<style scoped>
.flash-sale-management {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.page-header h1 {
  font-size: 32px;
  font-weight: 700;
  margin: 0;
  color: #1a1a1a;
}

.btn-create {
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
}

.btn-create:hover {
  background: #2a2a2a;
  transform: translateY(-2px);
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
  max-width: 600px;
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

textarea.form-control {
  resize: vertical;
  font-family: inherit;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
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
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .btn-create {
    width: 100%;
    justify-content: center;
  }

  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
