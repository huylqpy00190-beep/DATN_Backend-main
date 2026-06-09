<template>
  <div v-if="flashSale" class="flash-sale-banner" @click="goToFlashSale">
    <div class="banner-content">
      <div class="banner-left">
        <div class="flash-icon">⚡</div>
        <div class="banner-text">
          <h2 class="banner-title">{{ flashSale.name }}</h2>
          <p class="banner-description">{{ flashSale.description }}</p>
        </div>
      </div>

      <div class="banner-right">
        <div class="countdown-wrapper">
          <div class="countdown-label">Kết thúc sau:</div>
          <FlashSaleCountdown
            :endTime="flashSale.endTime"
            @ended="handleEnded"
          />
        </div>
        <button class="view-button">Xem ngay</button>
      </div>
    </div>
  </div>
</template>

<script>
import FlashSaleCountdown from './FlashSaleCountdown.vue'

export default {
  name: 'FlashSaleBanner',
  components: {
    FlashSaleCountdown
  },
  props: {
    flashSale: {
      type: Object,
      default: null
    }
  },
  methods: {
    goToFlashSale() {
      if (this.flashSale) {
        this.$router.push(`/flash-sale/${this.flashSale.flashSaleId}`)
      }
    },
    handleEnded() {
      this.$emit('ended')
    }
  }
}
</script>

<style scoped>
.flash-sale-banner {
  background: linear-gradient(135deg, #ff4444 0%, #ff6666 100%);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 32px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 4px 12px rgba(255, 68, 68, 0.3);
}

.flash-sale-banner:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(255, 68, 68, 0.4);
}

.banner-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
}

.banner-left {
  display: flex;
  align-items: center;
  gap: 20px;
  flex: 1;
}

.flash-icon {
  font-size: 48px;
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.banner-text {
  color: #fff;
}

.banner-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px;
  text-transform: uppercase;
}

.banner-description {
  font-size: 16px;
  margin: 0;
  opacity: 0.95;
}

.banner-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 16px;
}

.countdown-wrapper {
  text-align: right;
}

.countdown-label {
  color: #fff;
  font-size: 14px;
  margin-bottom: 8px;
  font-weight: 600;
}

.view-button {
  background: #fff;
  color: #ff4444;
  border: none;
  padding: 12px 32px;
  border-radius: 8px;
  font-weight: 700;
  font-size: 16px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.view-button:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

@media (max-width: 768px) {
  .flash-sale-banner {
    padding: 16px;
  }

  .banner-content {
    flex-direction: column;
    text-align: center;
  }

  .banner-left {
    flex-direction: column;
    text-align: center;
  }

  .flash-icon {
    font-size: 36px;
  }

  .banner-title {
    font-size: 22px;
  }

  .banner-description {
    font-size: 14px;
  }

  .banner-right {
    align-items: center;
    width: 100%;
  }

  .countdown-wrapper {
    text-align: center;
  }

  .view-button {
    width: 100%;
  }
}
</style>
