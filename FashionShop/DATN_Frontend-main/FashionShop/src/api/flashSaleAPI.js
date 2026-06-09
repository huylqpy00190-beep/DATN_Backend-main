import axios from 'axios';

const API_BASE = 'http://localhost:8080/api';

// ============================================
// PUBLIC FLASH SALE APIs
// ============================================

/**
 * Get all active flash sales
 * @returns {Promise} List of active flash sales
 */
export const getActiveFlashSales = () =>
  axios.get(`${API_BASE}/public/flash-sales/active`);

/**
 * Get flash sale by ID
 * @param {number} id - Flash sale ID
 * @returns {Promise} Flash sale details
 */
export const getFlashSaleById = (id) =>
  axios.get(`${API_BASE}/public/flash-sales/${id}`);

/**
 * Get products in flash sale
 * @param {number} id - Flash sale ID
 * @returns {Promise} List of flash sale products
 */
export const getFlashSaleProducts = (id) =>
  axios.get(`${API_BASE}/public/flash-sales/${id}/products`);

/**
 * Get flash sale product by ID
 * @param {number} productId - Flash sale product ID
 * @returns {Promise} Flash sale product details
 */
export const getFlashSaleProductById = (productId) =>
  axios.get(`${API_BASE}/public/flash-sales/products/${productId}`);
