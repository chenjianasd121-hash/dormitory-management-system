<script setup lang="ts">
import { WarningFilled } from '@element-plus/icons-vue'

import type { UtilityAlert } from '../../types/dashboard'
import DashboardPanelHeader from './DashboardPanelHeader.vue'
import StatusTag from './StatusTag.vue'

interface Props {
  alerts: UtilityAlert[]
  processingId: string | null
}

defineProps<Props>()

const emit = defineEmits<{
  viewAll: []
  view: [alert: UtilityAlert]
  handle: [alert: UtilityAlert]
}>()
</script>

<template>
  <section class="dashboard-panel alert-panel">
    <DashboardPanelHeader title="实时异常" @action="emit('viewAll')" />
    <div class="alert-list">
      <article v-for="alert in alerts" :key="alert.id" class="alert-row">
        <span class="alert-icon" :class="`severity-${alert.severity.toLowerCase()}`" aria-hidden="true">
          <el-icon><WarningFilled /></el-icon>
        </span>
        <div class="alert-copy">
          <strong>{{ alert.title }}</strong>
          <p>{{ alert.description }}</p>
        </div>
        <time>{{ alert.occurredAtLabel }}</time>
        <StatusTag :severity="alert.severity" />
        <el-button
          v-if="alert.canHandle"
          type="primary"
          :loading="processingId === alert.id"
          @click="emit('handle', alert)"
        >
          立即处理
        </el-button>
        <el-button v-else plain @click="emit('view', alert)">查看</el-button>
      </article>
    </div>
  </section>
</template>

<style scoped>
.dashboard-panel {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.alert-list {
  padding: 0 var(--space-5);
}

.alert-row {
  display: grid;
  grid-template-columns: 28px minmax(0, 1fr) 78px 68px 78px;
  gap: var(--space-4);
  align-items: center;
  min-height: 76px;
  border-top: 1px solid var(--color-border);
  transition: background var(--transition-fast);
}

.alert-row:hover {
  background: #fbfcfe;
}

.alert-icon {
  display: grid;
  width: 26px;
  height: 26px;
  color: #fff;
  border-radius: 50%;
  place-items: center;
}

.alert-icon .el-icon {
  font-size: 16px;
}

.severity-high {
  background: var(--color-danger);
}

.severity-medium {
  background: var(--color-warning);
}

.severity-review {
  background: var(--color-primary);
}

.alert-copy {
  min-width: 0;
}

.alert-copy strong {
  display: block;
  overflow: hidden;
  color: var(--color-text-primary);
  font-size: var(--font-size-sm);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.alert-copy p {
  margin: 5px 0 0;
  overflow: hidden;
  color: var(--color-text-secondary);
  font-size: var(--font-size-xs);
  text-overflow: ellipsis;
  white-space: nowrap;
}

time {
  color: var(--color-text-secondary);
  font-size: var(--font-size-xs);
  white-space: nowrap;
}

.el-button {
  width: 76px;
  height: 32px;
  padding: 0;
  border-radius: var(--radius-xs);
}

@media (width <= 1180px) {
  .alert-row {
    grid-template-columns: 26px minmax(0, 1fr) 62px 72px;
    gap: var(--space-2);
  }

  time {
    display: none;
  }
}
</style>
