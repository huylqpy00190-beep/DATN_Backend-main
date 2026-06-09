<template>
  <div class="flash-sale-page">
    <Header />

    <div class="container">
      <!-- Flash Sale Banner -->
      <FlashSaleBanner
        v-if="activeFlashSales.length > 0"
        :flashSale="activeFlashSales[0]"
        @ended="loadFlashSales"
      />

      <!-- Flash Sales List -->
      <div class="flash-sales-section">
        <h1 class="section-title">⚡ Flash Sale Đang Diễn Ra</h1>

        <!-- Loading State -->
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải Flash Sale...</p>
        </div>

        <!-- Empty State -->
        <div v-else-if="activeFlashSales.length === 0" class="empty-state">
          <div class="empty-icon">📦</div>
          <h3>Chưa có Flash Sale nào</h3>
          <p>Vui lòng quay lại sau để không bỏ lỡ các chương trình Flash Sale hấp dẫn!</p>
        </div>

        <!-- Flash Sales Grid -->
        <div v-else class="flash-sales-grid">
          <div
            v-for="flashSale in activeFlashSales"
            :key="flashSale.flashSaleId"
            class="flash-sale-item"
            @click="goToDetail(flashSale.flashSaleId)"
          >
            <div class="flash-sale-header">
              <h2 class="flash-sale-name">{{ flashSale.name }}</h2>
              <span class="status-badge active">ĐANG DIỄN RA</span>
            </div>

            <p class="flash-sale-description">{{ flashSale.description }}</p>

            <div class="flash-sale-stats">
              <div class="stat-item">
                <span class="stat-label">Sản phẩm:</span>
                <span class="stat-value">{{ flashSale.productCount }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">Đã bán:</span>
                <span class="stat-value">{{ flashSale.totalSoldQuantity }}</span>
              </div>
            </div>

            <div class="countdown-section">
              <span class="countdown-label">Kết thúc sau:</span>
              <FlashSaleCountdown
                :endTime="flashSale.endTime"
                @ended="loadFlashSales"
              />
            </div>

            <button class="view-detail-btn">Xem chi tiết</button>
          </div>
        </div>
      </div>
    </div>

    <Footer />
  </div>
</template>

<script>
import Header from '@/components/user/Header.vue'
import Footer from '@/components/user/Footer.vue'
import FlashSaleBanner from '@/components/user/FlashSaleBanner.vue'
import FlashSaleCountdown from '@/components/user/FlashSaleCountdown.vue'
import { getActiveFlashSales } from '@/api/flashSaleAPI'

export default {
  name: 'FlashSaleView',
  components: {
    Header,
    Footer,
    FlashSaleBanner,
    FlashSaleCountdown
  },
  data() {
    return {
      activeFlashSales: [],
      loading: false,
      error: null
    }
  },
  mounted() {
    this.loadFlashSales()
  },
  methods: {
    async loadFlashSales() {
      this.loading = true
      this.error = null

      try {
        const response = await getActiveFlashSales()
        this.activeFlashSales = response.data || []
      } catch (error) {
        console.error('Error loading flash sales:', error)
        this.error = 'Không thể tải danh sách Flash Sale'
      } finally {
        this.loading = false
      }
    },
    goToDetail(flashSaleId) {
      this.$router.push(`/flash-sale/${flashSaleId}`)
    }
  }
}
</script>

<style scoped>
.flash-sale-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.flash-sales-section {
  margin-top: 32px;
}

.section-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 24px;
  color: #1a1a1a;
}

.loading-state {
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

.empty-state {
  text-align: center;
  padding: 80px 20px;
  background: #fff;
  border-radius: 16px;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-state h3 {
  font-size: 24px;
  margin-bottom: 8px;
  color: #1a1a1a;
}

.empty-state p {
  color: #666;
  font-size: 16px;
}

.flash-sales-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 24px;
}

.flash-sale-item {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.flash-sale-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.15);
}

.flash-sale-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.flash-sale-name {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
  flex: 1;
}

.status-badge {
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
}

.status-badge.active {
  background: #4caf50;
  color: #fff;
}

.flash-sale-description {
  color: #666;
  font-size: 14px;
  margin-bottom: 16px;
  line-height: 1.5;
}

.flash-sale-stats {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  padding: 12px;
  background: #f9f9f9;
  border-radius: 8px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 12px;
  color: #666;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
}

.countdown-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 16px;
}

.countdown-label {
  font-size: 14px;
  color: #666;
  font-weight: 600;
}

.view-detail-btn {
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

.view-detail-btn:hover {
  background: #2a2a2a;
}

@media (max-width: 768px) {
  .container {
    padding: 16px;
  }

  .section-title {
    font-size: 24px;
  }

  .flash-sales-grid {
    grid-template-columns: 1fr;
  }

  .flash-sale-header {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
