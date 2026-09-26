<script setup lang="ts">
import { ArrowRight } from '@element-plus/icons-vue'

interface Props {
  title: string
  actionLabel?: string
  showAction?: boolean
}

withDefaults(defineProps<Props>(), {
  actionLabel: '查看全部',
  showAction: true
})

const emit = defineEmits<{
  action: []
}>()
</script>

<template>
  <header class="panel-header">
    <div class="panel-heading">
      <h2>{{ title }}</h2>
      <slot name="heading-extra"></slot>
    </div>
    <div class="panel-actions">
      <slot name="actions"></slot>
      <button v-if="showAction" type="button" class="text-action" @click="emit('action')">
        {{ actionLabel }}
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>
  </header>
</template>

<style scoped>
.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  min-height: 48px;
  padding: 0 var(--space-5);
}

.panel-heading,
.panel-actions {
  display: flex;
  align-items: center;
}

.panel-heading {
  gap: var(--space-7);
}

.panel-actions {
  gap: var(--space-4);
}

h2 {
  margin: 0;
  color: var(--color-text-primary);
  font-size: var(--font-size-lg);
  line-height: 1;
}

.text-action {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 0;
  color: var(--color-text-secondary);
  font-size: var(--font-size-xs);
  background: transparent;
  border: 0;
  cursor: pointer;
  transition: color var(--transition-fast);
}

.text-action:hover {
  color: var(--color-primary);
}

.text-action .el-icon {
  font-size: 13px;
}
</style>
