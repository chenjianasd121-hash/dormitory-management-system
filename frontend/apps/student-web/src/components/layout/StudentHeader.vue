<script setup lang="ts">
import { computed } from "vue";
import { useRouter } from "vue-router";
import { Reading, UserFilled } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";

import { useStudentAuthStore } from "../../stores/auth";

const router = useRouter();
const authStore = useStudentAuthStore();
const displayName = computed(
  () => authStore.currentUser?.displayName ?? "同学"
);

async function logout(): Promise<void> {
  try {
    await ElMessageBox.confirm("确定退出学生住宿服务吗？", "退出登录", {
      type: "warning",
      confirmButtonText: "退出登录",
      cancelButtonText: "取消",
    });
    await authStore.logout();
    await router.replace({ name: "StudentLogin" });
  } catch (error: unknown) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error(
        error instanceof Error ? error.message : "退出失败，请重试"
      );
    }
  }
}
</script>

<template>
  <header class="student-header">
    <RouterLink
      class="student-brand"
      :to="{ name: 'StudentHome' }"
      aria-label="返回学生端首页"
    >
      <span class="brand-mark" aria-hidden="true"
        ><el-icon><Reading /></el-icon
      ></span>
      <span><strong>哈基咪大学</strong><small>学生住宿服务</small></span>
    </RouterLink>
    <div class="header-actions">
      <el-dropdown trigger="click">
        <button class="user-button" type="button" aria-label="打开学生用户菜单">
          <el-avatar :size="34">
            <el-icon><UserFilled /></el-icon>
          </el-avatar>
          <span class="user-name">{{ displayName }}</span>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="router.push({ name: 'StudentProfile' })">
              个人资料
            </el-dropdown-item>
            <el-dropdown-item divided @click="logout"
              >退出登录</el-dropdown-item
            >
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<style scoped>
.student-header {
  position: relative;
  z-index: var(--student-z-header);
  display: flex;
  justify-content: space-between;
  align-items: center;
  grid-column: 1 / -1;
  height: var(--student-header-height);
  padding: 0 var(--student-space-7);
  background: var(--student-surface);
  border-bottom: 1px solid var(--student-border);
  box-shadow: var(--student-shadow-header);
}

.student-brand {
  display: flex;
  align-items: center;
  gap: var(--student-space-3);
  color: var(--student-text-primary);
  text-decoration: none;
}

.brand-mark {
  display: grid;
  width: 43px;
  height: 43px;
  color: var(--student-brand);
  place-items: center;
}

.brand-mark .el-icon {
  font-size: 42px;
}

.student-brand > span:last-child {
  display: flex;
  flex-direction: column;
}

.student-brand strong {
  font-family: SimSun, STSong, serif;
  font-size: 22px;
  letter-spacing: 1px;
}

.student-brand small {
  margin-top: 3px;
  color: var(--student-text-tertiary);
  font-size: 10px;
}

.header-actions,
.user-button {
  display: flex;
  align-items: center;
}

.header-actions {
  gap: var(--student-space-4);
}

.user-button {
  gap: var(--student-space-2);
  color: var(--student-text-primary);
  font: inherit;
  background: transparent;
  border: 0;
  cursor: pointer;
}

@media (width <= 640px) {
  .student-header {
    padding: 0 var(--student-space-4);
  }

  .student-brand > span:last-child,
  .user-name {
    display: none;
  }
}
</style>
