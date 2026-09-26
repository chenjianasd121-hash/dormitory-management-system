<script setup lang="ts">
import { computed } from 'vue'

import { STATUS_PRESENTATIONS } from '../../constants/management'
import type { BusinessStatus } from '../../types/management'

const props = defineProps<{
  status: BusinessStatus
  label?: string
}>()

const presentation = computed(() => STATUS_PRESENTATIONS[props.status])
</script>

<template>
  <span class="status-tag" :class="`is-${presentation.tone}`">
    <span class="status-dot" aria-hidden="true"></span>
    {{ props.label ?? presentation.label }}
  </span>
</template>

<style scoped>
.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 28px;
  padding: 0 10px;
  font-size: var(--font-size-xs);
  font-weight: 600;
  white-space: nowrap;
  border-radius: var(--radius-xs);
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.is-success {
  color: var(--color-success);
  background: var(--color-success-soft);
}

.is-success .status-dot {
  background: var(--color-success);
}

.is-warning {
  color: #d76d00;
  background: var(--color-warning-soft);
}

.is-warning .status-dot {
  background: var(--color-warning);
}

.is-danger {
  color: var(--color-danger);
  background: var(--color-danger-soft);
}

.is-danger .status-dot {
  background: var(--color-danger);
}

.is-primary {
  color: var(--color-primary);
  background: var(--color-primary-soft);
}

.is-primary .status-dot {
  background: var(--color-primary);
}

.is-info {
  color: var(--color-text-secondary);
  background: var(--color-surface-muted);
}

.is-info .status-dot {
  background: var(--color-text-tertiary);
}
</style>
