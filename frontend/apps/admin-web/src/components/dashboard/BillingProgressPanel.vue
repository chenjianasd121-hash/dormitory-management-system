<script setup lang="ts">
import { computed } from 'vue'

import { ACTIVITY_TONE_CLASS } from '../../constants/dashboard'
import type { BillingProgress, WorkActivity } from '../../types/dashboard'
import DashboardPanelHeader from './DashboardPanelHeader.vue'

interface Props {
  progressItems: BillingProgress[]
  activities: WorkActivity[]
}

const props = defineProps<Props>()
const activitiesWithTone = computed(() =>
  props.activities.map((activity) => ({
    ...activity,
    toneClass: ACTIVITY_TONE_CLASS[activity.tone]
  }))
)

function getProgressColor(item: BillingProgress): string {
  return item.tone === 'ACCENT' ? '#ff5725' : '#2176ed'
}
</script>

<template>
  <section class="dashboard-panel billing-panel">
    <DashboardPanelHeader title="费用与抄表进度" :show-action="false" />
    <div class="progress-grid">
      <article v-for="item in progressItems" :key="item.id" class="progress-item">
        <div class="progress-heading">
          <strong>{{ item.label }}</strong>
          <span>{{ item.percentage }}%</span>
        </div>
        <el-progress :percentage="item.percentage" :stroke-width="10" :show-text="false" :color="getProgressColor(item)" />
        <p>{{ item.detail }}</p>
      </article>
    </div>
    <div class="activity-section">
      <DashboardPanelHeader title="近期工作动态" :show-action="false" />
      <ul>
        <li v-for="activity in activitiesWithTone" :key="activity.id">
          <span class="activity-dot" :class="`tone-${activity.toneClass}`" aria-hidden="true"></span>
          <time>{{ activity.occurredAt }}</time>
          <span>{{ activity.description }}</span>
        </li>
      </ul>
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

.progress-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 38px;
  padding: 10px var(--space-5) 15px;
}

.progress-item {
  min-width: 0;
}

.progress-heading {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 8px;
}

.progress-heading strong {
  font-size: var(--font-size-sm);
}

.progress-heading span {
  font-size: var(--font-size-md);
  font-weight: 700;
}

.progress-item p {
  margin: 8px 0 0;
  color: var(--color-text-secondary);
  font-size: var(--font-size-xs);
}

:deep(.el-progress-bar__outer) {
  background: #e7edf3;
}

.activity-section {
  margin: 0 var(--space-5);
  border-top: 1px solid var(--color-border);
}

.activity-section :deep(.panel-header) {
  min-height: 43px;
  padding: 0;
}

.activity-section :deep(h2) {
  font-size: var(--font-size-sm);
}

ul {
  display: grid;
  gap: 8px;
  margin: 0;
  padding: 0 0 var(--space-4);
  list-style: none;
}

li {
  display: grid;
  grid-template-columns: 10px 138px minmax(0, 1fr);
  gap: 12px;
  align-items: center;
  color: #546780;
  font-size: var(--font-size-xs);
  line-height: 1.3;
}

.activity-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
}

.tone-success {
  background: var(--color-success);
}

.tone-info {
  background: var(--color-primary);
}

.tone-muted {
  background: #94a3b5;
}

time {
  color: var(--color-text-tertiary);
  white-space: nowrap;
}

@media (width <= 1080px) {
  .progress-grid {
    gap: var(--space-5);
  }

  li {
    grid-template-columns: 10px 120px minmax(0, 1fr);
  }
}
</style>
