<template>
  <div class="admin-empty-state">
    <i class="bi bi-inbox empty-icon"></i>
    <p class="empty-text">Không có dữ liệu</p>
    <button class="refresh-button" @click="$emit('refresh')">
      <i class="bi bi-arrow-clockwise"></i>
      <span>Làm mới</span>
    </button>
  </div>
</template>

<script setup>
defineEmits(['refresh'])
</script>

<style scoped>
.admin-empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 48px 24px;
}

.empty-icon {
  font-size: 64px;
  color: #CBD5E1;
}

.empty-text {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #64748B;
}

.refresh-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: #FFFFFF;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  color: #334155;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s ease;
}

.refresh-button:hover {
  background: #F8FAFC;
  border-color: #CBD5E1;
}

.refresh-button:active {
  transform: scale(0.98);
}
</style>
