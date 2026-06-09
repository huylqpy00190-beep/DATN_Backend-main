<template>
  <span class="status-badge" :class="`status-${type}`">
    {{ label }}
  </span>
</template>

<script setup>
defineProps({
  type: {
    type: String,
    required: true,
    validator: (value) => ['active', 'inactive', 'pending', 'cancelled', 'completed', 'delivered', 'paid', 'unpaid'].includes(value)
  },
  label: {
    type: String,
    required: true
  }
})
</script>

<style scoped>
.status-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
}

.status-active,
.status-completed,
.status-delivered,
.status-paid {
  background: #DCFCE7;
  color: #166534;
}

.status-inactive {
  background: #F1F5F9;
  color: #475569;
}

.status-pending,
.status-unpaid {
  background: #FEF3C7;
  color: #92400E;
}

.status-cancelled {
  background: #FEE2E2;
  color: #991B1B;
}
</style>
