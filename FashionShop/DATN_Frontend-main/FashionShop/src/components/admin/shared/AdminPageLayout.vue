<template>
  <section class="admin-page-layout">
    <!-- FORCE RELOAD v5 - Added sticky filter panel -->
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-info">
        <p class="page-label">ADMIN DASHBOARD</p>
        <h2 class="page-title">{{ title }}</h2>
        <p class="page-description">{{ description }}</p>
      </div>
      <div class="header-actions">
        <slot name="header-actions"></slot>
      </div>
    </div>

    <!-- Search & Filter Panel -->
    <div class="filter-panel">
      <AdminSearchBar
        v-if="showSearch"
        v-model="searchModel"
        :placeholder="searchPlaceholder"
        @update:modelValue="$emit('update:search', $event)"
      />

      <AdminFilterBar v-if="$slots.filters">
        <slot name="filters"></slot>
      </AdminFilterBar>
    </div>

    <!-- Table Section -->
    <div class="table-section">
      <div class="table-header" v-if="showTableHeader">
        <div class="table-info">
          <h3 class="table-title">{{ tableTitle }}</h3>
          <p class="table-count">{{ total }} {{ itemName }}</p>
        </div>
        <div class="table-actions">
          <slot name="table-actions"></slot>
        </div>
      </div>

      <AdminTable
        :columns="columns"
        :data="data"
        :loading="loading"
        :row-key="rowKey"
        @sort="$emit('sort', $event)"
        @refresh="$emit('refresh')"
      >
        <template v-for="(_, name) in $slots" #[name]="slotData">
          <slot :name="name" v-bind="slotData"></slot>
        </template>
      </AdminTable>

      <AdminPagination
        v-if="showPagination && totalPages > 1"
        :current-page="currentPage"
        :total-pages="totalPages"
        :total="total"
        :page-size="pageSize"
        @change="$emit('page-change', $event)"
      />
    </div>

    <!-- Modals & Dialogs -->
    <slot name="modals"></slot>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import AdminTable from './AdminTable.vue'
import AdminSearchBar from './AdminSearchBar.vue'
import AdminFilterBar from './AdminFilterBar.vue'
import AdminPagination from './AdminPagination.vue'

const props = defineProps({
  // Page Header
  title: {
    type: String,
    required: true
  },
  description: {
    type: String,
    default: ''
  },

  // Search
  showSearch: {
    type: Boolean,
    default: true
  },
  search: {
    type: String,
    default: ''
  },
  searchPlaceholder: {
    type: String,
    default: 'Tìm kiếm...'
  },

  // Table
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
  },

  // Table Header
  showTableHeader: {
    type: Boolean,
    default: true
  },
  tableTitle: {
    type: String,
    default: 'Danh sách'
  },
  total: {
    type: Number,
    default: 0
  },
  itemName: {
    type: String,
    default: 'mục'
  },

  // Pagination
  showPagination: {
    type: Boolean,
    default: true
  },
  currentPage: {
    type: Number,
    default: 0
  },
  totalPages: {
    type: Number,
    default: 0
  },
  pageSize: {
    type: Number,
    default: 10
  }
})

const emit = defineEmits(['update:search', 'sort', 'refresh', 'page-change'])

const searchModel = computed({
  get: () => props.search,
  set: (value) => emit('update:search', value)
})
</script>

<style scoped>
.admin-page-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: relative;
  min-height: 100vh;
}

/* Page Header */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  padding: 24px;
  background: #FFFFFF;
  border-radius: 12px;
  border: 1px solid #E2E8F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.header-info {
  flex: 1;
}

.page-label {
  margin: 0 0 8px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.1em;
  color: #64748B;
  text-transform: uppercase;
}

.page-title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 800;
  color: #0F172A;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #64748B;
  line-height: 1.6;
}

.header-actions {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
}

/* Header Action Buttons */
.header-actions :deep(button),
.header-actions :deep(.admin-btn) {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 44px;
  padding: 0 18px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
}

.header-actions :deep(.admin-btn-ghost) {
  background: #FFFFFF !important;
  border: 1px solid #E2E8F0 !important;
  color: #334155 !important;
}

.header-actions :deep(.admin-btn-ghost:hover) {
  background: #F8FAFC !important;
  border-color: #CBD5E1 !important;
}

.header-actions :deep(.admin-btn-primary) {
  background: #0F172A !important;
  border: 1px solid #0F172A !important;
  color: #FFFFFF !important;
}

.header-actions :deep(.admin-btn-primary:hover) {
  background: #1E293B !important;
  border-color: #1E293B !important;
}

/* Filter Panel */
.filter-panel {
  position: -webkit-sticky !important;
  position: sticky !important;
  top: 0 !important;
  z-index: 100 !important;
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 16px 20px !important;
  margin: 0 0 20px 0 !important;
  background: #FFFFFF !important;
  border: none !important;
  overflow: visible !important;
  box-shadow: none !important;
  outline: none !important;
  border-radius: 0 !important;
}

/* Hide all scrollbars */
.filter-panel::-webkit-scrollbar {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
}

.filter-panel {
  -ms-overflow-style: none !important;
  scrollbar-width: none !important;
}

/* Table Section */
.table-section {
  background: #FFFFFF;
  border-radius: 12px;
  border: 1px solid #E2E8F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #E2E8F0;
}

.table-info {
  flex: 1;
}

.table-title {
  margin: 0 0 4px;
  font-size: 18px;
  font-weight: 700;
  color: #0F172A;
}

.table-count {
  margin: 0;
  font-size: 14px;
  color: #64748B;
}

.table-actions {
  display: flex;
  gap: 8px;
}

/* Responsive */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
  }

  .filter-container {
    flex-direction: column;
    align-items: stretch;
  }

  .table-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
