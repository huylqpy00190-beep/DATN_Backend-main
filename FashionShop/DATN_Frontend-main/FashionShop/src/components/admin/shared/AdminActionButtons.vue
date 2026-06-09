<template>
  <div class="admin-action-buttons">
    <button
      v-if="showView"
      class="action-button action-view"
      :title="viewTitle"
      @click="$emit('view')"
    >
      <i class="bi bi-eye"></i>
    </button>

    <button
      v-if="showEdit"
      class="action-button action-edit"
      :title="editTitle"
      @click="$emit('edit')"
    >
      <i class="bi bi-pencil"></i>
    </button>

    <button
      v-if="showDelete"
      class="action-button action-delete"
      :title="deleteTitle"
      @click="$emit('delete')"
    >
      <i class="bi bi-trash"></i>
    </button>

    <slot></slot>
  </div>
</template>

<script setup>
defineProps({
  showView: {
    type: Boolean,
    default: false
  },
  showEdit: {
    type: Boolean,
    default: true
  },
  showDelete: {
    type: Boolean,
    default: true
  },
  viewTitle: {
    type: String,
    default: 'Xem chi tiết'
  },
  editTitle: {
    type: String,
    default: 'Chỉnh sửa'
  },
  deleteTitle: {
    type: String,
    default: 'Xóa'
  }
})

defineEmits(['view', 'edit', 'delete'])
</script>

<style scoped>
.admin-action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
}

.action-button {
  width: 36px;
  height: 36px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #F8FAFC;
  border: 1px solid #E2E8F0;
  border-radius: 6px;
  color: #334155;
  cursor: pointer;
  transition: all 0.15s ease;
}

.action-button:hover {
  background: #F1F5F9;
  border-color: #CBD5E1;
}

.action-button:active {
  transform: scale(0.95);
}

.action-button i {
  font-size: 14px;
}

.action-view:hover {
  background: #DBEAFE;
  border-color: #93C5FD;
  color: #1E40AF;
}

.action-edit:hover {
  background: #FEF3C7;
  border-color: #FCD34D;
  color: #92400E;
}

.action-delete:hover {
  background: #FEE2E2;
  border-color: #FCA5A5;
  color: #991B1B;
}
</style>
