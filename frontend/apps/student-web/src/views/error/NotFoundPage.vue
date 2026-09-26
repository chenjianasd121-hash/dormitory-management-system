<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <main class="error-page">
    <el-result icon="warning" title="页面不存在" sub-title="请检查访问地址或返回服务首页">
      <template #extra>
        <el-button type="primary" @click="router.replace({ name: 'StudentHome' })">
          返回首页
        </el-button>
      </template>
    </el-result>
  </main>
</template>

<style scoped>
.error-page {
  display: grid;
  min-height: 100vh;
  background: var(--student-page-background);
  place-items: center;
}
</style>
