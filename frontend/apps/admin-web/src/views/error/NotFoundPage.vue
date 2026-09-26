<script setup lang="ts"></script>

<template>
  <el-result icon="info" title="页面不存在" sub-title="您访问的地址可能已变更">
    <template #extra><RouterLink to="/dashboard">返回工作台</RouterLink></template>
  </el-result>
</template>
