<template>
  <div class="payos-payment">
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>Đang tạo link thanh toán...</p>
    </div>

    <div v-else-if="error" class="error">
      <i class="fas fa-exclamation-circle"></i>
      <h3>Có lỗi xảy ra</h3>
      <p>{{ error }}</p>
      <button @click="retryPayment" class="btn-retry">Thử lại</button>
    </div>

    <div v-else-if="paymentData" class="payment-success">
      <h3>Quét mã QR để thanh toán</h3>

      <div class="qr-code" v-if="paymentData.qrCode">
        <img :src="paymentData.qrCode" alt="QR Code" />
      </div>

      <div class="payment-info">
        <p><strong>Mã đơn hàng:</strong> {{ paymentData.orderCode }}</p>
        <p><strong>Số tiền:</strong> {{ formatCurrency(amount) }}</p>
      </div>

      <div class="payment-actions">
        <a :href="paymentData.checkoutUrl" target="_blank" class="btn-pay">
          <i class="fas fa-credit-card"></i>
          Thanh toán ngay
        </a>
        <button @click="cancelPayment" class="btn-cancel">
          <i class="fas fa-times"></i>
          Hủy thanh toán
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { createPaymentLink, cancelPaymentLink } from '@/api/user/payosAPI'

export default {
  name: 'PayOSPayment',
  props: {
    orderId: {
      type: Number,
      required: true
    },
    amount: {
      type: Number,
      required: true
    },
    description: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      loading: false,
      error: null,
      paymentData: null
    }
  },
  mounted() {
    this.initPayment()
  },
  methods: {
    async initPayment() {
      this.loading = true
      this.error = null

      try {
        const requestData = {
          orderId: this.orderId,
          amount: this.amount,
          description: this.description || `Thanh toán đơn hàng #${this.orderId}`,
          returnUrl: `${window.location.origin}/payment/success`,
          cancelUrl: `${window.location.origin}/payment/cancelled`
        }

        this.paymentData = await createPaymentLink(requestData)

        // Emit event để parent component biết
        this.$emit('payment-created', this.paymentData)

      } catch (err) {
        this.error = err.response?.data?.error || 'Không thể tạo link thanh toán'
        this.$emit('payment-error', err)
      } finally {
        this.loading = false
      }
    },

    async cancelPayment() {
      if (!confirm('Bạn có chắc muốn hủy thanh toán?')) return

      try {
        await cancelPaymentLink(this.paymentData.orderCode, 'Người dùng hủy')
        this.$emit('payment-cancelled')
        this.$router.push('/orders')
      } catch (err) {
        console.error('Error cancelling payment:', err)
        alert('Không thể hủy thanh toán')
      }
    },

    retryPayment() {
      this.initPayment()
    },

    formatCurrency(value) {
      return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
      }).format(value)
    }
  }
}
</script>

<style scoped>
.payos-payment {
  max-width: 500px;
  margin: 50px auto;
  padding: 30px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.loading {
  padding: 40px 20px;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error {
  padding: 40px 20px;
  color: #e74c3c;
}

.error i {
  font-size: 60px;
  margin-bottom: 20px;
}

.error h3 {
  margin: 10px 0;
  font-size: 24px;
}

.btn-retry {
  margin-top: 20px;
  padding: 10px 30px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
}

.btn-retry:hover {
  background: #2980b9;
}

.payment-success h3 {
  margin-bottom: 30px;
  font-size: 24px;
  color: #2c3e50;
}

.qr-code {
  margin: 30px 0;
}

.qr-code img {
  max-width: 300px;
  height: auto;
  border: 2px solid #ecf0f1;
  border-radius: 8px;
  padding: 10px;
}

.payment-info {
  margin: 30px 0;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  text-align: left;
}

.payment-info p {
  margin: 10px 0;
  font-size: 16px;
}

.payment-actions {
  display: flex;
  gap: 15px;
  justify-content: center;
  margin-top: 30px;
}

.btn-pay,
.btn-cancel {
  padding: 12px 30px;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
}

.btn-pay {
  background: #27ae60;
  color: white;
}

.btn-pay:hover {
  background: #229954;
}

.btn-cancel {
  background: #95a5a6;
  color: white;
}

.btn-cancel:hover {
  background: #7f8c8d;
}
</style>
