<template>
  <!-- Force reload v3 - No outer frame -->
  <div class="admin-filters-container">
    <slot></slot>
  </div>
</template>

<script setup>
// This is a wrapper component for consistent filter styling
</script>

<style scoped>
.admin-filters-container {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: nowrap;
  background: transparent !important;
  border: none !important;
  padding: 0 !important;
  margin-bottom: 0 !important;
  overflow: visible !important;
  box-shadow: none !important;
  outline: none !important;
}

/* Hide all scrollbars */
.admin-filters-container::-webkit-scrollbar {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
}

.admin-filters-container {
  -ms-overflow-style: none !important;
  scrollbar-width: none !important;
}

/* Filter Row */
.admin-filters-container :deep(.filter-row) {
  margin-bottom: 20px;
}

.admin-filters-container :deep(.filter-row:last-child) {
  margin-bottom: 0;
}

/* Filter Label */
.admin-filters-container :deep(.filter-label) {
  display: block;
  margin-bottom: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* Filter Grid Layouts */
.admin-filters-container :deep(.filter-grid-2) {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.admin-filters-container :deep(.filter-grid-3) {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 16px;
}

.admin-filters-container :deep(.filter-grid-4) {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr 1fr;
  gap: 16px;
}

/* Filter Group */
.admin-filters-container :deep(.filter-group) {
  display: flex;
  flex-direction: column;
}

/* Form Inputs */
.admin-filters-container :deep(.filter-input),
.admin-filters-container :deep(.form-input),
.admin-filters-container :deep(input[type="text"]),
.admin-filters-container :deep(input[type="number"]),
.admin-filters-container :deep(input[type="date"]) {
  width: 180px !important;
  min-width: 180px !important;
  max-width: 180px !important;
  height: 44px !important;
  padding: 0 14px !important;
  background: #FFFFFF !important;
  border: 2px solid #E5E7EB !important;
  border-radius: 12px !important;
  color: #0F172A !important;
  font-size: 14px !important;
  font-weight: 400 !important;
  font-family: Inter, "Segoe UI", Roboto, sans-serif !important;
  transition: all 0.2s ease !important;
}

.admin-filters-container :deep(.filter-input:focus),
.admin-filters-container :deep(.form-input:focus),
.admin-filters-container :deep(input:focus) {
  outline: none !important;
  background: #FFFFFF !important;
  border-color: #0F172A !important;
  box-shadow: 0 0 0 3px rgba(15, 23, 42, 0.08) !important;
}

.admin-filters-container :deep(.filter-input:hover),
.admin-filters-container :deep(.form-input:hover),
.admin-filters-container :deep(input:hover) {
  border-color: #D1D5DB !important;
  background-color: #FAFAFA !important;
}

.admin-filters-container :deep(.filter-input::placeholder),
.admin-filters-container :deep(.form-input::placeholder),
.admin-filters-container :deep(input::placeholder) {
  color: #9ca3af !important;
}

/* Select Inputs */
.admin-filters-container :deep(select.filter-input),
.admin-filters-container :deep(select.form-input),
.admin-filters-container :deep(select) {
  width: 180px !important;
  min-width: 180px !important;
  max-width: 180px !important;
  height: 44px !important;
  padding: 0 36px 0 14px !important;
  background: #FFFFFF !important;
  border: 2px solid #E5E7EB !important;
  border-radius: 12px !important;
  color: #0F172A !important;
  font-size: 14px !important;
  font-weight: 400 !important;
  font-family: Inter, "Segoe UI", Roboto, sans-serif !important;
  cursor: pointer !important;
  appearance: none !important;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='%230F172A' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpolyline points='6 9 12 15 18 9'%3E%3C/polyline%3E%3C/svg%3E") !important;
  background-repeat: no-repeat !important;
  background-position: right 14px center !important;
  background-size: 14px !important;
  transition: all 0.2s ease !important;
}

.admin-filters-container :deep(select:hover) {
  border-color: #D1D5DB !important;
  background-color: #FAFAFA !important;
}

.admin-filters-container :deep(select:focus) {
  outline: none !important;
  border-color: #0F172A !important;
  box-shadow: 0 0 0 3px rgba(15, 23, 42, 0.08) !important;
}

/* Range Inputs */
.admin-filters-container :deep(.range-inputs) {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-filters-container :deep(.range-separator) {
  color: #6b7280;
  font-size: 13px;
  font-weight: 600;
}

/* Date Range Inputs */
.admin-filters-container :deep(.date-range-inputs) {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-filters-container :deep(.date-separator) {
  color: #6b7280;
  font-size: 13px;
  font-weight: 600;
}

.admin-filters-container :deep(.date-input) {
  flex: 1;
}

/* Status Checkboxes */
.admin-filters-container :deep(.status-checkboxes) {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 12px;
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1.5px solid #e5e7eb;
}

.admin-filters-container :deep(.status-checkbox) {
  display: flex;
  align-items: center;
  gap: 10px;
}

.admin-filters-container :deep(.status-checkbox input[type='checkbox']) {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #3b82f6;
  border-radius: 4px;
}

.admin-filters-container :deep(.checkbox-label) {
  font-size: 14px;
  color: #374151;
  font-weight: 500;
  cursor: pointer;
  margin: 0;
  user-select: none;
}

/* Filter Actions */
.admin-filters-container :deep(.filter-actions) {
  display: flex;
  gap: 12px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e5e7eb;
}

/* Filter Buttons */
.admin-filters-container :deep(.filter-btn),
.admin-filters-container :deep(button) {
  height: 44px !important;
  padding: 0 20px !important;
  border-radius: 12px !important;
  font-size: 14px !important;
  font-weight: 500 !important;
  cursor: pointer !important;
  transition: all 0.2s ease !important;
  border: 2px solid #E5E7EB !important;
  display: inline-flex !important;
  align-items: center !important;
  gap: 8px !important;
}

.admin-filters-container :deep(.filter-btn-primary) {
  background: #0F172A !important;
  color: #ffffff !important;
  border-color: #0F172A !important;
}

.admin-filters-container :deep(.filter-btn-primary:hover) {
  background: #1E293B !important;
  border-color: #1E293B !important;
}

.admin-filters-container :deep(.filter-btn-secondary),
.admin-filters-container :deep(.admin-btn-ghost) {
  background: #FFFFFF !important;
  color: #0F172A !important;
  border: 2px solid #E5E7EB !important;
}

.admin-filters-container :deep(.filter-btn-secondary:hover),
.admin-filters-container :deep(.admin-btn-ghost:hover) {
  background: #FAFAFA !important;
  border-color: #D1D5DB !important;
}

/* Responsive */
@media (max-width: 1024px) {
  .admin-filters-container :deep(.filter-grid-4) {
    grid-template-columns: 1fr 1fr;
  }

  .admin-filters-container :deep(.filter-grid-3) {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 768px) {
  .admin-filters-container {
    padding: 16px;
  }

  .admin-filters-container :deep(.filter-grid-2),
  .admin-filters-container :deep(.filter-grid-3),
  .admin-filters-container :deep(.filter-grid-4) {
    grid-template-columns: 1fr;
  }

  .admin-filters-container :deep(.range-inputs),
  .admin-filters-container :deep(.date-range-inputs) {
    flex-direction: column;
    align-items: stretch;
  }

  .admin-filters-container :deep(.status-checkboxes) {
    grid-template-columns: 1fr 1fr;
  }

  .admin-filters-container :deep(.filter-actions) {
    flex-direction: column;
  }

  .admin-filters-container :deep(.filter-btn) {
    width: 100%;
    justify-content: center;
  }
}
</style>
