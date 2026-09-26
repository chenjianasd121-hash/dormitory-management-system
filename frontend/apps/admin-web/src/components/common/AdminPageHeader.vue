<script setup lang="ts">
import { Plus } from '@element-plus/icons-vue'

defineProps<{
  title: string
  subtitle: string
  actionLabel: string | null
}>()

defineEmits<{
  action: []
}>()
</script>

<template>
  <header class="page-header">
    <div>
      <h1>{{ title }}</h1>
      <p>{{ subtitle }}</p>
    </div>
    <el-button v-if="actionLabel" type="primary" :icon="Plus" @click="$emit('action')">
      {{ actionLabel }}
    </el-button>
  </header>
</template>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-5);
  min-height: 64px;
}

h1 {
  margin: 0;
  font-size: 26px;
  line-height: 1.25;
}

p {
  margin: 7px 0 0;
  color: var(--color-text-secondary);
  font-size: var(--font-size-sm);
}

@media (width <= 700px) {
  .page-header {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
