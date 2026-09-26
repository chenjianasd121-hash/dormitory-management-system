import type { PageResponse } from '@dorm/shared'

import {
  createStudentAccount as createStudentAccountRequest,
  createManagementRecord,
  createRoom as createRoomRequest,
  createFeeBill as createFeeBillRequest,
  createManagerAccount as createManagerAccountRequest,
  executeManagementAction,
  getAvailableBeds,
  getBuildingOptions,
  getStudentOptions,
  assignManagerBuildings,
  resetStudentPassword as resetStudentPasswordRequest,
  getManagementRecords
} from '../api/management'
import type { BuildingOption, CreateFeeBillInput, CreateManagerAccountInput, CreateRoomInput, CreateStudentAccountInput, StudentOption } from '../api/management'
import { ADMIN_MODULE_CONFIGS, ADMIN_MODULE_RECORDS } from '../fixtures/management-fixture'
import {
  AdminModuleKey,
  BusinessStatus,
  type AvailableBedOption,
  type CreateManagementRecordInput,
  type ManagementAction,
  type ManagementActionInput,
  type ManagementPageData,
  type ManagementQuery,
  type ManagementRecord
} from '../types/management'

const isMockEnabled = import.meta.env.DEV && import.meta.env.VITE_ENABLE_MOCK === 'true'
const memoryRecords = structuredClone(ADMIN_MODULE_RECORDS)

function wait(milliseconds: number): Promise<void> {
  return new Promise((resolve) => window.setTimeout(resolve, milliseconds))
}

function matchesQuery(record: ManagementRecord, query: ManagementQuery): boolean {
  const normalizedKeyword = query.keyword.trim().toLocaleLowerCase('zh-CN')
  const matchesKeyword =
    normalizedKeyword.length === 0 ||
    Object.values(record.values).some((value) =>
      value.toLocaleLowerCase('zh-CN').includes(normalizedKeyword)
    )
  const matchesFilters = Object.entries(query.filters).every(([key, value]) => {
    if (!value) return true
    if (key !== 'status') return record.values[key] === value
    const normalized: Record<string, BusinessStatus> = {
      SUBMITTED: BusinessStatus.PENDING, UNPAID: BusinessStatus.PENDING,
      OPEN: BusinessStatus.PENDING, DRAFT: BusinessStatus.PENDING,
      APPROVED: BusinessStatus.COMPLETED, PAID: BusinessStatus.COMPLETED,
      RESOLVED: BusinessStatus.COMPLETED, ENDED: BusinessStatus.INACTIVE,
      WITHDRAWN: BusinessStatus.INACTIVE, VOID: BusinessStatus.INACTIVE,
      CANCELLED: BusinessStatus.INACTIVE, SUCCESS: BusinessStatus.COMPLETED,
      FAILURE: BusinessStatus.REJECTED
    }
    return record.status === (normalized[value] ?? value)
  })
  return matchesKeyword && matchesFilters
}

function paginate(records: ManagementRecord[], query: ManagementQuery): PageResponse<ManagementRecord> {
  const total = records.length
  const pages = Math.max(1, Math.ceil(total / query.size))
  const start = (query.page - 1) * query.size
  return {
    records: records.slice(start, start + query.size),
    page: query.page,
    size: query.size,
    total,
    pages
  }
}

export async function loadManagementPage(
  moduleKey: AdminModuleKey,
  query: ManagementQuery
): Promise<ManagementPageData> {
  const config = ADMIN_MODULE_CONFIGS[moduleKey]
  if (!isMockEnabled) {
    return { config, page: await getManagementRecords(moduleKey, query) }
  }
  await wait(220)
  const matches = memoryRecords[moduleKey].filter((record) => matchesQuery(record, query))
  return { config, page: paginate(matches, query) }
}

export async function addManagementRecord(
  moduleKey: AdminModuleKey,
  input: CreateManagementRecordInput
): Promise<ManagementRecord> {
  if (!isMockEnabled) return createManagementRecord(moduleKey, input)
  await wait(360)
  const config = ADMIN_MODULE_CONFIGS[moduleKey]
  const firstTextColumn = config.columns.find((column) => column.kind !== 'status')
  const values: Record<string, string> = {}
  for (const column of config.columns) {
    if (column.kind !== 'status') values[column.key] = '--'
  }
  if (firstTextColumn) values[firstTextColumn.key] = input.name
  if (config.columns[1]) values[config.columns[1].key] = input.code || '--'
  const record: ManagementRecord = {
    id: `${moduleKey}-${Date.now()}`,
    status: moduleKey === AdminModuleKey.ANNOUNCEMENTS ? BusinessStatus.PENDING : BusinessStatus.ACTIVE,
    values
  }
  memoryRecords[moduleKey].unshift(record)
  return structuredClone(record)
}

export async function addStudentAccount(input: CreateStudentAccountInput): Promise<void> {
  if (!isMockEnabled) {
    await createStudentAccountRequest(input)
    return
  }
  await wait(360)
  if (memoryRecords[AdminModuleKey.STUDENTS].some((record) => record.values.studentNo === input.studentNo)) {
    throw new Error('学号已存在')
  }
  memoryRecords[AdminModuleKey.STUDENTS].unshift({
    id: `student-${Date.now()}`,
    status: BusinessStatus.ACTIVE,
    values: {
      studentNo: input.studentNo, name: input.displayName, college: input.college,
      room: '--', phone: input.phone || '--'
    }
  })
}

export async function resetStudentInitialPassword(id: string, password: string): Promise<void> {
  if (!isMockEnabled) return resetStudentPasswordRequest(id, password)
  await wait(240)
  if (!memoryRecords[AdminModuleKey.STUDENTS].some((record) => record.id === id)) {
    throw new Error('学生不存在')
  }
}

export async function addManagerAccount(input: CreateManagerAccountInput): Promise<string> {
  if (!isMockEnabled) return createManagerAccountRequest(input)
  await wait(360)
  const id = `manager-${Date.now()}`
  memoryRecords[AdminModuleKey.MANAGERS].unshift({
    id,
    status: BusinessStatus.ACTIVE,
    values: {
      jobNo: input.jobNo, name: input.displayName, buildings: '--',
      shift: input.shiftName, phone: input.phone || '--'
    }
  })
  return id
}

export async function setManagerBuildings(id: string, buildingIds: string[]): Promise<void> {
  if (!isMockEnabled) return assignManagerBuildings(id, buildingIds)
  await wait(240)
  const manager = memoryRecords[AdminModuleKey.MANAGERS].find((item) => item.id === id)
  if (manager) manager.values.buildings = buildingIds.map((buildingId) =>
    memoryRecords[AdminModuleKey.BUILDINGS].find((item) => item.id === buildingId)?.values.name ?? buildingId
  ).join('、')
}

export async function loadBuildingOptions(): Promise<BuildingOption[]> {
  if (!isMockEnabled) return getBuildingOptions()
  return memoryRecords[AdminModuleKey.BUILDINGS].map((record) => ({ id: record.id, label: record.values.name ?? '楼栋' }))
}

export async function addRoom(input: CreateRoomInput): Promise<void> {
  if (!isMockEnabled) return createRoomRequest(input)
  await wait(360)
  memoryRecords[AdminModuleKey.ROOMS].unshift({
    id: `room-${Date.now()}`,
    status: BusinessStatus.ACTIVE,
    values: {
      building: memoryRecords[AdminModuleKey.BUILDINGS].find((item) => item.id === input.buildingId)?.values.name ?? '--',
      roomNo: input.roomNo, type: input.roomType === 'FOUR_PERSON' ? '四人间' : '六人间', beds: String(input.capacity),
      available: String(input.capacity), facilities: input.facilities || '--'
    }
  })
}

export async function loadStudentOptions(): Promise<StudentOption[]> {
  if (!isMockEnabled) return getStudentOptions()
  return memoryRecords[AdminModuleKey.STUDENTS].map((record) => ({
    id: record.id, label: `${record.values.name ?? '学生'}（${record.values.studentNo ?? '学号未知'}）`
  }))
}

export async function addFeeBill(input: CreateFeeBillInput): Promise<void> {
  if (!isMockEnabled) return createFeeBillRequest(input)
  await wait(360)
  const student = memoryRecords[AdminModuleKey.STUDENTS].find((item) => item.id === input.studentId)
  memoryRecords[AdminModuleKey.FEES].unshift({
    id: `bill-${Date.now()}`,
    status: BusinessStatus.PENDING,
    values: {
      billNo: `TEST-${Date.now()}`, student: student?.values.name ?? '--',
      type: input.billType, amount: `¥ ${input.amount.toFixed(2)}`,
      dueDate: input.dueDate, paidAt: '--'
    }
  })
}

export async function loadAvailableBeds(buildingId?: string): Promise<AvailableBedOption[]> {
  if (!isMockEnabled) return getAvailableBeds(buildingId)
  return [
    { id: '1', label: '桃园一号楼 301 - 1号床（ID 1）' },
    { id: '3', label: '桃园一号楼 301 - 3号床（ID 3）' }
  ]
}

export async function runManagementAction(
  moduleKey: AdminModuleKey,
  recordId: string,
  action: ManagementAction,
  input: ManagementActionInput
): Promise<void> {
  if (!isMockEnabled) return executeManagementAction(moduleKey, recordId, action, input)
  await wait(420)
  const record = memoryRecords[moduleKey].find((item) => item.id === recordId)
  if (!record) throw new Error('记录不存在或已被删除')
  if (action === 'reject') record.status = BusinessStatus.REJECTED
  else if (action === 'accept') record.status = BusinessStatus.PROCESSING
  else if (action === 'publish') record.status = BusinessStatus.PUBLISHED
  else if (action === 'withdraw') record.status = BusinessStatus.INACTIVE
  else record.status = BusinessStatus.COMPLETED
}
