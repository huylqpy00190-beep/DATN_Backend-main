<script setup>
import { computed, ref } from "vue";
import { useRouter } from "vue-router";
import { getStoredRole, isSuperAdmin } from "@/utils/auth";

const router = useRouter();
const currentRole = computed(() => getStoredRole());
const showAttributeSubmenu = ref(false);

const menuItems = computed(() => {
  const baseItems = [
    { label: "Dashboard", icon: "bi bi-grid-1x2", to: "/admin/dashboard" },
    { label: "Người dùng", icon: "bi bi-people", to: "/admin/users" },
    { label: "Sản phẩm", icon: "bi bi-box-seam", to: "/admin/product" },
    { label: "Đơn hàng", icon: "bi bi-receipt", to: "/admin/order" },
  ];

  // Thêm menu cho SUPER_ADMIN
  if (isSuperAdmin(currentRole.value)) {
    return [
      ...baseItems,
      {
        label: "Đánh giá",
        icon: "bi bi-star",
        to: "/admin/review"
      },
      {
        label: "Flash Sale",
        icon: "bi bi-lightning-charge",
        to: "/admin/flash-sales"
      },
      {
        label: "Mã giảm giá",
        icon: "bi bi-ticket-perforated",
        to: "/admin/discount",
        superAdminOnly: true
      },
      {
        label: "Khuyến mãi",
        icon: "bi bi-megaphone",
        to: "/admin/promotion",
        superAdminOnly: true
      },
      {
        label: "Thuộc tính",
        icon: "bi bi-sliders",
        hasSubmenu: true,
        superAdminOnly: true,
        submenu: [
          { label: "Màu sắc", icon: "bi bi-palette", to: "/admin/attribute/colors" },
          { label: "Kích thước", icon: "bi bi-rulers", to: "/admin/attribute/sizes" },
        ]
      },
      {
        label: "Tồn kho",
        icon: "bi bi-boxes",
        to: "/admin/inventory",
        superAdminOnly: true
      },
    ];
  }

  // Menu cho ADMIN
  return [
    ...baseItems,
    {
      label: "Đánh giá",
      icon: "bi bi-star",
      to: "/admin/review"
    },
    {
      label: "Flash Sale",
      icon: "bi bi-lightning-charge",
      to: "/admin/flash-sales"
    },
  ];
});

const roleLabel = computed(() =>
  isSuperAdmin(currentRole.value) ? "SUPER ADMIN" : "ADMIN"
);

function goLogout() {
  router.push("/logout");
}

function goToHome() {
  router.push("/");
}

function toggleAttributeSubmenu() {
  showAttributeSubmenu.value = !showAttributeSubmenu.value;
}
</script>

<template>
  <aside class="admin-sidebar">
    <div class="brand-section">
      <a href="/" @click.prevent="goToHome" class="brand-link">
        <img src="@/assets/img/logo.png" alt="B'Lex Logo" height="50" />
      </a>
      <span class="role-badge">{{ roleLabel }}</span>
    </div>

    <nav class="menu-section">
      <template v-for="item in menuItems" :key="item.label">
        <!-- Menu có submenu -->
        <div v-if="item.hasSubmenu" class="menu-item-wrapper">
          <div
            class="menu-item"
            :class="{
              'super-admin-item': item.superAdminOnly,
              'has-submenu': true,
              'submenu-open': showAttributeSubmenu
            }"
            @click="toggleAttributeSubmenu"
          >
            <i :class="item.icon"></i>
            <span>{{ item.label }}</span>
            <i class="bi bi-chevron-down submenu-arrow"></i>
          </div>

          <!-- Submenu -->
          <transition name="submenu">
            <div v-if="showAttributeSubmenu" class="submenu">
              <router-link
                v-for="subitem in item.submenu"
                :key="subitem.to"
                :to="subitem.to"
                class="submenu-item"
              >
                <i :class="subitem.icon"></i>
                <span>{{ subitem.label }}</span>
              </router-link>
            </div>
          </transition>
        </div>

        <!-- Menu thường -->
        <router-link
          v-else
          :to="item.to"
          class="menu-item"
          :class="{ 'super-admin-item': item.superAdminOnly }"
        >
          <i :class="item.icon"></i>
          <span>{{ item.label }}</span>
        </router-link>
      </template>
    </nav>

    <div class="action-section">
      <button @click="goToHome" class="outline-action">
        <i class="bi bi-arrow-left"></i>
        <span>Trang chủ</span>
      </button>
      <button @click="goLogout" class="solid-action">
        <i class="bi bi-box-arrow-right"></i>
        <span>Đăng xuất</span>
      </button>
    </div>
  </aside>
</template>

<style scoped>
.admin-sidebar {
  position: fixed;
  left: 0;
  top: 0;
  width: 80px;
  height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  background: #ffffff;
  border-right: 1px solid #e5e5e5;
  padding: 28px 10px;
  gap: 32px;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.05);
  z-index: 1000;
  overflow-y: auto;
  overflow-x: hidden;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.admin-sidebar:hover {
  width: 280px;
  padding: 28px 20px;
}

.brand-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-items: flex-start;
  padding-bottom: 20px;
  border-bottom: 1px solid #e5e5e5;
  overflow: hidden;
}

.brand-link {
  display: inline-flex;
  align-items: center;
  transition: opacity 0.2s ease;
  min-width: 40px;
}

.brand-link img {
  transition: all 0.3s ease;
}

.admin-sidebar:not(:hover) .brand-link img {
  width: 40px !important;
  height: 40px !important;
}

.brand-link:hover {
  opacity: 0.7;
}

.role-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8px 14px;
  border-radius: 8px;
  background: #f8f8f8;
  color: #1a1a1a;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  border: 1px solid #e5e5e5;
  white-space: nowrap;
  opacity: 1;
  transition: opacity 0.3s ease;
}

.admin-sidebar:not(:hover) .role-badge {
  opacity: 0;
  pointer-events: none;
}

.menu-section {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.menu-item-wrapper {
  display: flex;
  flex-direction: column;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border-radius: 10px;
  color: #4a4a4a;
  text-decoration: none;
  border: 1px solid transparent;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 600;
  font-size: 15px;
  position: relative;
  cursor: pointer;
  overflow: hidden;
  white-space: nowrap;
}

.menu-item span {
  opacity: 1;
  transition: opacity 0.3s ease;
}

.admin-sidebar:not(:hover) .menu-item span {
  opacity: 0;
  width: 0;
  overflow: hidden;
}

.menu-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(26, 26, 26, 0.05), transparent);
  transform: translateX(-100%);
  transition: transform 0.6s ease;
}

.menu-item:hover::before {
  transform: translateX(100%);
}

.menu-item i {
  font-size: 20px;
  width: 24px;
  min-width: 24px;
  text-align: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  color: #4a4a4a;
}

.menu-item:hover {
  background: #f8f8f8;
  color: #1a1a1a;
  border-color: #e5e5e5;
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.menu-item:hover i {
  transform: scale(1.15) rotate(5deg);
  color: #1a1a1a;
}

.menu-item.router-link-active {
  background: linear-gradient(135deg, #1a1a1a 0%, #2a2a2a 100%);
  color: #ffffff;
  border: 1px solid #1a1a1a;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  font-weight: 700;
  transform: translateX(6px);
}

.menu-item.router-link-active i {
  color: #ffffff;
  animation: bounce 0.6s ease;
}

@keyframes bounce {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

.menu-item.router-link-active::after {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 70%;
  background: #ffffff;
  border-radius: 0 4px 4px 0;
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

/* Submenu styles */
.menu-item.has-submenu {
  justify-content: space-between;
}

.submenu-arrow {
  font-size: 14px !important;
  width: auto !important;
  min-width: auto !important;
  margin-left: auto;
  transition: transform 0.3s ease, opacity 0.3s ease;
  color: #4a4a4a;
  opacity: 1;
}

.admin-sidebar:not(:hover) .submenu-arrow {
  opacity: 0;
}

.menu-item:hover .submenu-arrow {
  color: #1a1a1a;
  opacity: 1;
}

.menu-item.submenu-open .submenu-arrow {
  transform: rotate(180deg);
}

.submenu {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding-left: 20px;
  margin-top: 6px;
  margin-bottom: 6px;
}

.submenu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  color: #666666;
  text-decoration: none;
  transition: all 0.25s ease;
  font-weight: 500;
  font-size: 14px;
  background: #f8f8f8;
  border: 1px solid #f0f0f0;
}

.submenu-item i {
  font-size: 18px;
  width: 20px;
  text-align: center;
  color: #666666;
}

.submenu-item:hover {
  background: #f0f0f0;
  color: #1a1a1a;
  border-color: #e5e5e5;
}

.submenu-item:hover i {
  color: #1a1a1a;
}

.submenu-item.router-link-active {
  background: #1a1a1a;
  color: #ffffff;
  font-weight: 600;
  border-color: #1a1a1a;
}

.submenu-item.router-link-active i {
  color: #ffffff;
}

/* Submenu transition */
.submenu-enter-active,
.submenu-leave-active {
  transition: all 0.3s ease;
  overflow: hidden;
}

.submenu-enter-from,
.submenu-leave-to {
  opacity: 0;
  max-height: 0;
}

.submenu-enter-to,
.submenu-leave-from {
  opacity: 1;
  max-height: 200px;
}

.action-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-top: 20px;
  border-top: 1px solid #e5e5e5;
  overflow: hidden;
}

.outline-action,
.solid-action {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  width: 100%;
  border-radius: 10px;
  padding: 13px 16px;
  font-weight: 600;
  font-size: 14px;
  border: 2px solid #1a1a1a;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  white-space: nowrap;
}

.outline-action span,
.solid-action span {
  opacity: 1;
  transition: opacity 0.3s ease;
}

.admin-sidebar:not(:hover) .outline-action span,
.admin-sidebar:not(:hover) .solid-action span {
  opacity: 0;
  width: 0;
  overflow: hidden;
}

.outline-action i,
.solid-action i {
  min-width: 18px;
}

.outline-action {
  background: #ffffff;
  color: #1a1a1a;
}

.outline-action:hover {
  background: #f8f8f8;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.solid-action {
  background: #1a1a1a;
  color: #ffffff;
  border-color: #1a1a1a;
}

.solid-action:hover {
  background: #2a2a2a;
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
}

@media (max-width: 991px) {
  .admin-sidebar {
    position: relative;
    width: 100%;
    height: auto;
    min-height: auto;
    padding: 20px;
    border-right: none;
    border-bottom: 1px solid #e5e5e5;
  }

  .menu-item:hover {
    transform: translateX(0);
  }
}
</style>
