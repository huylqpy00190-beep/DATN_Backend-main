<template>
  <div class="admin-table-container">
    <div class="admin-table-wrapper">
      <table class="admin-table">
      <thead>
        <tr>
          <th
            v-for="column in columns"
            :key="column.key"
            :style="{ width: column.width, minWidth: column.minWidth }"
            :class="{ 'sortable': column.sortable }"
            @click="column.sortable ? handleSort(column.key) : null"
          >
            <div class="th-content">
              <span>{{ column.label }}</span>
              <i v-if="column.sortable && sortBy === column.key"
                 :class="sortDirection === 'asc' ? 'bi bi-arrow-up' : 'bi bi-arrow-down'"
                 class="sort-icon"></i>
            </div>
          </th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="loading">
          <td :colspan="columns.length" class="loading-state">
            <div class="spinner"></div>
            <span>Đang tải dữ liệu...</span>
          </td>
        </tr>
        <tr v-else-if="data.length === 0">
          <td :colspan="columns.length" class="empty-state">
            <slot name="empty">
              <AdminEmptyState @refresh="$emit('refresh')" />
            </slot>
          </td>
        </tr>
        <tr v-else v-for="(row, index) in data" :key="row[rowKey] || index">
          <td v-for="column in columns" :key="column.key">
            <slot :name="`cell-${column.key}`" :row="row" :value="row[column.key]">
              {{ row[column.key] }}
            </slot>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import AdminEmptyState from './AdminEmptyState.vue'

const props = defineProps({
  columns: {
    type: Array,
    required: true
  },
  data: {
    type: Array,
    required: true
  },
  loading: {
    type: Boolean,
    default: false
  },
  rowKey: {
    type: String,
    default: 'id'
  }
})

const emit = defineEmits(['sort', 'refresh'])

const sortBy = ref(null)
const sortDirection = ref('asc')

function handleSort(key) {
  if (sortBy.value === key) {
    sortDirection.value = sortDirection.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortBy.value = key
    sortDirection.value = 'asc'
  }
  emit('sort', { key, direction: sortDirection.value })
}
</script>

<style scoped>
.admin-table-container {
  border-radius: 12px;
  border: 1px solid #E2E8F0;
  background: #FFFFFF;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.admin-table-wrapper {
  overflow-x: auto;
  overflow-y: visible;
}

/* Hide all scrollbars */
.admin-table-wrapper::-webkit-scrollbar {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
}

.admin-table-wrapper {
  -ms-overflow-style: none !important;
  scrollbar-width: none !important;
}

.admin-table {
  width: 100%;
  min-width: 800px; /* Minimum width to trigger scroll */
  border-collapse: collapse;
  background: #FFFFFF;
}

.admin-table thead {
  background: #F8FAFC;
  height: 48px;
}

.admin-table thead th {
  padding: 0 16px;
  text-align: left;
  font-size: 14px;
  font-weight: 600;
  color: #334155;
  border-bottom: 1px solid #E2E8F0;
  white-space: nowrap;
}

.admin-table thead th.sortable {
  cursor: pointer;
  user-select: none;
}

.admin-table thead th.sortable:hover {
  background: #F1F5F9;
}

.th-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sort-icon {
  font-size: 12px;
  color: #64748B;
}

.admin-table tbody tr {
  height: 56px;
  background: #FFFFFF;
  transition: background-color 0.15s ease;
}

.admin-table tbody tr:hover {
  background: #F1F5F9;
}

.admin-table tbody tr:not(:last-child) {
  border-bottom: 1px solid #E2E8F0;
}

.admin-table tbody td {
  padding: 0 16px;
  color: #0F172A;
  vertical-align: middle;
  font-size: 14px;
}

.loading-state,
.empty-state {
  text-align: center;
  padding: 48px 24px !important;
  color: #64748B;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #E2E8F0;
  border-top-color: #334155;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
