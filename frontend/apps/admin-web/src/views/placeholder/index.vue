<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const pageTitle = computed(() => route.meta.title)

function handleBack(): void {
  void router.push({ name: 'UtilitiesDashboard' })
}
</script>

<template>
  <section class="placeholder-page">
    <div class="placeholder-card">
      <h1>{{ pageTitle }}</h1>
      <p>该业务页面已预留路由结构，当前交付聚焦水电运营工作台。</p>
      <el-button type="primary" :icon="ArrowLeft" @click="handleBack">返回工作台</el-button>
    </div>
  </section>
</template>

<style scoped>
.placeholder-page {
  display: grid;
  min-height: calc(100vh - var(--header-height));
  padding: var(--space-8);
  place-items: center;
}

.placeholder-card {
  width: min(100%, 560px);
  padding: 48px;
  text-align: center;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}

h1 {
  margin: 0 0 var(--space-3);
}

p {
  margin: 0 0 var(--space-6);
  color: var(--color-text-secondary);
}
</style>
