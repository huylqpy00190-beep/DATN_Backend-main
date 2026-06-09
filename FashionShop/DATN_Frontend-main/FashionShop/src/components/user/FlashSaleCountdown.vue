<template>
  <div class="flash-sale-countdown">
    <div class="countdown-item">
      <span class="countdown-value">{{ hours }}</span>
      <span class="countdown-label">Giờ</span>
    </div>
    <span class="countdown-separator">:</span>
    <div class="countdown-item">
      <span class="countdown-value">{{ minutes }}</span>
      <span class="countdown-label">Phút</span>
    </div>
    <span class="countdown-separator">:</span>
    <div class="countdown-item">
      <span class="countdown-value">{{ seconds }}</span>
      <span class="countdown-label">Giây</span>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FlashSaleCountdown',
  props: {
    endTime: {
      type: String,
      required: true
    }
  },
  data() {
    return {
      now: Date.now(),
      interval: null
    }
  },
  computed: {
    timeRemaining() {
      const end = new Date(this.endTime).getTime()
      const remaining = Math.max(0, end - this.now)
      return remaining
    },
    hours() {
      return String(Math.floor(this.timeRemaining / (1000 * 60 * 60))).padStart(2, '0')
    },
    minutes() {
      return String(Math.floor((this.timeRemaining % (1000 * 60 * 60)) / (1000 * 60))).padStart(2, '0')
    },
    seconds() {
      return String(Math.floor((this.timeRemaining % (1000 * 60)) / 1000)).padStart(2, '0')
    }
  },
  mounted() {
    this.startCountdown()
  },
  beforeUnmount() {
    this.stopCountdown()
  },
  methods: {
    startCountdown() {
      this.interval = setInterval(() => {
        this.now = Date.now()
        if (this.timeRemaining === 0) {
          this.$emit('ended')
          this.stopCountdown()
        }
      }, 1000)
    },
    stopCountdown() {
      if (this.interval) {
        clearInterval(this.interval)
        this.interval = null
      }
    }
  }
}
</script>

<style scoped>
.flash-sale-countdown {
  display: flex;
  align-items: center;
  gap: 8px;
  font-family: 'Courier New', monospace;
}

.countdown-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: #1a1a1a;
  color: #fff;
  padding: 8px 12px;
  border-radius: 8px;
  min-width: 50px;
}

.countdown-value {
  font-size: 24px;
  font-weight: 700;
  line-height: 1;
}

.countdown-label {
  font-size: 10px;
  margin-top: 4px;
  opacity: 0.8;
}

.countdown-separator {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
}

@media (max-width: 768px) {
  .countdown-item {
    padding: 6px 10px;
    min-width: 45px;
  }

  .countdown-value {
    font-size: 20px;
  }

  .countdown-separator {
    font-size: 20px;
  }
}
</style>
