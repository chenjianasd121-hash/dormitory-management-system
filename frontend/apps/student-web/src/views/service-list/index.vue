<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import PortalPageState from '../../components/PortalPageState.vue'
import PortalStatusTag from '../../components/PortalStatusTag.vue'
import { SECTION_CONFIGS } from '../../constants/student'
import { createStudentRequest, runStudentRecordAction } from '../../services/student-service'
import { usePortalStore } from '../../stores/portal'
import { PortalSectionKey, PortalStatus, type PortalRecord } from '../../types/student'

const route = useRoute()
const portalStore = usePortalStore()
const sectionKey = computed(() => route.meta.portalSection as PortalSectionKey)
const config = computed(() => SECTION_CONFIGS[sectionKey.value])
const keyword = ref('')
const detailRecord = ref<PortalRecord | null>(null)
const detailVisible = ref(false)
const createVisible = ref(false)
const submitting = ref(false)
const actionId = ref<string | null>(null)
const currentPage = ref(1)
const pageSize = 10
const formValues = ref<Record<string, string>>({})

const filteredRecords = computed(() => {
  const records = portalStore.snapshot?.sections[sectionKey.value] ?? []
  const normalized = keyword.value.trim().toLocaleLowerCase('zh-CN')
  if (!normalized) return records
  return records.filter((record) =>
    Object.values(record.values).some((value) =>
      value.toLocaleLowerCase('zh-CN').includes(normalized)
    )
  )
})

const pagedRecords = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredRecords.value.slice(start, start + pageSize)
})

function canRunAction(record: PortalRecord): boolean {
  if (!config.value.primaryActionLabel) return false
  if (sectionKey.value === PortalSectionKey.BILLS) return record.status === PortalStatus.UNPAID
  if (sectionKey.value === PortalSectionKey.VISITORS) return record.status === PortalStatus.PENDING
  return true
}

function showDetail(record: PortalRecord): void {
  detailRecord.value = record
  detailVisible.value = true
}

function openCreate(): void {
  formValues.value = {}
  createVisible.value = true
}

function validateCreate(): boolean {
  const missing = config.value.createFields?.find(
    (field) => field.required && !formValues.value[field.key]?.trim()
  )
  if (missing) ElMessage.warning(`请填写${missing.label}`)
  return !missing
}

async function submitCreate(): Promise<void> {
  if (!validateCreate()) return
  submitting.value = true
  try {
    await createStudentRequest({ category: sectionKey.value, values: { ...formValues.value } })
    createVisible.value = false
    await portalStore.load(true)
    ElMessage.success(`${config.value.createLabel ?? '服务申请'}已提交`)
  } catch (error: unknown) {
    ElMessage.error(error instanceof Error ? error.message : '提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

async function runAction(record: PortalRecord): Promise<void> {
  if (!config.value.primaryActionLabel) return
  try {
    await ElMessageBox.confirm(`确认执行“${config.value.primaryActionLabel}”吗？`, '操作确认', {
      type: 'warning',
      confirmButtonText: '确认',
      cancelButtonText: '取消'
    })
    actionId.value = record.id
    await runStudentRecordAction(sectionKey.value, record.id)
    await portalStore.load(true)
    ElMessage.success('操作已完成')
  } catch (error: unknown) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error instanceof Error ? error.message : '操作失败，请重试')
    }
  } finally {
    actionId.value = null
  }
}

watch(sectionKey, () => {
  keyword.value = ''
  currentPage.value = 1
})
watch(keyword, () => {
  currentPage.value = 1
})
onMounted(() => {
  void portalStore.load()
})
</script>

<template>
  <div class="student-page">
    <header class="page-header student-page-heading">
      <div>
        <h1>{{ config.title }}</h1>
        <p>{{ config.subtitle }}</p>
      </div>
      <el-button v-if="config.createLabel" type="primary" :icon="Plus" @click="openCreate">
        {{
          config.createLabel
        }}
      </el-button>
    </header>
    <PortalPageState
      v-if="!portalStore.snapshot"
      :loading="portalStore.isLoading"
      :error-message="portalStore.errorMessage"
      @retry="portalStore.load(true)"
    />
    <section v-else class="student-card list-card">
      <div class="list-toolbar">
        <el-input
          v-model="keyword"
          :prefix-icon="Search"
          :placeholder="config.keywordPlaceholder"
          clearable
        />
        <span>共 {{ filteredRecords.length }} 条记录</span>
      </div>
      <el-table :data="pagedRecords" row-key="id" stripe empty-text="暂无符合条件的数据">
        <el-table-column
          v-for="column in config.columns"
          :key="column.key"
          :label="column.label"
          :width="column.width"
          :min-width="column.minWidth"
          show-overflow-tooltip
        >
          <template #default="scope">
            <PortalStatusTag v-if="column.kind === 'status'" :status="scope.row.status" />
            <span v-else>{{ scope.row.values[column.key] }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="170" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="showDetail(scope.row)">查看</el-button>
            <el-button
              v-if="canRunAction(scope.row)"
              link
              class="accent-action"
              :loading="actionId === scope.row.id"
              @click="runAction(scope.row)"
            >
              {{ config.primaryActionLabel }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <footer>
        <el-pagination
          v-model:current-page="currentPage"
          :total="filteredRecords.length"
          :page-size="pageSize"
          layout="total, prev, pager, next"
        />
      </footer>
    </section>

    <el-drawer v-model="detailVisible" title="详情" size="430px">
      <el-descriptions v-if="detailRecord" :column="1" border>
        <el-descriptions-item
          v-for="column in config.columns"
          :key="column.key"
          :label="column.label"
        >
          <PortalStatusTag v-if="column.kind === 'status'" :status="detailRecord.status" />
          <span v-else>{{ detailRecord.values[column.key] }}</span>
        </el-descriptions-item>
        <el-descriptions-item v-if="detailRecord.values.content" label="公告内容">
          {{
            detailRecord.values.content
          }}
        </el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <el-dialog v-model="createVisible" :title="config.createLabel ?? '新增'" width="520px">
      <el-form label-position="top">
        <el-form-item
          v-for="field in config.createFields"
          :key="field.key"
          :label="field.label"
          :required="field.required"
        >
          <el-date-picker
            v-if="field.kind === 'date'"
            v-model="formValues[field.key]"
            type="date"
            value-format="YYYY-MM-DD"
            :placeholder="field.placeholder"
            class="full-width"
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
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submitCreate">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
}

.list-card {
  min-width: 0;
  overflow: hidden;
}

.list-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  min-height: 66px;
  padding: 0 20px;
  border-bottom: 1px solid var(--student-border);
}

.list-toolbar .el-input {
  width: min(360px, 70%);
}

.list-toolbar span {
  color: var(--student-text-secondary);
  font-size: 12px;
}

.accent-action {
  color: var(--student-brand);
}

footer {
  display: flex;
  justify-content: flex-end;
  padding: 16px 20px;
  border-top: 1px solid var(--student-border);
}

.full-width {
  width: 100%;
}

:deep(.el-table th.el-table__cell) {
  height: 48px;
  color: #53657e;
  background: var(--student-surface-muted);
}

:deep(.el-table td.el-table__cell) {
  height: 55px;
}

@media (width <= 620px) {
  .page-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .list-toolbar {
    align-items: flex-start;
    flex-direction: column;
    padding: 14px;
  }

  .list-toolbar .el-input {
    width: 100%;
  }

  footer {
    justify-content: flex-start;
    overflow-x: auto;
  }
}
</style>
