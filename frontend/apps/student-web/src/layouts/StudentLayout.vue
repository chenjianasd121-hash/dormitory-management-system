<script setup lang="ts">
import StudentHeader from '../components/layout/StudentHeader.vue'
import StudentSidebar from '../components/layout/StudentSidebar.vue'
</script>

<template>
  <div class="student-shell">
    <StudentHeader />
    <StudentSidebar />
    <main class="student-main"><RouterView /></main>
  </div>
</template>

<style scoped>
.student-shell {
  display: grid;
  grid-template-rows: var(--student-header-height) 1fr;
  grid-template-columns: var(--student-sidebar-width) minmax(0, 1fr);
  min-height: 100vh;
  background: var(--student-page-background);
}

.student-main {
  min-width: 0;
}

@media (width <= 760px) {
  .student-shell {
    grid-template-rows: var(--student-header-height) auto 1fr;
    grid-template-columns: minmax(0, 1fr);
  }

  .student-main {
    grid-row: 3;
  }
}
</style>
