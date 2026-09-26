<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter, type RouteRecordNormalized } from 'vue-router'

const route = useRoute()
const router = useRouter()
const navRoutes = computed<RouteRecordNormalized[]>(() =>
  router
    .getRoutes()
    .filter((record) => typeof record.meta.navOrder === 'number')
    .sort((first, second) => (first.meta.navOrder ?? 0) - (second.meta.navOrder ?? 0))
)
</script>

<template>
  <aside class="student-sidebar">
    <nav aria-label="学生端主导航">
      <RouterLink
        v-for="item in navRoutes"
        :key="String(item.name)"
        :to="item.path"
        class="nav-item"
        :class="{ 'is-active': route.name === item.name }"
      >
        {{ item.meta.navLabel }}
      </RouterLink>
    </nav>
  </aside>
</template>

<style scoped>
.student-sidebar {
  position: sticky;
  top: var(--student-header-height);
  align-self: start;
  width: var(--student-sidebar-width);
  height: calc(100vh - var(--student-header-height));
  padding: var(--student-space-5) var(--student-space-3);
  overflow-y: auto;
  background: var(--student-surface);
  border-right: 1px solid var(--student-border);
}

nav {
  display: grid;
  gap: 3px;
}

.nav-item {
  display: flex;
  align-items: center;
  min-height: 42px;
  padding: 0 var(--student-space-4);
  color: var(--student-text-primary);
  font-size: var(--student-font-sm);
  font-weight: 600;
  text-decoration: none;
  white-space: nowrap;
  border-radius: var(--student-radius-sm);
  transition:
    color 160ms ease,
    background 160ms ease;
}

.nav-item:hover,
.nav-item.is-active {
  color: var(--student-brand);
  background: var(--student-brand-soft);
}

.nav-item.is-active {
  box-shadow: 3px 0 0 var(--student-brand) inset;
}

@media (width <= 760px) {
  .student-sidebar {
    position: sticky;
    top: var(--student-header-height);
    z-index: 10;
    grid-column: 1;
    width: 100%;
    height: auto;
    padding: var(--student-space-2) var(--student-space-3);
    overflow-x: auto;
    border-right: 0;
    border-bottom: 1px solid var(--student-border);
  }

  nav {
    display: flex;
    width: max-content;
  }

  .nav-item {
    min-height: 36px;
    padding: 0 var(--student-space-3);
  }

  .nav-item.is-active {
    box-shadow: 0 -2px 0 var(--student-brand) inset;
  }
}
</style>
