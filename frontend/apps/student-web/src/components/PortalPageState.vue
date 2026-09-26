<script setup lang="ts">
import { WarningFilled } from '@element-plus/icons-vue'

defineProps<{
  loading: boolean
  errorMessage: string
}>()

defineEmits<{ retry: [] }>()
</script>

<template>
  <div v-if="loading" v-loading="true" class="portal-state" aria-label="正在加载"></div>
  <el-empty v-else-if="errorMessage" class="portal-state" description="数据暂时无法加载">
    <template #image>
      <el-icon class="state-error-icon"><WarningFilled /></el-icon>
    </template>
    <p class="error-message">{{ errorMessage }}</p>
    <el-button type="primary" @click="$emit('retry')">重新加载</el-button>
  </el-empty>
</template>

<style scoped>
.portal-state {
  min-height: 360px;
  background: var(--student-surface);
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius-lg);
}

.state-error-icon {
  color: var(--student-danger);
  font-size: 56px;
}

.error-message {
  color: var(--student-text-secondary);
  font-size: var(--student-font-sm);
}
</style>
