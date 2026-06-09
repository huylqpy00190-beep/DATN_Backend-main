<script setup>
import AdminSidebar from "@/components/admin/AdminSidebar.vue";
import "@/assets/css/dashboard.css";
</script>

<template>
  <div class="admin-layout">
    <AdminSidebar />
    <main class="admin-main-content">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #fafafa;
}

.admin-main-content {
  flex: 1;
  padding: 32px;
  margin-left: 80px;
  background: #fafafa;
  min-height: 100vh;
  transition: margin-left 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

@media (max-width: 991px) {
  .admin-main-content {
    margin-left: 0;
    padding: 20px;
  }
}
</style>
