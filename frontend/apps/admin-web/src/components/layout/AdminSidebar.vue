<script setup lang="ts">
import { computed, ref, watch, type Component } from 'vue'
import { useRoute, useRouter, type RouteRecordNormalized } from 'vue-router'
import { hasPermission } from '@dorm/shared'
import {
  ArrowDown,
  DataAnalysis,
  House,
  OfficeBuilding,
  Service,
  Setting,
  User
} from '@element-plus/icons-vue'

import { useAuthStore } from '../../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const expandedGroup = ref<string | null>(null)

interface NavigationGroup {
  name: string
  routes: RouteRecordNormalized[]
}

const groupIcons: Record<string, Component> = {
  运营工作台: DataAnalysis,
  人员与权限: User,
  住宿资源: OfficeBuilding,
  住宿业务: House,
  服务运营: Service,
  系统治理: Setting
}

const navGroups = computed<NavigationGroup[]>(() => {
  const records = router
    .getRoutes()
    .filter((record) =>
      typeof record.meta.navOrder === 'number' &&
      hasPermission(authStore.permissions, record.meta.permissions ?? [])
    )
    .sort((first, second) => (first.meta.navOrder ?? 0) - (second.meta.navOrder ?? 0))
  const groups = new Map<string, RouteRecordNormalized[]>()
  for (const record of records) {
    const groupName = record.meta.navGroup ?? '其他'
    const groupRoutes = groups.get(groupName) ?? []
    groupRoutes.push(record)
    groups.set(groupName, groupRoutes)
  }
  return Array.from(groups, ([name, groupRoutes]) => ({ name, routes: groupRoutes }))
})

watch(
  [() => route.name, navGroups],
  () => {
    const currentGroup = navGroups.value.find((group) =>
      group.routes.some((item) => item.name === route.name)
    )
    if (currentGroup) expandedGroup.value = currentGroup.name
  },
  { immediate: true }
)

function isCurrentRoute(item: RouteRecordNormalized): boolean {
  return route.name === item.name
}

function isCurrentGroup(group: NavigationGroup): boolean {
  return group.routes.some(isCurrentRoute)
}

function toggleGroup(name: string): void {
  expandedGroup.value = expandedGroup.value === name ? null : name
}
</script>

<template>
  <aside class="admin-sidebar">
    <div class="sidebar-heading">
      <span>功能导航</span>
      <small>MENU</small>
    </div>

    <nav class="primary-nav" aria-label="管理端主导航">
      <section
        v-for="(group, index) in navGroups"
        :key="group.name"
        class="nav-group"
        :class="{ 'is-current': isCurrentGroup(group) }"
      >
        <button
          class="group-toggle"
          type="button"
          :aria-expanded="expandedGroup === group.name"
          :aria-controls="`nav-group-${index}`"
          @click="toggleGroup(group.name)"
        >
          <el-icon class="group-icon"><component :is="groupIcons[group.name] ?? Setting" /></el-icon>
          <span class="group-label">{{ group.name }}</span>
          <el-icon class="group-chevron" :class="{ 'is-open': expandedGroup === group.name }">
            <ArrowDown />
          </el-icon>
        </button>

        <div v-show="expandedGroup === group.name" :id="`nav-group-${index}`" class="group-children">
          <RouterLink
            v-for="item in group.routes"
            :key="String(item.name)"
            :to="item.path"
            class="nav-item"
            :class="{ 'is-active': isCurrentRoute(item) }"
            :aria-current="isCurrentRoute(item) ? 'page' : undefined"
          >
            <span class="nav-indicator" aria-hidden="true"></span>
            <span>{{ item.meta.navLabel }}</span>
          </RouterLink>
        </div>
      </section>
    </nav>
  </aside>
</template>

<style scoped>
.admin-sidebar {
  position: sticky;
  top: var(--header-height);
  grid-row: 2;
  grid-column: 1;
  align-self: start;
  width: var(--sidebar-width);
  height: calc(100vh - var(--header-height));
  padding: var(--space-6) var(--space-3);
  overflow-y: auto;
  background: var(--color-surface);
  border-right: 1px solid var(--color-border);
}

.sidebar-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 var(--space-3) var(--space-4);
  color: var(--color-text-tertiary);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.sidebar-heading small {
  font-size: 10px;
  font-weight: 500;
  letter-spacing: 1.8px;
}

.primary-nav {
  display: grid;
  gap: var(--space-1);
}

.nav-group {
  min-width: 0;
}

.group-toggle {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  width: 100%;
  min-height: 44px;
  padding: 0 var(--space-3);
  color: var(--color-text-secondary);
  font: inherit;
  font-size: 14px;
  font-weight: 600;
  text-align: left;
  background: transparent;
  border: 0;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: color var(--transition-fast), background var(--transition-fast);
}

.group-toggle:focus-visible {
  outline: 2px solid var(--color-accent);
  outline-offset: 2px;
}

.group-toggle:hover,
.nav-group.is-current .group-toggle {
  color: var(--color-accent);
  background: var(--color-accent-soft);
}

.group-icon {
  flex: none;
  font-size: 18px;
}

.group-label {
  flex: 1;
  min-width: 0;
  white-space: nowrap;
}

.group-chevron {
  flex: none;
  color: var(--color-text-tertiary);
  font-size: 12px;
  transition: transform var(--transition-fast);
}

.group-chevron.is-open {
  transform: rotate(180deg);
}

.group-children {
  display: grid;
  gap: 2px;
  margin: var(--space-1) 0 var(--space-2) 21px;
  padding-left: var(--space-3);
  border-left: 1px solid var(--color-border);
}

.nav-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  min-height: 38px;
  padding: 0 var(--space-3);
  color: var(--color-text-secondary);
  font-size: 13px;
  font-weight: 500;
  text-decoration: none;
  white-space: nowrap;
  border-radius: var(--radius-sm);
  transition: color var(--transition-fast), background var(--transition-fast);
}

.nav-item:focus-visible {
  outline: 2px solid var(--color-accent);
  outline-offset: 2px;
}

.nav-indicator {
  flex: none;
  width: 5px;
  height: 5px;
  background: var(--color-border-strong);
  border-radius: 50%;
}

.nav-item:hover {
  color: var(--color-accent);
  background: #fff8f5;
}

.nav-item.is-active {
  color: var(--color-accent);
  font-weight: 600;
  background: var(--color-accent-soft);
}

.nav-item.is-active .nav-indicator {
  background: var(--color-accent);
}

@media (width <= 980px) {
  .admin-sidebar {
    padding-right: var(--space-2);
    padding-left: var(--space-2);
  }
}
</style>
