import axios from 'axios';

const API_BASE = 'http://localhost:8080/api/user/flash-sales';

// ============================================
// USER FLASH SALE APIs
// ============================================

/**
 * Purchase flash sale product
 * @param {object} data - Purchase data { flashSaleProductId, quantity }
 * @param {string} token - JWT token
 * @returns {Promise} Purchase response with order details
 */
export const purchaseFlashSaleProduct = (data, token) =>
  axios.post(`${API_BASE}/purchase`, data, {
    headers: { Authorization: `Bearer ${token}` }
  });
