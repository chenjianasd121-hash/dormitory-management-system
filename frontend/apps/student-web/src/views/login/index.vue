<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Lock, Reading, User } from "@element-plus/icons-vue";
import { ElMessage, type FormInstance, type FormRules } from "element-plus";

import { useStudentAuthStore } from "../../stores/auth";
import type { StudentLoginForm } from "../../api/auth";

const route = useRoute();
const router = useRouter();
const authStore = useStudentAuthStore();
const formRef = ref<FormInstance>();
const passwordFormRef = ref<FormInstance>();
const isSubmitting = ref(false);
const isChangingPassword = ref(false);
const isPasswordDialogVisible = ref(false);
const form = reactive<StudentLoginForm>({ username: "", password: "" });
const passwordForm = reactive({ newPassword: "", confirmPassword: "" });
const rules: FormRules<StudentLoginForm> = {
  username: [{ required: true, message: "请输入学号", trigger: "blur" }],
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
    : "/";
}

async function submit(): Promise<void> {
  if (!formRef.value) return;
  const isValid = await formRef.value.validate().catch(() => false);
  if (!isValid) return;
  isSubmitting.value = true;
  try {
    await authStore.login({ ...form });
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

async function changeInitialPassword(): Promise<void> {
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
    <section class="login-intro">
      <div class="intro-brand">
        <el-icon><Reading /></el-icon><span>哈基咪大学</span>
      </div>
      <h1>让校园住宿服务<br />更简单、更安心</h1>
      <p>
        在线办理住宿申请、报修、访客预约与账单查询，及时掌握每一项服务进度。
      </p>
      <div class="feature-list">
        <span>统一住宿服务</span>
        <span>全流程进度可查</span>
        <span>校园数据安全保护</span>
      </div>
    </section>
    <section class="login-card" aria-label="学生登录">
      <header>
        <h2>学生登录</h2>
        <p>使用管理员发放的学号和初始密码登录</p>
      </header>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @keyup.enter="submit"
      >
        <el-form-item label="学号" prop="username">
          <el-input
            v-model="form.username"
            :prefix-icon="User"
            autocomplete="username"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            :prefix-icon="Lock"
            type="password"
            autocomplete="current-password"
            show-password
          />
        </el-form-item>
        <el-button
          class="login-button"
          type="primary"
          :loading="isSubmitting"
          @click="submit"
        >
          登录
        </el-button>
      </el-form>
      <p class="login-hint">
        首次登录需修改初始密码。如未收到账号，请联系宿舍管理员。
      </p>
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
          @click="changeInitialPassword"
        >
          保存并进入服务大厅
        </el-button>
      </template>
    </el-dialog>
  </main>
</template>

<style scoped>
.login-page {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(420px, 0.9fr);
  min-height: 100vh;
  background-color: #1c2a2e;
  background-image: linear-gradient(
      90deg,
      rgb(14, 31, 38, 0.78),
      rgb(14, 31, 38, 0.24) 57%,
      rgb(14, 31, 38, 0.08)
    ),
    url("/images/campus-cats-login.png");
  background-position: center;
  background-size: cover;
}

.login-intro,
.login-card {
  align-self: center;
}

.login-intro {
  max-width: 650px;
  padding: 64px 8vw;
  color: #fff;
  text-shadow: 0 2px 12px rgb(14, 31, 38, 0.25);
}

.intro-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #fff;
  font-family: SimSun, STSong, serif;
  font-size: 26px;
  font-weight: 800;
}

.intro-brand .el-icon {
  font-size: 46px;
}

h1 {
  margin: 36px 0 20px;
  font-size: clamp(36px, 4vw, 54px);
  line-height: 1.25;
}

.login-intro p {
  color: rgb(255, 255, 255, 0.94);
  font-size: 17px;
  line-height: 1.8;
}

.feature-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 30px;
}

.feature-list span {
  padding: 8px 13px;
  color: #fff;
  font-size: 13px;
  background: rgb(255, 255, 255, 0.16);
  border: 1px solid rgb(255, 255, 255, 0.35);
  border-radius: var(--student-radius-sm);
  backdrop-filter: blur(8px);
}

.login-card {
  width: min(420px, calc(100% - 40px));
  padding: 38px;
  background: linear-gradient(
    145deg,
    rgb(255, 251, 244, 0.84),
    rgb(250, 245, 236, 0.74)
  );
  border: 1px solid rgb(255, 255, 255, 0.68);
  border-radius: 18px;
  box-shadow: 0 24px 70px rgb(14, 31, 38, 0.25),
    inset 0 1px rgb(255, 255, 255, 0.72);
  backdrop-filter: blur(22px) saturate(135%);
  justify-self: center;
}

.login-card :deep(.el-input__wrapper) {
  background: rgb(255, 255, 255, 0.83);
}

.login-card header {
  margin-bottom: 28px;
}

h2 {
  margin: 0;
  font-size: 25px;
}

.login-card header p,
.login-hint {
  color: var(--student-text-secondary);
  font-size: 13px;
}

.login-card header p {
  margin: 8px 0 0;
}

.login-button {
  width: 100%;
  min-height: 42px;
  margin-top: 8px;
}

.login-hint {
  margin: 22px 0 0;
  text-align: center;
}

@media (width <= 850px) {
  .login-page {
    grid-template-columns: 1fr;
    place-content: center;
    background-image: linear-gradient(
        rgb(14, 31, 38, 0.18),
        rgb(14, 31, 38, 0.42)
      ),
      url("/images/campus-cats-login.png");
  }

  .login-intro {
    display: none;
  }
}

@media (width <= 540px) {
  .login-page {
    padding: 24px 0;
  }

  .login-card {
    padding: 28px;
    background: rgb(255, 250, 243, 0.88);
  }
}
</style>
