<template>
  <div class="admin-pagination">
    <div class="pagination-info">
      <span>Hiển thị {{ startItem }}-{{ endItem }} của {{ total }}</span>
    </div>
    <div class="pagination-controls">
      <button
        class="pagination-button"
        :disabled="currentPage === 0"
        @click="$emit('change', currentPage - 1)"
      >
        <i class="bi bi-chevron-left"></i>
        <span>Trước</span>
      </button>

      <div class="pagination-pages">
        <button
          v-for="page in visiblePages"
          :key="page"
          class="pagination-page"
          :class="{ active: page === currentPage + 1 }"
          @click="$emit('change', page - 1)"
        >
          {{ page }}
        </button>
      </div>

      <button
        class="pagination-button"
        :disabled="currentPage + 1 >= totalPages"
        @click="$emit('change', currentPage + 1)"
      >
        <span>Sau</span>
        <i class="bi bi-chevron-right"></i>
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  currentPage: {
    type: Number,
    required: true
  },
  totalPages: {
    type: Number,
    required: true
  },
  total: {
    type: Number,
    required: true
  },
  pageSize: {
    type: Number,
    default: 10
  }
})

defineEmits(['change'])

const startItem = computed(() => {
  return props.currentPage * props.pageSize + 1
})

const endItem = computed(() => {
  return Math.min((props.currentPage + 1) * props.pageSize, props.total)
})

const visiblePages = computed(() => {
  const pages = []
  const maxVisible = 5
  let start = Math.max(1, props.currentPage + 1 - Math.floor(maxVisible / 2))
  let end = Math.min(props.totalPages, start + maxVisible - 1)

  if (end - start + 1 < maxVisible) {
    start = Math.max(1, end - maxVisible + 1)
  }

  for (let i = start; i <= end; i++) {
    pages.push(i)
  }

  return pages
})
</script>

<style scoped>
.admin-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: #FFFFFF;
  border-top: 1px solid #E2E8F0;
}

.pagination-info {
  font-size: 14px;
  color: #64748B;
  font-weight: 500;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination-button {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  background: #FFFFFF;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  color: #334155;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s ease;
}

.pagination-button:hover:not(:disabled) {
  background: #F8FAFC;
  border-color: #CBD5E1;
}

.pagination-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-pages {
  display: flex;
  gap: 4px;
}

.pagination-page {
  width: 36px;
  height: 36px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #FFFFFF;
  border: 1px solid #E2E8F0;
  border-radius: 6px;
  color: #334155;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s ease;
}

.pagination-page:hover {
  background: #F8FAFC;
  border-color: #CBD5E1;
}

.pagination-page.active {
  background: #0F172A;
  border-color: #0F172A;
  color: #FFFFFF;
}
</style>
