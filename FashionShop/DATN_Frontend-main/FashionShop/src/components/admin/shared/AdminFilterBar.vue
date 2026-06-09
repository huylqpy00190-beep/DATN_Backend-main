<template>
  <!-- Force reload v3 - No outer frame -->
  <div class="admin-filter-bar">
    <slot></slot>
  </div>
</template>

<style>
/* Non-scoped to ensure higher specificity for filter inputs */
.admin-filter-bar {
  display: flex;
  gap: 12px;
  flex-wrap: nowrap;
  align-items: center;
  overflow: visible !important;
  padding: 0 !important;
  flex: 1;
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
  outline: none !important;
}

.admin-filter-bar * {
  border: none !important;
  outline: none !important;
}

/* Hide all scrollbars */
.admin-filter-bar::-webkit-scrollbar {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
}

.admin-filter-bar {
  -ms-overflow-style: none !important;
  scrollbar-width: none !important;
}

/* ===== SELECT INPUTS ===== */
.admin-filter-bar :deep(select),
.admin-filter-bar :deep(.filter-select),
.admin-filter-bar > select {
  min-width: 180px !important;
  height: 44px !important;
  padding: 0 14px !important;
  background: #FFFFFF !important;
  border: 1px solid #E5E7EB !important;
  border-radius: 12px !important;
  color: #0F172A !important;
  font-size: 14px !important;
  font-weight: 400 !important;
  cursor: pointer !important;
  transition: all 0.15s ease !important;
  appearance: none !important;
  -webkit-appearance: none !important;
  -moz-appearance: none !important;
  flex-shrink: 0 !important;
  box-shadow: none !important;
  outline: none !important;
}

.admin-filter-bar :deep(select:hover),
.admin-filter-bar :deep(.filter-select:hover),
.admin-filter-bar > select:hover {
  border-color: #D1D5DB !important;
}

.admin-filter-bar :deep(select:focus),
.admin-filter-bar :deep(.filter-select:focus),
.admin-filter-bar > select:focus {
  outline: none !important;
  border-color: #9CA3AF !important;
  box-shadow: 0 0 0 3px rgba(156, 163, 175, 0.1) !important;
}

.admin-filter-bar :deep(select:disabled),
.admin-filter-bar :deep(.filter-select:disabled),
.admin-filter-bar > select:disabled {
  background-color: #F1F5F9;
  border-color: #E2E8F0;
  color: #94A3B8;
  cursor: not-allowed;
  opacity: 0.6;
}

/* ===== TEXT & DATE INPUTS ===== */
.admin-filter-bar :deep(input[type="text"]),
.admin-filter-bar :deep(input[type="date"]),
.admin-filter-bar :deep(input[type="datetime-local"]),
.admin-filter-bar :deep(input[type="number"]),
.admin-filter-bar :deep(.filter-input),
.admin-filter-bar > input[type="text"],
.admin-filter-bar > input[type="date"],
.admin-filter-bar > input[type="datetime-local"],
.admin-filter-bar > input[type="number"] {
  min-width: 180px !important;
  height: 44px !important;
  padding: 0 14px !important;
  background: #FFFFFF !important;
  border: 1px solid #E5E7EB !important;
  border-radius: 12px !important;
  color: #0F172A !important;
  font-size: 14px !important;
  font-weight: 400 !important;
  transition: all 0.15s ease !important;
  flex-shrink: 0 !important;
  box-shadow: none !important;
  outline: none !important;
}

.admin-filter-bar :deep(input[type="text"]:hover),
.admin-filter-bar :deep(input[type="date"]:hover),
.admin-filter-bar :deep(input[type="datetime-local"]:hover),
.admin-filter-bar :deep(input[type="number"]:hover),
.admin-filter-bar :deep(.filter-input:hover),
.admin-filter-bar > input:hover {
  border-color: #D1D5DB !important;
}

.admin-filter-bar :deep(input[type="text"]:focus),
.admin-filter-bar :deep(input[type="date"]:focus),
.admin-filter-bar :deep(input[type="datetime-local"]:focus),
.admin-filter-bar :deep(input[type="number"]:focus),
.admin-filter-bar :deep(.filter-input:focus),
.admin-filter-bar > input:focus {
  outline: none !important;
  border-color: #9CA3AF !important;
  box-shadow: 0 0 0 3px rgba(156, 163, 175, 0.1) !important;
}

.admin-filter-bar :deep(input::placeholder),
.admin-filter-bar > input::placeholder {
  color: #9CA3AF;
  font-weight: 400;
}

/* ===== BUTTONS IN FILTER BAR ===== */
.admin-filter-bar :deep(button),
.admin-filter-bar :deep(.filter-button),
.admin-filter-bar > button {
  height: 44px !important;
  padding: 0 18px !important;
  background: #FFFFFF !important;
  border: 1px solid #E2E8F0 !important;
  border-radius: 8px !important;
  color: #334155 !important;
  font-size: 14px !important;
  font-weight: 600 !important;
  cursor: pointer !important;
  transition: all 0.15s ease !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  gap: 8px !important;
  flex-shrink: 0 !important;
}

.admin-filter-bar :deep(button:hover),
.admin-filter-bar :deep(.filter-button:hover),
.admin-filter-bar > button:hover {
  background: #F8FAFC !important;
  border-color: #CBD5E1 !important;
}

.admin-filter-bar :deep(button.admin-btn-primary),
.admin-filter-bar > button.admin-btn-primary {
  background: #0F172A !important;
  border-color: #0F172A !important;
  color: #FFFFFF !important;
}

.admin-filter-bar :deep(button.admin-btn-primary:hover),
.admin-filter-bar > button.admin-btn-primary:hover {
  background: #1E293B !important;
  border-color: #1E293B !important;
}

/* ===== DATEPICKER WRAPPER ===== */
.admin-filter-bar :deep(.vue3-datepicker),
.admin-filter-bar :deep(.date-input) {
  min-width: 160px;
  flex-shrink: 0;
}

.admin-filter-bar :deep(.vue3-datepicker input) {
  min-width: 160px;
  height: 42px;
  padding: 0 14px;
  background: #F8FAFC;
  border: 1.5px solid #E2E8F0;
  border-radius: 10px;
  color: #1E293B;
  font-size: 14px;
  font-weight: 500;
}

/* ===== RESPONSIVE ===== */
@media (max-width: 768px) {
  .admin-filter-bar {
    flex-wrap: wrap;
  }

  .admin-filter-bar :deep(select),
  .admin-filter-bar :deep(input),
  .admin-filter-bar > select,
  .admin-filter-bar > input {
    min-width: 140px;
  }
}
</style>
