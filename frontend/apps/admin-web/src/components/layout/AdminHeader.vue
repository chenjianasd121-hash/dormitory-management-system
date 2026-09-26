<script setup lang="ts">
import { computed } from "vue";
import { useRouter } from "vue-router";
import { Reading, UserFilled } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";

import { useAuthStore } from "../../stores/auth";

const router = useRouter();
const authStore = useAuthStore();

const displayName = computed(
  () => authStore.currentUser?.displayName ?? "管理员"
);

async function handleLogout(): Promise<void> {
  try {
    await ElMessageBox.confirm("确定要退出当前管理账号吗？", "退出登录", {
      type: "warning",
      confirmButtonText: "退出登录",
      cancelButtonText: "取消",
    });
    await authStore.logout();
    await router.replace({ name: "Login" });
    ElMessage.success("已安全退出");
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
  <header class="admin-header">
    <div class="brand" aria-label="哈基咪大学">
      <span class="brand-mark" aria-hidden="true">
        <el-icon><Reading /></el-icon>
      </span>
      <span class="brand-copy">
        <strong>哈基咪大学</strong>
        <small>以服务之心 · 建更好的校园生活</small>
      </span>
    </div>

    <div class="header-actions">
      <div class="user-button">
        <el-avatar :size="34" class="user-avatar">
          <el-icon><UserFilled /></el-icon>
        </el-avatar>
        <span>{{ displayName }}</span>
      </div>
      <span class="action-divider" aria-hidden="true"></span>
      <button class="logout-button" type="button" @click="handleLogout">
        退出登录
      </button>
    </div>
  </header>
</template>

<style scoped>
.admin-header {
  position: relative;
  z-index: var(--z-header);
  display: flex;
  justify-content: space-between;
  align-items: center;
  grid-row: 1;
  grid-column: 1 / -1;
  height: var(--header-height);
  padding: 0 var(--space-8);
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
  box-shadow: var(--shadow-header);
}

.brand {
  display: flex;
  gap: var(--space-3);
  align-items: center;
  min-width: 0;
}

.brand-mark {
  display: grid;
  width: 48px;
  height: 48px;
  color: var(--color-brand);
  place-items: center;
}

.brand-mark .el-icon {
  font-size: 47px;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  min-width: 0;
  line-height: 1;
}

.brand-copy strong {
  color: var(--color-text-primary);
  font-family: SimSun, STSong, serif;
  font-size: 24px;
  font-weight: 800;
  letter-spacing: 1px;
  white-space: nowrap;
}

.brand-copy small {
  margin-top: 7px;
  color: var(--color-text-tertiary);
  font-size: 10px;
  letter-spacing: 0.4px;
  white-space: nowrap;
}

.header-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: var(--space-4);
}

.logout-button {
  padding: 7px 2px;
  color: var(--color-text-primary);
  font: inherit;
  font-size: var(--font-size-sm);
  background: transparent;
  border: 0;
  cursor: pointer;
}

.user-button {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: 5px;
  font-size: var(--font-size-sm);
}

.user-avatar {
  color: #3c5067;
  background: #edf2f6;
  border: 1px solid #d2dce7;
}

.action-divider {
  width: 1px;
  height: 24px;
  background: var(--color-border-strong);
}

.logout-button:hover {
  color: var(--color-accent);
}

@media (width <= 1200px) {
  .admin-header {
    padding: 0 var(--space-5);
  }

  .brand-copy small {
    display: none;
  }

  .header-actions .action-divider {
    display: none;
  }
}

@media (width <= 920px) {
  .brand-copy {
    display: none;
  }

  .user-button > span {
    display: none;
  }
}
</style>
