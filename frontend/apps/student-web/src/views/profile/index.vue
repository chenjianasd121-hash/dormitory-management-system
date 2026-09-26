<script setup lang="ts">
import { onMounted, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'

import PortalPageState from '../../components/PortalPageState.vue'
import { saveStudentProfile } from '../../services/student-service'
import { usePortalStore } from '../../stores/portal'

const portalStore = usePortalStore()
const form = reactive({ phone: '', emergencyContact: '' })
const saving = reactive({ active: false })

watch(
  () => portalStore.snapshot?.profile,
  (profile) => {
    if (!profile) return
    form.phone = profile.phone
    form.emergencyContact = profile.emergencyContact
  },
  { immediate: true }
)

function isValidPhone(value: string): boolean {
  return /^1\d{10}$/.test(value)
}

async function save(): Promise<void> {
  if (!isValidPhone(form.phone)) {
    ElMessage.warning('请输入有效的 11 位手机号')
    return
  }
  if (form.emergencyContact.trim().length < 5) {
    ElMessage.warning('请填写完整的紧急联系人信息')
    return
  }
  saving.active = true
  try {
    await saveStudentProfile({ ...form })
    await portalStore.load(true)
    ElMessage.success('个人资料已更新')
  } catch (error: unknown) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败，请稍后重试')
  } finally {
    saving.active = false
  }
}

onMounted(() => {
  void portalStore.load()
})
</script>

<template>
  <div class="student-page">
    <header class="student-page-heading">
      <h1>个人资料</h1>
      <p>核对学籍基本信息，并维护可接收服务通知的联系方式。</p>
    </header>
    <PortalPageState
      v-if="!portalStore.snapshot"
      :loading="portalStore.isLoading"
      :error-message="portalStore.errorMessage"
      @retry="portalStore.load(true)"
    />
    <section v-else class="student-card profile-card">
      <div class="identity">
        <el-avatar :size="68">{{ portalStore.snapshot.profile.name.slice(0, 1) }}</el-avatar>
        <div>
          <h2>{{ portalStore.snapshot.profile.name }}</h2>
          <p>{{ portalStore.snapshot.profile.studentNo }}</p>
        </div>
      </div>
      <el-divider />
      <el-form label-position="top" class="profile-form">
        <el-form-item label="姓名">
          <el-input :model-value="portalStore.snapshot.profile.name" disabled />
        </el-form-item>
        <el-form-item label="学号">
          <el-input :model-value="portalStore.snapshot.profile.studentNo" disabled />
        </el-form-item>
        <el-form-item label="学院">
          <el-input :model-value="portalStore.snapshot.profile.college" disabled />
        </el-form-item>
        <el-form-item label="专业班级">
          <el-input :model-value="portalStore.snapshot.profile.majorClass" disabled />
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="form.phone" maxlength="11" />
        </el-form-item>
        <el-form-item label="紧急联系人" required>
          <el-input v-model="form.emergencyContact" maxlength="40" />
        </el-form-item>
      </el-form>
      <div class="actions">
        <el-button type="primary" :loading="saving.active" @click="save">保存修改</el-button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.profile-card {
  max-width: 820px;
  padding: 28px;
}

.identity {
  display: flex;
  align-items: center;
  gap: 18px;
}

.identity h2 {
  margin: 0;
  font-size: 22px;
}

.identity p {
  margin: 7px 0 0;
  color: var(--student-text-secondary);
}

.profile-form {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 22px;
}

.actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

@media (width <= 650px) {
  .profile-form {
    grid-template-columns: 1fr;
  }
}
</style>
