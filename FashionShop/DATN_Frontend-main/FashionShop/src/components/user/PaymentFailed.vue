<template>
  <div class="payment-result failed">
    <div class="icon">
      <i class="fas fa-times-circle"></i>
    </div>
    <h1>Thanh toán thất bại</h1>
    <p>Đã có lỗi xảy ra trong quá trình thanh toán. Vui lòng thử lại.</p>

    <div class="order-info" v-if="orderCode">
      <p><strong>Mã giao dịch:</strong> {{ orderCode }}</p>
    </div>

    <div class="actions">
      <button @click="retryPayment" class="btn btn-primary">
        <i class="fas fa-redo"></i>
        Thử lại
      </button>
      <router-link to="/orders" class="btn btn-secondary">
        <i class="fas fa-list"></i>
        Xem đơn hàng
      </router-link>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PaymentFailed',
  data() {
    return {
      orderCode: null
    }
  },
  mounted() {
    this.orderCode = this.$route.query.orderCode
  },
  methods: {
    retryPayment() {
      // Quay lại trang thanh toán
      this.$router.push('/orders')
    }
  }
}
</script>

<style scoped>
.payment-result {
  max-width: 600px;
  margin: 80px auto;
  padding: 60px 40px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.failed .icon {
  color: #e74c3c;
  font-size: 80px;
  margin-bottom: 30px;
}

.payment-result h1 {
  font-size: 32px;
  margin-bottom: 15px;
  color: #2c3e50;
}

.payment-result p {
  font-size: 18px;
  color: #7f8c8d;
  margin-bottom: 30px;
}

.order-info {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  margin: 30px 0;
}

.order-info p {
  margin: 0;
  font-size: 16px;
  color: #2c3e50;
}

.actions {
  display: flex;
  gap: 15px;
  justify-content: center;
  margin-top: 40px;
}

.btn {
  padding: 14px 30px;
  border-radius: 8px;
  text-decoration: none;
  font-size: 16px;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  transition: all 0.3s ease;
  border: none;
  cursor: pointer;
}

.btn-primary {
  background: #e74c3c;
  color: white;
}

.btn-primary:hover {
  background: #c0392b;
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-secondary:hover {
  background: #7f8c8d;
}
</style>
