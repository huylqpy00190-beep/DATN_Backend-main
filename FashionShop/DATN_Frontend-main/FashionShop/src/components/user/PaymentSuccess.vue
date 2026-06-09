<template>
  <div class="payment-result success">
    <div class="icon">
      <i class="fas fa-check-circle"></i>
    </div>
    <h1>Thanh toán thành công!</h1>
    <p>Đơn hàng của bạn đã được thanh toán thành công.</p>

    <div class="order-info" v-if="orderCode">
      <p><strong>Mã giao dịch:</strong> {{ orderCode }}</p>
    </div>

    <div class="actions">
      <router-link to="/user/order-management" class="btn btn-primary">
        <i class="fas fa-list"></i>
        Xem đơn hàng
      </router-link>
      <router-link to="/" class="btn btn-secondary">
        <i class="fas fa-home"></i>
        Về trang chủ
      </router-link>
    </div>
  </div>
</template>

<script>
import { removeCartItem } from '@/api/user/cartAPI'

export default {
  name: 'PaymentSuccess',
  data() {
    return {
      orderCode: null
    }
  },
  async mounted() {
    // Lấy orderCode từ URL params
    this.orderCode = this.$route.query.orderCode

    // Update payment status nếu có orderCode
    if (this.orderCode) {
      try {
        await fetch(`http://localhost:8080/api/payment/payos/update-status/${this.orderCode}`, {
          method: 'POST',
          headers: {
            'Authorization': 'Bearer ' + localStorage.getItem('token')
          }
        })
        console.log('Đã cập nhật trạng thái thanh toán')
      } catch (error) {
        console.error('Lỗi khi cập nhật trạng thái:', error)
      }
    }

    // Xử lý xóa cart items sau khi thanh toán thành công
    try {
      const cartDetails = localStorage.getItem('payosCartDetails')
      if (cartDetails) {
        const items = JSON.parse(cartDetails)

        // Xóa từng item trong cart
        for (const item of items) {
          await removeCartItem(item.cartDetailId)
        }

        // Xóa localStorage sau khi đã xóa cart
        localStorage.removeItem('payosCartDetails')
        localStorage.removeItem('payosOrderId')
        localStorage.removeItem('cartDetails')

        console.log('Đã xóa giỏ hàng sau thanh toán thành công')
      }
    } catch (error) {
      console.error('Lỗi khi xóa giỏ hàng:', error)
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

.success .icon {
  color: #27ae60;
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
}

.btn-primary {
  background: #3498db;
  color: white;
}

.btn-primary:hover {
  background: #2980b9;
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-secondary:hover {
  background: #7f8c8d;
}
</style>
