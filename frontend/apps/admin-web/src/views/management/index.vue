<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { RefreshRight, Search } from '@element-plus/icons-vue'
import { hasPermission } from '@dorm/shared'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'

import AdminPageHeader from '../../components/common/AdminPageHeader.vue'
import BusinessStatusTag from '../../components/common/BusinessStatusTag.vue'
import {
  addManagementRecord,
  addFeeBill,
  addManagerAccount,
  addRoom,
  addStudentAccount,
  loadAvailableBeds,
  loadBuildingOptions,
  loadManagementPage,
  loadStudentOptions,
  resetStudentInitialPassword,
  runManagementAction,
  setManagerBuildings
} from '../../services/management-service'
import type { BuildingOption, CreateFeeBillInput, CreateManagerAccountInput, CreateRoomInput, CreateStudentAccountInput, StudentOption } from '../../api/management'
import { useAuthStore } from '../../stores/auth'
import {
  AdminModuleKey,
  BusinessStatus,
  type AdminModuleConfig,
  type AvailableBedOption,
  type CreateManagementRecordInput,
  type ManagementAction,
  type ManagementQuery,
  type ManagementRecord
} from '../../types/management'

const route = useRoute()
const authStore = useAuthStore()
const moduleKey = computed(() => route.meta.moduleKey as AdminModuleKey)
const config = ref<AdminModuleConfig | null>(null)
const records = ref<ManagementRecord[]>([])
const total = ref(0)
const isLoading = ref(true)
const errorMessage = ref('')
const activeRecord = ref<ManagementRecord | null>(null)
const detailVisible = ref(false)
const createVisible = ref(false)
const submitting = ref(false)
const actionRecordId = ref<string | null>(null)
const actionVisible = ref(false)
const actionRecord = ref<ManagementRecord | null>(null)
const actionKind = ref<ManagementAction | null>(null)
const actionNote = ref('')
const selectedBedId = ref('')
const bedOptions = ref<AvailableBedOption[]>([])
const bedsLoading = ref(false)
const createFormRef = ref<FormInstance>()
const studentFormRef = ref<FormInstance>()
const managerFormRef = ref<FormInstance>()
const roomFormRef = ref<FormInstance>()
const billFormRef = ref<FormInstance>()
const buildingOptions = ref<BuildingOption[]>([])
const studentOptions = ref<StudentOption[]>([])
const buildingsLoading = ref(false)
const studentsLoading = ref(false)
const credentialsVisible = ref(false)
const issuedCredentials = ref<{ username: string; password: string; warning?: string } | null>(null)
const credentialsTitle = ref('账号信息')
const resettingStudentId = ref<string | null>(null)
const assignmentVisible = ref(false)
const assignmentManager = ref<ManagementRecord | null>(null)
const assignmentBuildingIds = ref<string[]>([])
const assignmentSubmitting = ref(false)
const query = reactive<ManagementQuery>({ page: 1, size: 10, keyword: '', filters: {} })
const createForm = reactive<CreateManagementRecordInput>({ name: '', code: '', remark: '', floorCount: 6, managerPhone: '' })
const studentForm = reactive<Omit<CreateStudentAccountInput, 'initialPassword'>>({
  studentNo: '', displayName: '', college: '', majorClass: '', phone: ''
})
const managerForm = reactive<Omit<CreateManagerAccountInput, 'initialPassword'>>({
  jobNo: '', username: '', displayName: '', shiftName: '', phone: '', buildingIds: []
})
const managerRules: FormRules<typeof managerForm> = {
  jobNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  displayName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  shiftName: [{ required: true, message: '请输入班次', trigger: 'blur' }],
  phone: [{ pattern: /^$|^1\d{10}$/, message: '请输入有效的 11 位手机号', trigger: 'blur' }],
  buildingIds: [{ required: true, type: 'array', min: 1, message: '请选择至少一栋楼', trigger: 'change' }]
}
const roomForm = reactive<CreateRoomInput>({
  buildingId: '', roomNo: '', floorNo: 1, roomType: '', capacity: 4, facilities: ''
})
const billForm = reactive<CreateFeeBillInput>({
  studentId: '', billType: 'ACCOMMODATION', billingPeriod: '', amount: 0, dueDate: ''
})
const billRules: FormRules<typeof billForm> = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  billingPeriod: [{ required: true, message: '请输入账期', trigger: 'blur' }],
  dueDate: [{ required: true, message: '请选择缴费截止日期', trigger: 'change' }]
}
const roomRules: FormRules<typeof roomForm> = {
  buildingId: [{ required: true, message: '请选择楼栋', trigger: 'change' }],
  roomNo: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  roomType: [{ required: true, message: '请输入房型', trigger: 'blur' }]
}
const studentRules: FormRules<typeof studentForm> = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { max: 32, message: '学号不能超过 32 个字符', trigger: 'blur' }
  ],
  displayName: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { max: 80, message: '姓名不能超过 80 个字符', trigger: 'blur' }
  ],
  college: [
    { required: true, message: '请输入院系', trigger: 'blur' },
    { max: 120, message: '院系不能超过 120 个字符', trigger: 'blur' }
  ],
  majorClass: [
    { required: true, message: '请输入专业班级', trigger: 'blur' },
    { max: 120, message: '专业班级不能超过 120 个字符', trigger: 'blur' }
  ],
  phone: [{ pattern: /^$|^1\d{10}$/, message: '请输入有效的 11 位手机号', trigger: 'blur' }]
}
const createRules = computed<FormRules<CreateManagementRecordInput>>(() => ({
  name: [
    { required: true, message: moduleKey.value === AdminModuleKey.ANNOUNCEMENTS ? '请输入公告标题' : '请输入楼栋名称', trigger: 'blur' },
    { max: moduleKey.value === AdminModuleKey.ANNOUNCEMENTS ? 200 : 80, message: '名称过长', trigger: 'blur' }
  ],
  code: moduleKey.value === AdminModuleKey.BUILDINGS ? [
    { required: true, message: '请输入楼栋编码', trigger: 'blur' },
    { max: 32, message: '编码不能超过 32 个字符', trigger: 'blur' }
  ] : [],
  remark: [{ required: true, message: moduleKey.value === AdminModuleKey.ANNOUNCEMENTS ? '请输入公告内容' : '请输入校区', trigger: 'blur' }],
  managerPhone: [{ max: 32, message: '联系电话不能超过 32 个字符', trigger: 'blur' }]
}))

const pageState = computed<'loading' | 'error' | 'empty' | 'ready'>(() => {
  if (isLoading.value) return 'loading'
  if (errorMessage.value) return 'error'
  return records.value.length === 0 ? 'empty' : 'ready'
})
const createActionLabel = computed(() => {
  if (moduleKey.value === AdminModuleKey.STUDENTS && hasPermission(authStore.permissions, 'user:student:manage')) return config.value?.createLabel ?? null
  if (moduleKey.value === AdminModuleKey.MANAGERS && hasPermission(authStore.permissions, 'user:manager:manage')) return config.value?.createLabel ?? null
  if (moduleKey.value === AdminModuleKey.ROOMS && hasPermission(authStore.permissions, 'dorm:room:manage')) return config.value?.createLabel ?? null
  if (moduleKey.value === AdminModuleKey.FEES && hasPermission(authStore.permissions, 'fee:bill:manage')) return config.value?.createLabel ?? null
  if (moduleKey.value === AdminModuleKey.BUILDINGS && hasPermission(authStore.permissions, 'dorm:building:manage')) return config.value?.createLabel ?? null
  if (moduleKey.value === AdminModuleKey.ANNOUNCEMENTS && hasPermission(authStore.permissions, 'announcement:manage')) return config.value?.createLabel ?? null
  return null
})
const needsBed = computed(() => actionKind.value === 'approve'
  && moduleKey.value === AdminModuleKey.APPLICATIONS
  && actionRecord.value?.values.type !== 'CHECK_OUT')
const needsNote = computed(() => actionKind.value !== null
  && ['reject', 'complete', 'withdraw', 'pay', 'resolve'].includes(actionKind.value))
const actionLabels: Record<ManagementAction, string> = {
  approve: '审批通过', reject: '驳回', accept: '受理', complete: '完成维修',
  publish: '发布', withdraw: '撤回', pay: '登记缴费', resolve: '处理完成'
}
const detailFields: Partial<Record<AdminModuleKey, { key: string; label: string }[]>> = {
  [AdminModuleKey.APPLICATIONS]: [
    { key: 'desiredRoomType', label: '意向房型' },
    { key: 'plannedDate', label: '计划日期' },
    { key: 'reason', label: '申请原因' },
    { key: 'decisionReason', label: '审批意见' }
  ],
  [AdminModuleKey.REPAIRS]: [
    { key: 'title', label: '报修标题' },
    { key: 'description', label: '问题描述' },
    { key: 'actionNote', label: '处理结果' }
  ],
  [AdminModuleKey.ANNOUNCEMENTS]: [{ key: 'content', label: '公告内容' }]
}

function canPerform(action: ManagementAction): boolean {
  const permissions: Partial<Record<AdminModuleKey, string>> = {
    [AdminModuleKey.APPLICATIONS]: 'accommodation:application:approve',
    [AdminModuleKey.REPAIRS]: action === 'complete' ? 'repair:order:complete' : 'repair:order:accept',
    [AdminModuleKey.VISITORS]: 'visitor:application:approve',
    [AdminModuleKey.ANNOUNCEMENTS]: 'announcement:publish',
    [AdminModuleKey.FEES]: 'fee:bill:manage',
    [AdminModuleKey.EXCEPTIONS]: 'fee:alert:resolve'
  }
  const permission = permissions[moduleKey.value]
  return Boolean(permission && hasPermission(authStore.permissions, permission))
}

function primaryAction(record: ManagementRecord): ManagementAction | null {
  let action: ManagementAction | null = null
  if (moduleKey.value === AdminModuleKey.APPLICATIONS && record.status === BusinessStatus.PENDING) action = 'approve'
  if (moduleKey.value === AdminModuleKey.REPAIRS) {
    if (record.status === BusinessStatus.PENDING) action = 'accept'
    if (record.status === BusinessStatus.PROCESSING) action = 'complete'
  }
  if (moduleKey.value === AdminModuleKey.VISITORS && record.status === BusinessStatus.PENDING) action = 'approve'
  if (moduleKey.value === AdminModuleKey.ANNOUNCEMENTS) {
    if (record.status === BusinessStatus.PENDING) action = 'publish'
    if (record.status === BusinessStatus.PUBLISHED) action = 'withdraw'
  }
  if (moduleKey.value === AdminModuleKey.FEES && record.status === BusinessStatus.PENDING) action = 'pay'
  if (moduleKey.value === AdminModuleKey.EXCEPTIONS) {
    if (record.status === BusinessStatus.PENDING || record.status === BusinessStatus.HIGH_RISK) action = 'accept'
    if (record.status === BusinessStatus.PROCESSING) action = 'resolve'
  }
  return action && canPerform(action) ? action : null
}

function secondaryAction(record: ManagementRecord): ManagementAction | null {
  if (record.status !== BusinessStatus.PENDING) return null
  if (moduleKey.value !== AdminModuleKey.APPLICATIONS && moduleKey.value !== AdminModuleKey.VISITORS) return null
  return canPerform('reject') ? 'reject' : null
}

function resetCreateForm(): void {
  createForm.name = ''
  createForm.code = ''
  createForm.remark = ''
  createForm.floorCount = 6
  createForm.managerPhone = ''
  createFormRef.value?.clearValidate()
  Object.assign(studentForm, { studentNo: '', displayName: '', college: '', majorClass: '', phone: '' })
  studentFormRef.value?.clearValidate()
  Object.assign(managerForm, { jobNo: '', username: '', displayName: '', shiftName: '', phone: '', buildingIds: [] })
  managerFormRef.value?.clearValidate()
  Object.assign(roomForm, { buildingId: '', roomNo: '', floorNo: 1, roomType: '', capacity: 4, facilities: '' })
  roomFormRef.value?.clearValidate()
  Object.assign(billForm, { studentId: '', billType: 'ACCOMMODATION', billingPeriod: '', amount: 0, dueDate: '' })
  billFormRef.value?.clearValidate()
}

function generateInitialPassword(): string {
  const bytes = crypto.getRandomValues(new Uint8Array(18))
  return btoa(String.fromCharCode(...bytes)).replace(/\+/g, '-').replace(/\//g, '_')
}

async function copyCredentials(): Promise<void> {
  if (!issuedCredentials.value) return
  try {
    await navigator.clipboard.writeText(`学生住宿系统账号：${issuedCredentials.value.username}\n初始密码：${issuedCredentials.value.password}\n首次登录后请立即修改密码。`)
    ElMessage.success('账号信息已复制，请通过私密渠道交给学生')
  } catch {
    ElMessage.error('复制失败，请手动记录后交给学生')
  }
}

function clearCredentials(): void {
  issuedCredentials.value = null
}

async function fetchRecords(): Promise<void> {
  isLoading.value = true
  errorMessage.value = ''
  try {
    const response = await loadManagementPage(moduleKey.value, {
      page: query.page,
      size: query.size,
      keyword: query.keyword,
      filters: { ...query.filters }
    })
    config.value = response.config
    records.value = response.page.records
    total.value = response.page.total
  } catch (error: unknown) {
    errorMessage.value = error instanceof Error ? error.message : '数据加载失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

function handleSearch(): void {
  query.page = 1
  void fetchRecords()
}

function handleReset(): void {
  query.page = 1
  query.keyword = ''
  query.filters = {}
  void fetchRecords()
}

function openDetail(record: ManagementRecord): void {
  activeRecord.value = record
  detailVisible.value = true
}

async function openCreate(): Promise<void> {
  resetCreateForm()
  createVisible.value = true
  if (moduleKey.value === AdminModuleKey.ROOMS || moduleKey.value === AdminModuleKey.MANAGERS) {
    buildingsLoading.value = true
    try {
      buildingOptions.value = await loadBuildingOptions()
    } catch (error: unknown) {
      ElMessage.error(error instanceof Error ? error.message : '楼栋加载失败')
      createVisible.value = false
    } finally {
      buildingsLoading.value = false
    }
  }
  if (moduleKey.value === AdminModuleKey.FEES) {
    studentsLoading.value = true
    try {
      studentOptions.value = await loadStudentOptions()
    } catch (error: unknown) {
      ElMessage.error(error instanceof Error ? error.message : '学生列表加载失败')
      createVisible.value = false
    } finally {
      studentsLoading.value = false
    }
  }
}

async function submitCreate(): Promise<void> {
  const isStudent = moduleKey.value === AdminModuleKey.STUDENTS
  const isManager = moduleKey.value === AdminModuleKey.MANAGERS
  const isRoom = moduleKey.value === AdminModuleKey.ROOMS
  const isBill = moduleKey.value === AdminModuleKey.FEES
  const form = isStudent ? studentFormRef.value : isManager ? managerFormRef.value : isRoom ? roomFormRef.value : isBill ? billFormRef.value : createFormRef.value
  if (!form) return
  const isValid = await form.validate().catch(() => false)
  if (!isValid) return
  submitting.value = true
  try {
    if (isStudent) {
      const password = generateInitialPassword()
      const username = studentForm.studentNo.trim()
      await addStudentAccount({ ...studentForm, studentNo: username, initialPassword: password })
      issuedCredentials.value = { username, password }
      credentialsTitle.value = '学生账号已创建'
    } else if (isManager) {
      const password = generateInitialPassword()
      const username = managerForm.username.trim()
      const id = await addManagerAccount({ ...managerForm, username, initialPassword: password })
      let warning: string | undefined
      try {
        await setManagerBuildings(id, managerForm.buildingIds)
      } catch (error: unknown) {
        warning = `账号已创建，但楼栋授权失败：${error instanceof Error ? error.message : '请在列表中重新设置楼栋授权'}`
      }
      issuedCredentials.value = { username, password, warning }
      credentialsTitle.value = '宿管员账号已创建'
    } else if (isRoom) {
      await addRoom({ ...roomForm })
    } else if (isBill) {
      if (billForm.amount <= 0) {
        ElMessage.warning('金额必须大于 0')
        return
      }
      await addFeeBill({ ...billForm })
    } else {
      await addManagementRecord(moduleKey.value, { ...createForm })
    }
    createVisible.value = false
    if (isStudent || isManager) credentialsVisible.value = true
    else ElMessage.success(`${config.value?.entityLabel ?? '记录'}已创建`)
    await fetchRecords()
  } catch (error: unknown) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败，请重试')
  } finally {
    submitting.value = false
  }
}

async function resetStudent(record: ManagementRecord): Promise<void> {
  try {
    await ElMessageBox.confirm(`将为 ${record.values.name ?? record.values.studentNo} 生成新初始密码，并使旧会话失效。确定继续吗？`, '重置学生密码', {
      type: 'warning', confirmButtonText: '确认重置', cancelButtonText: '取消'
    })
    resettingStudentId.value = record.id
    const password = generateInitialPassword()
    await resetStudentInitialPassword(record.id, password)
    issuedCredentials.value = { username: record.values.studentNo ?? '', password }
    credentialsTitle.value = '学生密码已重置'
    credentialsVisible.value = true
  } catch (error: unknown) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error instanceof Error ? error.message : '重置失败，请重试')
    }
  } finally {
    resettingStudentId.value = null
  }
}

async function openAssignment(record: ManagementRecord): Promise<void> {
  assignmentManager.value = record
  assignmentBuildingIds.value = []
  try {
    buildingOptions.value = await loadBuildingOptions()
    assignmentVisible.value = true
  } catch (error: unknown) {
    ElMessage.error(error instanceof Error ? error.message : '楼栋加载失败')
  }
}

async function submitAssignment(): Promise<void> {
  if (!assignmentManager.value || assignmentBuildingIds.value.length === 0) {
    ElMessage.warning('请选择至少一栋楼')
    return
  }
  assignmentSubmitting.value = true
  try {
    await setManagerBuildings(assignmentManager.value.id, assignmentBuildingIds.value)
    assignmentVisible.value = false
    await fetchRecords()
    ElMessage.success('楼栋授权已更新')
  } catch (error: unknown) {
    ElMessage.error(error instanceof Error ? error.message : '授权失败，请重试')
  } finally {
    assignmentSubmitting.value = false
  }
}

async function openAction(record: ManagementRecord, action: ManagementAction): Promise<void> {
  actionRecord.value = record
  actionKind.value = action
  actionNote.value = ''
  selectedBedId.value = ''
  bedOptions.value = []
  actionVisible.value = true
  if (!needsBed.value) return
  bedsLoading.value = true
  try {
    bedOptions.value = await loadAvailableBeds(record.values.desiredBuildingId || undefined)
  } catch (error: unknown) {
    ElMessage.error(error instanceof Error ? error.message : '可用床位加载失败')
    actionVisible.value = false
  } finally {
    bedsLoading.value = false
  }
}

async function submitAction(): Promise<void> {
  const record = actionRecord.value
  const action = actionKind.value
  if (!record || !action) return
  if (needsBed.value && !selectedBedId.value) {
    ElMessage.warning('请选择可用床位')
    return
  }
  if (needsNote.value && !actionNote.value.trim()) {
    ElMessage.warning(action === 'pay' ? '请输入缴费流水号' : '请填写处理原因或结果')
    return
  }
  actionRecordId.value = record.id
  try {
    await runManagementAction(moduleKey.value, record.id, action, {
      bedId: selectedBedId.value || undefined,
      note: actionNote.value.trim() || undefined
    })
    actionVisible.value = false
    await fetchRecords()
    ElMessage.success(`${actionLabels[action]}操作已完成`)
  } catch (error: unknown) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败，请重试')
  } finally {
    actionRecordId.value = null
  }
}

watch(moduleKey, () => {
  query.page = 1
  query.keyword = ''
  query.filters = {}
  void fetchRecords()
})

watch(() => roomForm.roomType, (roomType) => {
  if (roomType === 'FOUR_PERSON') roomForm.capacity = 4
  if (roomType === 'SIX_PERSON') roomForm.capacity = 6
})

onMounted(() => {
  void fetchRecords()
})
</script>

<template>
  <div v-if="config" class="management-page">
    <AdminPageHeader
      :title="config.title"
      :subtitle="config.subtitle"
      :action-label="createActionLabel"
      @action="openCreate"
    />

    <section class="filter-card" aria-label="数据筛选">
      <el-input
        v-model="query.keyword"
        class="keyword-input"
        :placeholder="config.keywordPlaceholder"
        clearable
        :prefix-icon="Search"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-for="filter in config.filters"
        :key="filter.key"
        v-model="query.filters[filter.key]"
        class="filter-select"
        :aria-label="filter.label"
        :placeholder="filter.placeholder"
        clearable
      >
        <el-option
          v-for="option in filter.options"
          :key="option.value"
          :label="option.label"
          :value="option.value"
        />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </section>

    <section class="table-card" aria-label="业务数据列表">
      <header class="table-toolbar">
        <div>
          <strong>数据列表</strong>
          <span>共 {{ total }} 条</span>
        </div>
        <div class="toolbar-actions">
          <el-tooltip content="刷新数据" placement="top">
            <el-button circle :icon="RefreshRight" aria-label="刷新数据" @click="fetchRecords" />
          </el-tooltip>
        </div>
      </header>

      <div v-if="pageState === 'error'" class="state-panel" role="alert">
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="fetchRecords">重新加载</el-button>
      </div>

      <el-table
        v-else
        v-loading="pageState === 'loading'"
        :data="records"
        row-key="id"
        stripe
        :empty-text="pageState === 'loading' ? '正在加载' : '暂无符合条件的数据'"
      >
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column
          v-for="column in config.columns"
          :key="column.key"
          :prop="`values.${column.key}`"
          :label="column.label"
          :width="column.width"
          :min-width="column.minWidth"
          :align="column.align ?? 'left'"
          show-overflow-tooltip
        >
          <template #default="scope">
            <BusinessStatusTag v-if="column.kind === 'status'" :status="scope.row.status" :label="scope.row.statusLabel" />
            <span v-else>{{ scope.row.values[column.key] }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="openDetail(scope.row)">详情</el-button>
            <el-button
              v-if="moduleKey === AdminModuleKey.STUDENTS && hasPermission(authStore.permissions, 'user:student:manage')"
              link
              type="warning"
              :loading="resettingStudentId === scope.row.id"
              @click="resetStudent(scope.row)"
            >
              重置密码
            </el-button>
            <el-button
              v-if="moduleKey === AdminModuleKey.MANAGERS && hasPermission(authStore.permissions, 'user:manager:manage')"
              link
              type="primary"
              @click="openAssignment(scope.row)"
            >
              楼栋授权
            </el-button>
            <el-button
              v-if="primaryAction(scope.row)"
              link
              class="primary-text-action"
              :loading="actionRecordId === scope.row.id"
              @click="openAction(scope.row, primaryAction(scope.row)!)"
            >
              {{ actionLabels[primaryAction(scope.row)!] }}
            </el-button>
            <el-button
              v-if="secondaryAction(scope.row)"
              link
              type="danger"
              :loading="actionRecordId === scope.row.id"
              @click="openAction(scope.row, secondaryAction(scope.row)!)"
            >
              {{ actionLabels[secondaryAction(scope.row)!] }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <footer class="pagination-row">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @change="fetchRecords"
        />
      </footer>
    </section>

    <el-drawer v-model="detailVisible" :title="`${config.entityLabel}详情`" size="440px">
      <el-descriptions v-if="activeRecord" :column="1" border>
        <el-descriptions-item
          v-for="column in config.columns"
          :key="column.key"
          :label="column.label"
        >
          <BusinessStatusTag v-if="column.kind === 'status'" :status="activeRecord.status" :label="activeRecord.statusLabel" />
          <span v-else>{{ activeRecord.values[column.key] }}</span>
        </el-descriptions-item>
        <el-descriptions-item
          v-for="field in detailFields[moduleKey] ?? []"
          :key="field.key"
          :label="field.label"
        >
          <span class="detail-text">{{ activeRecord.values[field.key] }}</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <el-dialog
      v-model="createVisible"
      :title="config.createLabel ?? '新建记录'"
      width="520px"
    >
      <el-form v-if="moduleKey === AdminModuleKey.STUDENTS" ref="studentFormRef" :model="studentForm" :rules="studentRules" label-position="top">
        <el-form-item label="学号（登录账号）" prop="studentNo">
          <el-input v-model="studentForm.studentNo" maxlength="32" placeholder="请输入学生学号" />
        </el-form-item>
        <el-form-item label="姓名" prop="displayName">
          <el-input v-model="studentForm.displayName" maxlength="80" />
        </el-form-item>
        <el-form-item label="院系" prop="college">
          <el-input v-model="studentForm.college" maxlength="120" />
        </el-form-item>
        <el-form-item label="专业班级" prop="majorClass">
          <el-input v-model="studentForm.majorClass" maxlength="120" />
        </el-form-item>
        <el-form-item label="手机号（选填）" prop="phone">
          <el-input v-model="studentForm.phone" maxlength="11" />
        </el-form-item>
        <p class="create-hint">保存后系统生成一次性初始密码。请将账号信息单独交给学生，学生首次登录须修改密码。</p>
      </el-form>
      <el-form v-else-if="moduleKey === AdminModuleKey.MANAGERS" ref="managerFormRef" :model="managerForm" :rules="managerRules" label-position="top">
        <el-form-item label="工号" prop="jobNo">
          <el-input v-model="managerForm.jobNo" maxlength="32" />
        </el-form-item>
        <el-form-item label="登录账号" prop="username">
          <el-input v-model="managerForm.username" maxlength="64" />
        </el-form-item>
        <el-form-item label="姓名" prop="displayName">
          <el-input v-model="managerForm.displayName" maxlength="80" />
        </el-form-item>
        <el-form-item label="班次" prop="shiftName">
          <el-input v-model="managerForm.shiftName" maxlength="40" placeholder="例如 白班" />
        </el-form-item>
        <el-form-item label="手机号（选填）" prop="phone">
          <el-input v-model="managerForm.phone" maxlength="11" />
        </el-form-item>
        <el-form-item label="负责楼栋" prop="buildingIds">
          <el-select v-model="managerForm.buildingIds" multiple filterable :loading="buildingsLoading" placeholder="请选择至少一栋楼" style="width: 100%">
            <el-option v-for="building in buildingOptions" :key="building.id" :label="building.label" :value="building.id" />
          </el-select>
        </el-form-item>
        <p class="create-hint">保存后生成初始密码。请私下交给宿管员，首次登录须修改密码。</p>
      </el-form>
      <el-form v-else-if="moduleKey === AdminModuleKey.ROOMS" ref="roomFormRef" :model="roomForm" :rules="roomRules" label-position="top">
        <el-form-item label="所属楼栋" prop="buildingId">
          <el-select v-model="roomForm.buildingId" :loading="buildingsLoading" filterable placeholder="请选择楼栋" style="width: 100%">
            <el-option v-for="building in buildingOptions" :key="building.id" :label="building.label" :value="building.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号" prop="roomNo">
          <el-input v-model="roomForm.roomNo" maxlength="32" placeholder="例如 301" />
        </el-form-item>
        <el-form-item label="楼层" prop="floorNo">
          <el-input-number v-model="roomForm.floorNo" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="房型" prop="roomType">
          <el-select v-model="roomForm.roomType" placeholder="请选择房型" style="width: 100%">
            <el-option label="四人间" value="FOUR_PERSON" />
            <el-option label="六人间" value="SIX_PERSON" />
          </el-select>
        </el-form-item>
        <el-form-item label="床位数" prop="capacity">
          <el-input-number v-model="roomForm.capacity" :min="1" :max="20" disabled />
        </el-form-item>
        <el-form-item label="设施说明" prop="facilities">
          <el-input v-model="roomForm.facilities" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
        <p class="create-hint">保存房间后，系统会按床位数自动创建可分配床位。</p>
      </el-form>
      <el-form v-else-if="moduleKey === AdminModuleKey.FEES" ref="billFormRef" :model="billForm" :rules="billRules" label-position="top">
        <el-form-item label="缴费学生" prop="studentId">
          <el-select v-model="billForm.studentId" :loading="studentsLoading" filterable placeholder="请选择学生" style="width: 100%">
            <el-option v-for="student in studentOptions" :key="student.id" :label="student.label" :value="student.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="费用类型" prop="billType">
          <el-select v-model="billForm.billType" style="width: 100%">
            <el-option label="住宿费" value="ACCOMMODATION" />
            <el-option label="水电费" value="UTILITY" />
            <el-option label="其他费用" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="账期" prop="billingPeriod">
          <el-input v-model="billForm.billingPeriod" maxlength="40" placeholder="例如 2026-09" />
        </el-form-item>
        <el-form-item label="应缴金额（元）" prop="amount">
          <el-input-number v-model="billForm.amount" :min="0" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="缴费截止日期" prop="dueDate">
          <el-date-picker v-model="billForm.dueDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择日期" style="width: 100%" />
        </el-form-item>
      </el-form>
      <el-form v-else ref="createFormRef" :model="createForm" :rules="createRules" label-position="top">
        <el-form-item :label="moduleKey === AdminModuleKey.ANNOUNCEMENTS ? '公告标题' : '楼栋名称'" prop="name">
          <el-input v-model="createForm.name" :maxlength="moduleKey === AdminModuleKey.ANNOUNCEMENTS ? 200 : 80" show-word-limit />
        </el-form-item>
        <el-form-item v-if="moduleKey === AdminModuleKey.BUILDINGS" label="楼栋编码" prop="code">
          <el-input v-model="createForm.code" maxlength="32" placeholder="例如 TY-01" />
        </el-form-item>
        <el-form-item v-if="moduleKey === AdminModuleKey.BUILDINGS" label="楼层数" prop="floorCount">
          <el-input-number v-model="createForm.floorCount" :min="1" :max="100" />
        </el-form-item>
        <el-form-item v-if="moduleKey === AdminModuleKey.BUILDINGS" label="管理联系电话（选填）" prop="managerPhone">
          <el-input v-model="createForm.managerPhone" maxlength="32" />
        </el-form-item>
        <el-form-item :label="moduleKey === AdminModuleKey.ANNOUNCEMENTS ? '公告内容' : '所属校区'" prop="remark">
          <el-input v-model="createForm.remark" :type="moduleKey === AdminModuleKey.ANNOUNCEMENTS ? 'textarea' : 'text'" :rows="4" :maxlength="moduleKey === AdminModuleKey.ANNOUNCEMENTS ? 5000 : 80" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="credentialsVisible"
      :title="credentialsTitle"
      width="520px"
      :close-on-click-modal="false"
      @closed="clearCredentials"
    >
      <div v-if="issuedCredentials" class="credentials-panel">
        <p>请复制并通过私密渠道交给账号使用者。关闭后初始密码将不再显示。</p>
        <el-alert v-if="issuedCredentials.warning" :title="issuedCredentials.warning" type="warning" :closable="false" show-icon />
        <el-descriptions :column="1" border>
          <el-descriptions-item label="登录账号">{{ issuedCredentials.username }}</el-descriptions-item>
          <el-descriptions-item label="初始密码"><code>{{ issuedCredentials.password }}</code></el-descriptions-item>
        </el-descriptions>
        <p>使用上述账号和初始密码登录对应端，首次登录后必须设置新密码。</p>
      </div>
      <template #footer>
        <el-button @click="copyCredentials">复制账号信息</el-button>
        <el-button type="primary" @click="credentialsVisible = false">我已保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assignmentVisible" title="设置楼栋授权" width="520px">
      <p>当前负责楼栋：{{ assignmentManager?.values.buildings ?? '--' }}。保存后将替换该宿管员的全部楼栋授权。</p>
      <el-select v-model="assignmentBuildingIds" multiple filterable placeholder="请选择负责楼栋" style="width: 100%">
        <el-option v-for="building in buildingOptions" :key="building.id" :label="building.label" :value="building.id" />
      </el-select>
      <template #footer>
        <el-button @click="assignmentVisible = false">取消</el-button>
        <el-button type="primary" :loading="assignmentSubmitting" @click="submitAssignment">保存授权</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="actionVisible" :title="actionKind ? actionLabels[actionKind] : '业务操作'" width="520px">
      <p>确认对 {{ actionRecord?.values.orderNo ?? actionRecord?.values.billNo ?? config.entityLabel }} 执行此操作。</p>
      <p v-if="moduleKey === AdminModuleKey.ANNOUNCEMENTS" class="detail-text">公告内容：{{ actionRecord?.values.content }}</p>
      <p v-if="moduleKey === AdminModuleKey.APPLICATIONS" class="detail-text">申请原因：{{ actionRecord?.values.reason }}</p>
      <el-form label-position="top">
        <el-form-item v-if="needsBed" label="分配床位" required>
          <el-select v-model="selectedBedId" :loading="bedsLoading" filterable placeholder="请选择可用床位" style="width: 100%">
            <el-option v-for="bed in bedOptions" :key="bed.id" :label="bed.label" :value="bed.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="needsNote" :label="actionKind === 'pay' ? '缴费流水号' : '处理原因或结果'" required>
          <el-input v-model="actionNote" :type="actionKind === 'pay' ? 'text' : 'textarea'" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="actionVisible = false">取消</el-button>
        <el-button type="primary" :loading="actionRecordId !== null || bedsLoading" @click="submitAction">确认执行</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.management-page {
  min-width: 0;
  padding: var(--space-5) var(--space-8) var(--space-8);
}

.filter-card,
.table-card {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.filter-card {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-top: var(--space-4);
  padding: var(--space-4) var(--space-5);
}

.keyword-input {
  width: min(340px, 100%);
}

.filter-select {
  width: 160px;
}

.table-card {
  min-width: 0;
  margin-top: var(--space-4);
  overflow: hidden;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  min-height: 62px;
  padding: 0 var(--space-5);
  border-bottom: 1px solid var(--color-border);
}

.table-toolbar strong {
  font-size: var(--font-size-md);
}

.table-toolbar span {
  margin-left: var(--space-3);
  color: var(--color-text-tertiary);
  font-size: var(--font-size-xs);
}

.toolbar-actions {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.primary-text-action {
  color: var(--color-accent);
}

.create-hint,
.credentials-panel p {
  color: var(--color-text-secondary);
  line-height: 1.6;
}

.credentials-panel code {
  font-size: 14px;
  user-select: all;
}

.detail-text {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.pagination-row {
  display: flex;
  justify-content: flex-end;
  padding: var(--space-4) var(--space-5);
  border-top: 1px solid var(--color-border);
}

.state-panel {
  display: grid;
  min-height: 320px;
  padding: var(--space-8);
  color: var(--color-text-secondary);
  text-align: center;
  place-content: center;
}

:deep(.el-table th.el-table__cell) {
  height: 48px;
  color: #53657e;
  font-weight: 600;
  background: var(--color-surface-muted);
}

:deep(.el-table td.el-table__cell) {
  height: 54px;
  color: var(--color-text-primary);
}

:deep(.el-table__row) {
  transition: background var(--transition-fast);
}

@media (width <= 900px) {
  .management-page {
    padding-right: var(--space-5);
    padding-left: var(--space-5);
  }

  .filter-card {
    align-items: stretch;
    flex-wrap: wrap;
  }

  .keyword-input {
    width: 100%;
  }

  .pagination-row {
    justify-content: flex-start;
    overflow-x: auto;
  }
}
</style>
