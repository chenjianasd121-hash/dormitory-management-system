<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { InfoFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import PortalPageState from '../../components/PortalPageState.vue'
import PortalStatusTag from '../../components/PortalStatusTag.vue'
import { APPLICATION_CONFIGS } from '../../constants/student'
import {
  createStudentRequest,
  loadStudentBuildings,
  withdrawStudentApplication,
  type StudentBuildingOption
} from '../../services/student-service'
import { usePortalStore } from '../../stores/portal'
import { PortalStatus, type ApplicationField, type ApplicationType, type FormOption, type PortalRecord } from '../../types/student'

const route = useRoute()
const portalStore = usePortalStore()
const applicationType = computed(() => route.meta.applicationType as ApplicationType)
const config = computed(() => APPLICATION_CONFIGS[applicationType.value])
const formValues = ref<Record<string, string>>({})
const submitting = ref(false)
const withdrawingId = ref<string | null>(null)
const buildings = ref<StudentBuildingOption[]>([])

function fieldOptions(field: ApplicationField): FormOption[] {
  if (field.key === 'targetBuilding') {
    return buildings.value.map((building) => ({ label: `${building.name}（${building.campus}）`, value: building.id }))
  }
  return field.options ?? []
}

function resetForm(): void {
  formValues.value = {}
}

function validateForm(): boolean {
  const missingField = config.value.fields.find(
    (field) => field.required && !formValues.value[field.key]?.trim()
  )
  if (missingField) {
    ElMessage.warning(`请填写${missingField.label}`)
    return false
  }
  return true
}

async function submit(): Promise<void> {
  if (!validateForm()) return
  try {
    await ElMessageBox.confirm('提交后将进入宿管中心审核，确认提交本次申请吗？', '提交确认', {
      type: 'warning',
      confirmButtonText: '确认提交',
      cancelButtonText: '返回检查'
    })
    submitting.value = true
    await createStudentRequest({
      category: applicationType.value,
      values: {
        ...formValues.value,
        campus: buildings.value.find((building) => building.id === formValues.value.targetBuilding)?.campus ?? '主校区',
        applicationLabel: config.value.title
      }
    })
    resetForm()
    await portalStore.load(true)
    ElMessage.success('申请已提交，可在下方查看办理进度')
  } catch (error: unknown) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error instanceof Error ? error.message : '提交失败，请稍后重试')
    }
  } finally {
    submitting.value = false
  }
}

async function withdraw(item: PortalRecord): Promise<void> {
  try {
    await ElMessageBox.confirm(`确认撤回申请 ${item.values.orderNo} 吗？`, '撤回申请', {
      type: 'warning', confirmButtonText: '确认撤回', cancelButtonText: '保留申请'
    })
    withdrawingId.value = item.id
    await withdrawStudentApplication(item.id)
    await portalStore.load(true)
    ElMessage.success('申请已撤回')
  } catch (error: unknown) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error instanceof Error ? error.message : '撤回失败，请重试')
    }
  } finally {
    withdrawingId.value = null
  }
}

watch(applicationType, resetForm)
onMounted(() => {
  void portalStore.load()
  void loadStudentBuildings().then((items) => {
    buildings.value = items
  }).catch((error: unknown) => {
    ElMessage.error(error instanceof Error ? error.message : '可选楼栋加载失败')
  })
})
</script>

<template>
  <div class="student-page">
    <header class="student-page-heading">
      <h1>{{ config.title }}</h1>
      <p>{{ config.subtitle }}</p>
    </header>
    <PortalPageState
      v-if="!portalStore.snapshot"
      :loading="portalStore.isLoading"
      :error-message="portalStore.errorMessage"
      @retry="portalStore.load(true)"
    />
    <template v-else>
      <section class="application-layout">
        <article class="student-card form-card">
          <h2>填写申请信息</h2>
          <div class="notice">
            <el-icon><InfoFilled /></el-icon><span>{{ config.notice }}</span>
          </div>
          <el-form label-position="top">
            <el-form-item
              v-for="field in config.fields"
              :key="field.key"
              :label="field.label"
              :required="field.required"
            >
              <el-select
                v-if="field.kind === 'select'"
                v-model="formValues[field.key]"
                :placeholder="field.placeholder"
                class="field-control"
              >
                <el-option
                  v-for="option in fieldOptions(field)"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                />
              </el-select>
              <el-date-picker
                v-else-if="field.kind === 'date'"
                v-model="formValues[field.key]"
                type="date"
                value-format="YYYY-MM-DD"
                :placeholder="field.placeholder"
                class="field-control"
              />
              <el-input
                v-else-if="field.kind === 'textarea'"
                v-model="formValues[field.key]"
                type="textarea"
                :rows="4"
                maxlength="300"
                show-word-limit
                :placeholder="field.placeholder"
              />
              <el-input
                v-else
                v-model="formValues[field.key]"
                maxlength="100"
                :placeholder="field.placeholder"
              />
            </el-form-item>
          </el-form>
          <div class="form-actions">
            <el-button @click="resetForm">重置</el-button><el-button type="primary" :loading="submitting" @click="submit">提交申请</el-button>
          </div>
        </article>

        <article class="student-card history-card">
          <h2>近期住宿申请</h2>
          <el-empty
            v-if="portalStore.snapshot.applications.length === 0"
            description="暂无申请记录"
          />
          <div
            v-for="item in portalStore.snapshot.applications"
            v-else
            :key="item.id"
            class="history-item"
          >
            <div class="history-title">
              <strong>{{ item.values.type }}</strong><PortalStatusTag :status="item.status" />
            </div>
            <p>{{ item.values.result }}</p>
            <span>{{ item.values.orderNo }} · {{ item.values.submittedAt }}</span>
            <el-button
              v-if="item.status === PortalStatus.PENDING"
              link
              type="danger"
              :loading="withdrawingId === item.id"
              @click="withdraw(item)"
            >
              撤回申请
            </el-button>
          </div>
        </article>
      </section>
    </template>
  </div>
</template>

<style scoped>
.application-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(340px, 0.8fr);
  gap: var(--student-space-4);
}

.form-card,
.history-card {
  padding: var(--student-space-6);
}

h2 {
  margin: 0 0 20px;
  font-size: 18px;
}

.notice {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin-bottom: 20px;
  padding: 12px 14px;
  color: #345b87;
  font-size: 13px;
  line-height: 1.6;
  background: var(--student-primary-soft);
  border-radius: var(--student-radius-sm);
}

.notice .el-icon {
  margin-top: 3px;
  color: var(--student-primary);
}

.field-control {
  width: 100%;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 5px;
}

.history-item {
  padding: 17px 0;
  border-top: 1px solid var(--student-border);
}

.history-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.history-item p {
  margin: 8px 0 5px;
  color: var(--student-text-primary);
  font-size: 13px;
}

.history-item > span {
  color: var(--student-text-secondary);
  font-size: 12px;
}

@media (width <= 940px) {
  .application-layout {
    grid-template-columns: 1fr;
  }
}
</style>
