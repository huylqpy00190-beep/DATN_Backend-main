import axios from 'axios'

const API_URL = 'http://localhost:8080/api/payment/payos'

/**
 * Tạo payment link với PayOS
 * @param {Object} paymentData - { orderId, amount, description, returnUrl, cancelUrl }
 * @returns {Promise} - { checkoutUrl, paymentLinkId, orderCode, qrCode }
 */
export const createPaymentLink = async (paymentData) => {
  try {
    const response = await axios.post(`${API_URL}/create`, paymentData)
    return response.data
  } catch (error) {
    console.error('Error creating PayOS payment link:', error)
    throw error
  }
}

/**
 * Lấy thông tin payment từ PayOS
 * @param {string|number} orderCode - Mã đơn hàng
 * @returns {Promise} - Payment info
 */
export const getPaymentInfo = async (orderCode) => {
  try {
    const response = await axios.get(`${API_URL}/info/${orderCode}`)
    return response.data
  } catch (error) {
    console.error('Error getting PayOS payment info:', error)
    throw error
  }
}

/**
 * Hủy payment link
 * @param {string|number} orderCode - Mã đơn hàng
 * @param {string} reason - Lý do hủy
 * @returns {Promise}
 */
export const cancelPaymentLink = async (orderCode, reason = 'User cancelled') => {
  try {
    const response = await axios.post(`${API_URL}/cancel/${orderCode}`, null, {
      params: { reason }
    })
    return response.data
  } catch (error) {
    console.error('Error cancelling PayOS payment link:', error)
    throw error
  }
}
