<script setup lang="ts">
import { RefreshRight } from '@element-plus/icons-vue'

interface Props {
  state: 'loading' | 'empty' | 'error'
  message?: string
}

withDefaults(defineProps<Props>(), {
  message: '数据加载失败，请稍后重试'
})

const emit = defineEmits<{
  retry: []
}>()
</script>

<template>
  <div v-if="state === 'loading'" class="loading-layout" aria-label="工作台数据加载中" aria-busy="true">
    <div v-for="card in 4" :key="card" class="skeleton-card"><el-skeleton animated :rows="2" /></div>
    <div class="skeleton-panel"><el-skeleton animated :rows="8" /></div>
    <div class="skeleton-panel"><el-skeleton animated :rows="8" /></div>
  </div>
  <el-empty v-else-if="state === 'empty'" description="暂无水电运营数据" />
  <el-result v-else icon="error" title="加载失败" :sub-title="message">
    <template #extra>
      <el-button type="primary" :icon="RefreshRight" @click="emit('retry')">重新加载</el-button>
    </template>
  </el-result>
</template>

<style scoped>
.loading-layout {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-3);
}

.skeleton-card,
.skeleton-panel {
  padding: var(--space-5);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
}

.skeleton-card {
  height: 132px;
}

.skeleton-panel {
  grid-column: span 2;
  height: 360px;
}

@media (width <= 900px) {
  .loading-layout {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (width <= 600px) {
  .loading-layout {
    grid-template-columns: 1fr;
  }

  .skeleton-panel {
    grid-column: auto;
  }
}
</style>
