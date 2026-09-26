<script setup lang="ts">
import AdminHeader from '../components/layout/AdminHeader.vue'
import AdminSidebar from '../components/layout/AdminSidebar.vue'
</script>

<template>
  <div class="admin-shell">
    <AdminHeader />
    <AdminSidebar />
    <main class="admin-main">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.admin-shell {
  display: grid;
  grid-template-rows: var(--header-height) 1fr;
  grid-template-columns: var(--sidebar-width) minmax(0, 1fr);
  min-height: 100vh;
  background: var(--color-page-background);
}

.admin-main {
  grid-row: 2;
  grid-column: 2;
  min-width: 0;
}

@media (width <= 980px) {
  .admin-shell {
    --sidebar-width: 210px;
  }
}
</style>
