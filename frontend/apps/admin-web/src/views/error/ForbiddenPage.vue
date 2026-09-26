<script setup lang="ts"></script>

<template>
  <el-result icon="warning" title="暂无访问权限" sub-title="请联系管理员开通所需权限">
    <template #extra><RouterLink to="/dashboard">返回工作台</RouterLink></template>
  </el-result>
</template>
