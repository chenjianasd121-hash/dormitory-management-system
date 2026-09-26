<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, type FormInstance, type FormRules } from "element-plus";

import { useAuthStore } from "../../stores/auth";
import type { LoginForm } from "../../api/auth";

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const formRef = ref<FormInstance>();
const passwordFormRef = ref<FormInstance>();
const isSubmitting = ref(false);
const isChangingPassword = ref(false);
const isPasswordDialogVisible = ref(false);
const form = reactive<LoginForm>({ username: "", password: "" });
const passwordForm = reactive({ newPassword: "", confirmPassword: "" });
const rules: FormRules<LoginForm> = {
  username: [{ required: true, message: "请输入账号", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
};
const passwordRules: FormRules<typeof passwordForm> = {
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { min: 10, max: 72, message: "密码长度须为 10 至 72 位", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, message: "请再次输入新密码", trigger: "blur" },
  ],
};

function getSafeRedirect(): string {
  const redirect = route.query.redirect;
  return typeof redirect === "string" &&
    redirect.startsWith("/") &&
    !redirect.startsWith("//")
    ? redirect
    : "/dashboard";
}

async function handleSubmit(): Promise<void> {
  const isValid = await formRef.value?.validate().catch(() => false);
  if (!isValid) return;
  isSubmitting.value = true;
  try {
    await authStore.login(form);
    if (authStore.currentUser?.mustChangePassword) {
      isPasswordDialogVisible.value = true;
      return;
    }
    await router.replace(getSafeRedirect());
    ElMessage.success("登录成功");
  } catch (error: unknown) {
    ElMessage.error(
      error instanceof Error ? error.message : "登录失败，请重试"
    );
  } finally {
    isSubmitting.value = false;
  }
}

async function handlePasswordChange(): Promise<void> {
  const isValid = await passwordFormRef.value?.validate().catch(() => false);
  if (!isValid) return;
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error("两次输入的新密码不一致");
    return;
  }
  isChangingPassword.value = true;
  try {
    await authStore.changePassword({
      currentPassword: form.password,
      newPassword: passwordForm.newPassword,
    });
    await authStore.login({
      username: form.username,
      password: passwordForm.newPassword,
    });
    await router.replace(getSafeRedirect());
    ElMessage.success("密码修改成功");
  } catch (error: unknown) {
    ElMessage.error(
      error instanceof Error ? error.message : "密码修改失败，请重试"
    );
  } finally {
    isChangingPassword.value = false;
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-card">
      <h1>哈基咪大学宿舍管理系统</h1>
      <p>管理端登录</p>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent="handleSubmit"
      >
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>
        <el-button native-type="submit" type="primary" :loading="isSubmitting">
          登录并进入工作台
        </el-button>
      </el-form>
    </section>
    <el-dialog
      v-model="isPasswordDialogVisible"
      title="首次登录，请修改密码"
      width="420px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-position="top"
      >
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button
          type="primary"
          :loading="isChangingPassword"
          @click="handlePasswordChange"
        >
          保存并进入工作台
        </el-button>
      </template>
    </el-dialog>
  </main>
</template>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  padding: var(--space-8);
  background-color: #1c2a2e;
  background-image: linear-gradient(
      120deg,
      rgb(14, 31, 38, 0.22),
      rgb(14, 31, 38, 0.42)
    ),
    url("/images/campus-cats-login.png");
  background-position: center;
  background-size: cover;
  place-items: center;
}

.login-card {
  width: min(100%, 420px);
  padding: 40px;
  background: linear-gradient(
    145deg,
    rgb(255, 251, 244, 0.84),
    rgb(250, 245, 236, 0.74)
  );
  border: 1px solid rgb(255, 255, 255, 0.68);
  border-radius: 18px;
  margin-left: auto;
  box-shadow: 0 24px 70px rgb(14, 31, 38, 0.25),
    inset 0 1px rgb(255, 255, 255, 0.72);
  backdrop-filter: blur(22px) saturate(135%);
}

.login-card :deep(.el-input__wrapper) {
  background: rgb(255, 255, 255, 0.83);
}

h1 {
  margin: 0 0 var(--space-2);
  font-size: 24px;
}

p {
  margin: 0 0 var(--space-6);
  color: var(--color-text-secondary);
}

.el-button {
  width: 100%;
}

@media (width <= 540px) {
  .login-page {
    padding: 24px 20px;
  }

  .login-card {
    padding: 28px;
    background: rgb(255, 250, 243, 0.88);
  }
}
</style>
