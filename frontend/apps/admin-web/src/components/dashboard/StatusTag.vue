<script setup lang="ts">
import { computed } from 'vue'

import { ALERT_SEVERITY_PRESENTATION } from '../../constants/dashboard'
import type { AlertSeverity } from '../../types/dashboard'

interface Props {
  severity: AlertSeverity
}

const props = defineProps<Props>()
const presentation = computed(() => ALERT_SEVERITY_PRESENTATION[props.severity])
</script>

<template>
  <span class="status-tag" :class="`tone-${presentation.tone}`">{{ presentation.label }}</span>
</template>

<style scoped>
.status-tag {
  display: inline-flex;
  justify-content: center;
  align-items: center;
  min-width: 58px;
  height: 30px;
  padding: 0 10px;
  font-size: var(--font-size-xs);
  white-space: nowrap;
  border-radius: var(--radius-xs);
}

.tone-danger {
  color: var(--color-danger);
  background: var(--color-danger-soft);
}

.tone-warning {
  color: #f07b00;
  background: var(--color-warning-soft);
}

.tone-info {
  color: var(--color-primary);
  background: var(--color-primary-soft);
}
</style>
