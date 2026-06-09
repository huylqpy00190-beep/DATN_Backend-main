<template>
  <div class="flash-sale-list">
    <div class="list-header">
      <h2>Danh Sách Flash Sale</h2>
    </div>

    <!-- Filter Section -->
    <div class="filter-section">
      <select class="filter-select">
        <option value="">Tất cả trạng thái</option>
        <option value="UPCOMING">Sắp diễn ra</option>
        <option value="ACTIVE">Đang diễn ra</option>
        <option value="ENDED">Đã kết thúc</option>
        <option value="CANCELLED">Đã hủy</option>
      </select>

      <input type="date" class="filter-select" placeholder="Từ ngày" />

      <input type="date" class="filter-select" placeholder="Đến ngày" />

      <button class="btn-refresh" @click="$emit('refresh')">
        <i class="bi bi-arrow-clockwise"></i>
        <span>Làm mới</span>
      </button>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>Đang tải...</p>
    </div>

    <!-- Empty -->
    <div v-else-if="flashSales.length === 0" class="empty-state">
      <div class="empty-icon">📦</div>
      <h3>Chưa có Flash Sale nào</h3>
      <p>Tạo Flash Sale đầu tiên để bắt đầu</p>
    </div>

    <!-- Table -->
    <div v-else class="table-container">
      <table class="flash-sale-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Tên Flash Sale</th>
            <th>Thời gian</th>
            <th>Trạng thái</th>
            <th>Sản phẩm</th>
            <th>Đã bán</th>
            <th>Kích hoạt</th>
            <th>Thao tác</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="flashSale in flashSales" :key="flashSale.flashSaleId">
            <td>{{ flashSale.flashSaleId }}</td>
            <td>
              <div class="flash-sale-name">
                <strong>{{ flashSale.name }}</strong>
                <small>{{ flashSale.description }}</small>
              </div>
            </td>
            <td>
              <div class="time-info">
                <div>Bắt đầu: {{ formatDateTime(flashSale.startTime) }}</div>
                <div>Kết thúc: {{ formatDateTime(flashSale.endTime) }}</div>
              </div>
            </td>
            <td>
              <span :class="['status-badge', getStatusClass(flashSale.status)]">
                {{ getStatusText(flashSale.status) }}
              </span>
            </td>
            <td class="text-center">{{ flashSale.productCount || 0 }}</td>
            <td class="text-center">{{ flashSale.totalSoldQuantity || 0 }}</td>
            <td>
              <label class="toggle-switch">
                <input
                  type="checkbox"
                  :checked="flashSale.isEnabled"
                  @change="$emit('toggle-enable', flashSale)"
                />
                <span class="toggle-slider"></span>
              </label>
            </td>
            <td>
              <div class="action-buttons">
                <button
                  @click="$emit('view-products', flashSale)"
                  class="btn-action btn-view"
                  title="Xem sản phẩm"
                >
                  <i class="fas fa-box"></i>
                </button>
                <button
                  @click="$emit('edit', flashSale)"
                  class="btn-action btn-edit"
                  title="Chỉnh sửa"
                >
                  <i class="fas fa-edit"></i>
                </button>
                <button
                  v-if="canDelete"
                  @click="$emit('delete', flashSale)"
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
import { isSuperAdmin } from '@/utils/auth'

export default {
  name: 'FlashSaleList',
  props: {
    flashSales: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    canDelete() {
      return isSuperAdmin()
    }
  },
  methods: {
    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      const date = new Date(dateTime)
      return date.toLocaleString('vi-VN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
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
.flash-sale-list {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.list-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
}

/* Filter Section */
.filter-section {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: nowrap;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: #FFFFFF;
  border: none;
  overflow: visible;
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

.btn-refresh {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 44px;
  padding: 0 18px;
  background: #FFFFFF;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  color: #334155;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
  flex-shrink: 0;
}

.btn-refresh:hover {
  background: #F8FAFC;
  border-color: #CBD5E1;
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

.table-container {
  overflow-x: auto;
}

.flash-sale-table {
  width: 100%;
  border-collapse: collapse;
}

.flash-sale-table th {
  background: #f5f5f5;
  padding: 12px;
  text-align: left;
  font-weight: 600;
  border-bottom: 2px solid #e5e5e5;
  white-space: nowrap;
}

.flash-sale-table td {
  padding: 12px;
  border-bottom: 1px solid #e5e5e5;
}

.flash-sale-table tr:hover {
  background: #f9f9f9;
}

.flash-sale-name {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.flash-sale-name strong {
  font-size: 14px;
}

.flash-sale-name small {
  font-size: 12px;
  color: #666;
}

.time-info {
  font-size: 12px;
  color: #666;
}

.time-info div {
  margin-bottom: 4px;
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 11px;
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

.text-center {
  text-align: center;
}

.toggle-switch {
  position: relative;
  display: inline-block;
  width: 50px;
  height: 24px;
}

.toggle-switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.toggle-slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #ccc;
  transition: 0.3s;
  border-radius: 24px;
}

.toggle-slider:before {
  position: absolute;
  content: "";
  height: 18px;
  width: 18px;
  left: 3px;
  bottom: 3px;
  background-color: white;
  transition: 0.3s;
  border-radius: 50%;
}

input:checked + .toggle-slider {
  background-color: #4caf50;
}

input:checked + .toggle-slider:before {
  transform: translateX(26px);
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

.btn-view {
  background: #2196f3;
  color: #fff;
}

.btn-view:hover {
  background: #1976d2;
}

.btn-edit {
  background: #ff9800;
  color: #fff;
}

.btn-edit:hover {
  background: #f57c00;
}

.btn-delete {
  background: #f44336;
  color: #fff;
}

.btn-delete:hover {
  background: #d32f2f;
}

@media (max-width: 768px) {
  .list-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .btn-create {
    width: 100%;
    justify-content: center;
  }

  .flash-sale-table {
    font-size: 12px;
  }

  .flash-sale-table th,
  .flash-sale-table td {
    padding: 8px;
  }
}
</style>
