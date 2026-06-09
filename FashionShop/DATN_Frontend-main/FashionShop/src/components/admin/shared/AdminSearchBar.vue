<template>
  <div class="admin-search-bar">
    <i class="bi bi-search search-icon"></i>
    <input
      type="text"
      class="search-input"
      :placeholder="placeholder"
      :value="modelValue"
      @input="$emit('update:modelValue', $event.target.value)"
    />
    <button
      v-if="modelValue"
      class="clear-button"
      @click="$emit('update:modelValue', '')"
    >
      <i class="bi bi-x-lg"></i>
    </button>
  </div>
</template>

<script setup>
defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: 'Tìm kiếm...'
  }
})

defineEmits(['update:modelValue'])
</script>

<style scoped>
.admin-search-bar {
  position: relative;
  display: flex;
  align-items: center;
  min-width: 320px;
  max-width: 400px;
  flex: 1;
  flex-shrink: 0;
}

.search-icon {
  position: absolute;
  left: 16px;
  font-size: 18px;
  color: #9CA3AF;
  pointer-events: none;
}

.search-input {
  width: 100% !important;
  height: 44px !important;
  padding: 0 40px 0 44px !important;
  background: #FFFFFF !important;
  border: 1px solid #E2E8F0 !important;
  border-radius: 8px !important;
  color: #0F172A !important;
  font-size: 14px !important;
  font-weight: 400 !important;
  transition: all 0.15s ease !important;
}

.search-input:hover {
  border-color: #CBD5E1 !important;
}

.search-input:focus {
  outline: none !important;
  border-color: #94A3B8 !important;
  box-shadow: 0 0 0 3px rgba(148, 163, 184, 0.1) !important;
}

.search-input::placeholder {
  color: #9CA3AF !important;
  font-weight: 400 !important;
}

.clear-button {
  position: absolute;
  right: 10px;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #F1F5F9;
  border: none;
  border-radius: 6px;
  color: #64748B;
  cursor: pointer;
  transition: all 0.2s ease;
}

.clear-button:hover {
  background: #E2E8F0;
  color: #475569;
}

.clear-button i {
  font-size: 10px;
}
</style>
