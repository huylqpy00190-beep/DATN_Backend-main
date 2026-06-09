import axios from 'axios';

const API_BASE = 'http://localhost:8080/api/admin/flash-sales';

// ============================================
// ADMIN FLASH SALE APIs
// ============================================

/**
 * Get all flash sales (admin view)
 * @param {string} token - JWT token
 * @returns {Promise} List of all flash sales
 */
export const getAllFlashSales = (token) =>
  axios.get(API_BASE, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Get flash sale by ID
 * @param {number} id - Flash sale ID
 * @param {string} token - JWT token
 * @returns {Promise} Flash sale details
 */
export const getFlashSaleById = (id, token) =>
  axios.get(`${API_BASE}/${id}`, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Create new flash sale
 * @param {object} data - Flash sale data
 * @param {string} token - JWT token
 * @returns {Promise} Created flash sale
 */
export const createFlashSale = (data, token) =>
  axios.post(API_BASE, data, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Update flash sale
 * @param {number} id - Flash sale ID
 * @param {object} data - Flash sale data
 * @param {string} token - JWT token
 * @returns {Promise} Updated flash sale
 */
export const updateFlashSale = (id, data, token) =>
  axios.put(`${API_BASE}/${id}`, data, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Delete flash sale
 * @param {number} id - Flash sale ID
 * @param {string} token - JWT token
 * @returns {Promise} Success response
 */
export const deleteFlashSale = (id, token) =>
  axios.delete(`${API_BASE}/${id}`, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Enable flash sale
 * @param {number} id - Flash sale ID
 * @param {string} token - JWT token
 * @returns {Promise} Success message
 */
export const enableFlashSale = (id, token) =>
  axios.patch(`${API_BASE}/${id}/enable`, {}, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Disable flash sale
 * @param {number} id - Flash sale ID
 * @param {string} token - JWT token
 * @returns {Promise} Success message
 */
export const disableFlashSale = (id, token) =>
  axios.patch(`${API_BASE}/${id}/disable`, {}, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Get products in flash sale
 * @param {number} id - Flash sale ID
 * @param {string} token - JWT token
 * @returns {Promise} List of flash sale products
 */
export const getFlashSaleProducts = (id, token) =>
  axios.get(`${API_BASE}/${id}/products`, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Add product to flash sale
 * @param {number} flashSaleId - Flash sale ID
 * @param {object} data - Product data
 * @param {string} token - JWT token
 * @returns {Promise} Created flash sale product
 */
export const addProductToFlashSale = (flashSaleId, data, token) =>
  axios.post(`${API_BASE}/${flashSaleId}/products`, data, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Update flash sale product
 * @param {number} flashSaleId - Flash sale ID
 * @param {number} productId - Flash sale product ID
 * @param {object} data - Product data
 * @param {string} token - JWT token
 * @returns {Promise} Updated flash sale product
 */
export const updateFlashSaleProduct = (flashSaleId, productId, data, token) =>
  axios.put(`${API_BASE}/${flashSaleId}/products/${productId}`, data, {
    headers: { Authorization: `Bearer ${token}` }
  });

/**
 * Remove product from flash sale
 * @param {number} flashSaleId - Flash sale ID
 * @param {number} productId - Flash sale product ID
 * @param {string} token - JWT token
 * @returns {Promise} Success response
 */
export const removeProductFromFlashSale = (flashSaleId, productId, token) =>
  axios.delete(`${API_BASE}/${flashSaleId}/products/${productId}`, {
    headers: { Authorization: `Bearer ${token}` }
  });
