<script setup>
import { useRoute, useRouter } from "vue-router";
import { onMounted } from "vue";
import { canAccessAdmin, getAdminHome } from "@/utils/auth";

const route = useRoute();
const router = useRouter();

onMounted(() => {
  const token = route.query.token;
  const role = route.query.role;

  if (token && role) {
    const ttl = 2 * 60 * 60 * 1000;
    localStorage.setItem("token", token);
    localStorage.setItem("role", role);
    localStorage.setItem("tokenExpiresAt", String(Date.now() + ttl));

    if (canAccessAdmin(role)) {
      router.push(getAdminHome(role));
    } else {
      router.push("/");
    }
  } else {
    router.push("/login");
  }
});
</script>

<template>
  <div class="text-center mt-5">
    <h4>Đang xử lý đăng nhập Google...</h4>
  </div>
</template>
