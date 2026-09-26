<script setup lang="ts">
import { computed } from 'vue'

import { PORTAL_STATUS_LABELS } from '../constants/student'
import type { PortalStatus } from '../types/student'

const props = defineProps<{ status: PortalStatus }>()
const statusMeta = computed(() => PORTAL_STATUS_LABELS[props.status])
</script>

<template>
  <span class="portal-status" :class="`is-${statusMeta.tone}`">{{ statusMeta.label }}</span>
</template>

<style scoped>
.portal-status {
  display: inline-flex;
  align-items: center;
  min-height: 27px;
  padding: 0 10px;
  font-size: var(--student-font-xs);
  font-weight: 600;
  border-radius: var(--student-radius-sm);
}

.is-success {
  color: var(--student-success);
  background: var(--student-success-soft);
}

.is-warning {
  color: #d76d00;
  background: var(--student-warning-soft);
}

.is-primary {
  color: var(--student-primary);
  background: var(--student-primary-soft);
}

.is-danger {
  color: var(--student-danger);
  background: var(--student-danger-soft);
}
</style>
