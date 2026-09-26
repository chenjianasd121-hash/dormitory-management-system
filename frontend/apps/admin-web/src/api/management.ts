import { http, type components, type PageResponse } from '@dorm/shared'

import {
  AdminModuleKey,
  BusinessStatus,
  type AvailableBedOption,
  type CreateManagementRecordInput,
  type ManagementAction,
  type ManagementActionInput,
  type ManagementQuery,
  type ManagementRecord
} from '../types/management'

type Schemas = components['schemas']
type GeneratedPage<T> = { records?: T[]; page?: number; size?: number; total?: number; pages?: number }

function value(input: unknown): string {
  return input === null || input === undefined || input === '' ? '--' : String(input)
}

function date(input: string | undefined): string {
  return input ? input.replace('T', ' ').replace(/\+08:00$/, '') : '--'
}

function status(input: string | undefined, severity?: string): BusinessStatus {
  if (severity === 'HIGH' && input === 'OPEN') return BusinessStatus.HIGH_RISK
  if (['ACTIVE', 'AVAILABLE'].includes(input ?? '')) return BusinessStatus.ACTIVE
  if (['PENDING', 'SUBMITTED', 'UNPAID', 'OPEN', 'DRAFT'].includes(input ?? '')) return BusinessStatus.PENDING
  if (['PROCESSING'].includes(input ?? '')) return BusinessStatus.PROCESSING
  if (['COMPLETED', 'APPROVED', 'PAID', 'RESOLVED', 'SUCCESS'].includes(input ?? '')) return BusinessStatus.COMPLETED
  if (['REJECTED', 'DENIED', 'FAILURE'].includes(input ?? '')) return BusinessStatus.REJECTED
  if (input === 'PUBLISHED') return BusinessStatus.PUBLISHED
  return BusinessStatus.INACTIVE
}

function row(id: string | undefined, state: string | undefined, values: Record<string, string>, severity?: string): ManagementRecord {
  const labels: Record<string, string> = {
    ACTIVE: '正常', INACTIVE: '停用', AVAILABLE: '可用', OCCUPIED: '已占用',
    SUBMITTED: '待审批', APPROVED: '已通过', REJECTED: '已驳回', WITHDRAWN: '已撤回',
    PENDING: '待处理', PROCESSING: '处理中', COMPLETED: '已完成', CANCELLED: '已取消',
    UNPAID: '待缴费', PAID: '已缴费', VOID: '已作废', DRAFT: '草稿',
    PUBLISHED: '已发布', OPEN: '待处理', RESOLVED: '已解决',
    SUCCESS: '成功', FAILURE: '失败', DENIED: '已拒绝', ENDED: '已结束'
  }
  return { id: id ?? crypto.randomUUID(), status: status(state, severity), statusLabel: labels[state ?? ''], values }
}

function page<T>(source: GeneratedPage<T>, records: ManagementRecord[]): PageResponse<ManagementRecord> {
  return {
    records,
    page: source.page ?? 1,
    size: source.size ?? 10,
    total: source.total ?? records.length,
    pages: source.pages ?? (records.length > 0 ? 1 : 0)
  }
}

function params(moduleKey: AdminModuleKey, query: ManagementQuery): Record<string, string | number> {
  const parameters: Record<string, string | number> = { page: query.page, size: query.size, keyword: query.keyword.trim() }
  const selectedStatus = query.filters.status
  if (selectedStatus) {
    if (moduleKey === AdminModuleKey.AUDIT) parameters.result = selectedStatus
    else if (moduleKey !== AdminModuleKey.ROLES) parameters.status = selectedStatus
  }
  return parameters
}

export async function getManagementRecords(moduleKey: AdminModuleKey, query: ManagementQuery): Promise<PageResponse<ManagementRecord>> {
  const queryParams = params(moduleKey, query)
  switch (moduleKey) {
    case AdminModuleKey.STUDENTS: {
      const data = await http.get<Schemas['PageResponseStudentVO']>('/v1/students', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        studentNo: value(item.studentNo), name: value(item.name), college: value(item.college),
        room: value(item.room), phone: value(item.phone)
      })))
    }
    case AdminModuleKey.MANAGERS: {
      const data = await http.get<Schemas['PageResponseManagerVO']>('/v1/dorm-managers', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        jobNo: value(item.jobNo), name: value(item.name), buildings: value(item.buildings),
        shift: value(item.shiftName), phone: value(item.phone)
      })))
    }
    case AdminModuleKey.ROLES: {
      const items = await http.get<Schemas['RoleVO'][]>('/v1/roles')
      const filtered = items.filter((item) => {
        const matchesKeyword = !query.keyword || `${item.name ?? ''}${item.code ?? ''}`.includes(query.keyword)
        const matchesStatus = !query.filters.status || (item.enabled ? 'ACTIVE' : 'INACTIVE') === query.filters.status
        return matchesKeyword && matchesStatus
      })
      return page({ page: 1, size: query.size, total: filtered.length, pages: filtered.length ? 1 : 0 },
        filtered.map((item) => row(item.id, item.enabled ? 'ACTIVE' : 'INACTIVE', {
          name: value(item.name), code: value(item.code), memberCount: value(item.memberCount),
          scope: value(item.dataScope)
        })))
    }
    case AdminModuleKey.BUILDINGS: {
      const data = await http.get<Schemas['PageResponseBuildingVO']>('/v1/buildings', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        name: value(item.name), area: value(item.campus), floors: value(item.floorCount), beds: value(item.totalBeds),
        occupied: value(item.occupiedBeds), manager: value(item.manager)
      })))
    }
    case AdminModuleKey.ROOMS: {
      const data = await http.get<Schemas['PageResponseRoomVO']>('/v1/rooms', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        building: value(item.buildingName), roomNo: value(item.roomNo),
        type: item.roomType === 'FOUR_PERSON' ? '四人间' : item.roomType === 'SIX_PERSON' ? '六人间' : value(item.roomType),
        beds: value(item.capacity), available: value(item.availableBeds), facilities: value(item.facilities)
      })))
    }
    case AdminModuleKey.ACCOMMODATION: {
      const data = await http.get<Schemas['PageResponseAccommodationRecordVO']>('/v1/accommodation-records', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        studentNo: value(item.studentNo), name: value(item.studentName),
        location: `${value(item.buildingName)} ${value(item.roomNo)}-${value(item.bedNo)}`,
        checkInDate: value(item.checkInDate)
      })))
    }
    case AdminModuleKey.APPLICATIONS: {
      const data = await http.get<Schemas['PageResponseAccommodationApplicationVO']>('/v1/accommodation-applications', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        orderNo: value(item.requestNo), applicant: `${value(item.studentName)}（${value(item.studentNo)}）`,
        type: value(item.applicationType), target: value(item.desiredBuildingName ?? item.desiredCampus),
        submittedAt: date(item.submittedAt), desiredBuildingId: item.desiredBuildingId ?? '',
        desiredRoomType: item.desiredRoomType ?? '', plannedDate: value(item.plannedDate),
        reason: value(item.reason), decisionReason: value(item.decisionReason)
      })))
    }
    case AdminModuleKey.REPAIRS: {
      const data = await http.get<Schemas['PageResponseRepairOrderVO']>('/v1/repair-orders', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        orderNo: value(item.orderNo), category: value(item.category), location: value(item.location),
        reporter: value(item.studentName), assignee: value(item.handlerName), createdAt: date(item.createdAt),
        title: value(item.title), description: value(item.description), actionNote: value(item.actionNote)
      })))
    }
    case AdminModuleKey.VISITORS: {
      const data = await http.get<Schemas['PageResponseVisitorApplicationVO']>('/v1/visitor-applications', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        visitor: value(item.visitorName), phone: value(item.visitorPhone), student: value(item.studentName),
        building: value(item.buildingName), visitTime: date(item.visitTime), purpose: value(item.purpose)
      })))
    }
    case AdminModuleKey.ANNOUNCEMENTS: {
      const data = await http.get<Schemas['PageResponseAnnouncementVO']>('/v1/announcements', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        title: value(item.title), scope: item.scopeType === 'ALL' ? '全校学生宿舍' : value(item.buildingName),
        publisher: value(item.publisherName), publishedAt: date(item.publishedAt), content: value(item.content)
      })))
    }
    case AdminModuleKey.FEES: {
      const data = await http.get<Schemas['PageResponseFeeBillVO']>('/v1/fee-bills', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        billNo: value(item.billNo), student: value(item.studentName), type: value(item.billType),
        amount: `¥ ${value(item.amount)}`, dueDate: value(item.dueDate), paidAt: date(item.paidAt)
      })))
    }
    case AdminModuleKey.EXCEPTIONS: {
      const data = await http.get<Schemas['PageResponseUtilityAlertVO']>('/v1/utility-alerts', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.status, {
        eventNo: value(item.eventNo), title: value(item.title), location: value(item.buildingName),
        level: value(item.severity), reportedAt: date(item.createdAt), owner: value(item.assigneeName)
      }, item.severity)))
    }
    case AdminModuleKey.AUDIT: {
      const data = await http.get<Schemas['PageResponseAuditLogVO']>('/v1/audit-logs', { params: queryParams })
      return page(data, (data.records ?? []).map((item) => row(item.id, item.result, {
        operator: value(item.operatorName), module: value(item.resourceType), action: value(item.summary ?? item.actionCode),
        ip: value(item.clientIp), traceId: value(item.traceId), createdAt: date(item.createdAt)
      })))
    }
  }
}

export async function createManagementRecord(moduleKey: AdminModuleKey, input: CreateManagementRecordInput): Promise<ManagementRecord> {
  if (moduleKey === AdminModuleKey.BUILDINGS) {
    const body: Schemas['CreateBuildingRequest'] = {
      name: input.name,
      code: input.code,
      campus: input.remark.trim(),
      floorCount: input.floorCount,
      ...(input.managerPhone.trim() ? { managerPhone: input.managerPhone.trim() } : {})
    }
    const created = await http.post<Schemas['IdVO']>('/v1/buildings', body)
    return row(created.id, 'ACTIVE', {
      name: input.name,
      area: body.campus,
      floors: String(body.floorCount),
      beds: '--',
      occupied: '0',
      manager: '--'
    })
  }
  if (moduleKey === AdminModuleKey.ANNOUNCEMENTS) {
    const body: Schemas['CreateAnnouncementRequest'] = {
      title: input.name.trim(),
      content: input.remark.trim(),
      scopeType: 'ALL'
    }
    const created = await http.post<Schemas['IdVO']>('/v1/announcements', body)
    return row(created.id, 'PENDING', {
      title: input.name,
      scope: '全校学生宿舍',
      publisher: '--',
      publishedAt: '--',
      readRate: '--'
    })
  }
  throw new Error('该业务需要领域专用表单，当前页面仅支持查询与状态操作')
}

export interface CreateStudentAccountInput {
  studentNo: string
  displayName: string
  college: string
  majorClass: string
  phone: string
  initialPassword: string
}

export async function createStudentAccount(input: CreateStudentAccountInput): Promise<void> {
  const body: Schemas['CreateStudentRequest'] = {
    studentNo: input.studentNo.trim(),
    displayName: input.displayName.trim(),
    college: input.college.trim(),
    majorClass: input.majorClass.trim(),
    ...(input.phone.trim() ? { phone: input.phone.trim() } : {}),
    initialPassword: input.initialPassword
  }
  await http.post<Schemas['IdVO']>('/v1/students', body)
}

export async function resetStudentPassword(id: string, initialPassword: string): Promise<void> {
  await http.postVoid(`/v1/students/${encodeURIComponent(id)}/reset-password`, { initialPassword })
}

export interface CreateManagerAccountInput {
  jobNo: string
  username: string
  displayName: string
  shiftName: string
  phone: string
  buildingIds: string[]
  initialPassword: string
}

export async function createManagerAccount(input: CreateManagerAccountInput): Promise<string> {
  const body: Schemas['CreateManagerRequest'] = {
    jobNo: input.jobNo.trim(),
    username: input.username.trim(),
    displayName: input.displayName.trim(),
    shiftName: input.shiftName.trim(),
    ...(input.phone.trim() ? { phone: input.phone.trim() } : {}),
    initialPassword: input.initialPassword
  }
  const created = await http.post<Schemas['IdVO']>('/v1/dorm-managers', body)
  if (!created.id) throw new Error('宿管员已创建，但后端未返回账号 ID；请刷新列表核对')
  return created.id
}

export async function assignManagerBuildings(id: string, buildingIds: string[]): Promise<void> {
  const body: Schemas['UpdateBuildingAssignmentsRequest'] = { buildingIds: buildingIds.map(Number) }
  await http.putVoid(`/v1/dorm-managers/${encodeURIComponent(id)}/building-assignments`, body)
}

export interface CreateRoomInput {
  buildingId: string
  roomNo: string
  floorNo: number
  roomType: string
  capacity: number
  facilities: string
}

export interface BuildingOption {
  id: string
  label: string
}

export async function getBuildingOptions(): Promise<BuildingOption[]> {
  const result: BuildingOption[] = []
  let currentPage = 1
  let pages = 1
  while (currentPage <= pages) {
    const data = await http.get<Schemas['PageResponseBuildingVO']>('/v1/buildings', {
      params: { page: currentPage, size: 100, status: 'ACTIVE' }
    })
    result.push(...(data.records ?? []).flatMap((building) => building.id ? [{
      id: building.id,
      label: `${building.name ?? '楼栋'}（${building.campus ?? '校区'}）`
    }] : []))
    pages = data.pages ?? 1
    currentPage += 1
  }
  return result
}

export async function createRoom(input: CreateRoomInput): Promise<void> {
  const body: Schemas['CreateRoomRequest'] = {
    buildingId: Number(input.buildingId),
    roomNo: input.roomNo.trim(),
    floorNo: input.floorNo,
    roomType: input.roomType.trim(),
    capacity: input.capacity,
    facilities: input.facilities.trim()
  }
  await http.post<Schemas['IdVO']>('/v1/rooms', body)
}

export interface StudentOption {
  id: string
  label: string
}

export interface CreateFeeBillInput {
  studentId: string
  billType: 'ACCOMMODATION' | 'UTILITY' | 'OTHER'
  billingPeriod: string
  amount: number
  dueDate: string
}

export async function getStudentOptions(): Promise<StudentOption[]> {
  const result: StudentOption[] = []
  let currentPage = 1
  let pages = 1
  while (currentPage <= pages) {
    const data = await http.get<Schemas['PageResponseStudentVO']>('/v1/students', {
      params: { page: currentPage, size: 100, status: 'ACTIVE' }
    })
    result.push(...(data.records ?? []).flatMap((student) => student.id ? [{
      id: student.id,
      label: `${student.name ?? '学生'}（${student.studentNo ?? '学号未知'}）`
    }] : []))
    pages = data.pages ?? 1
    currentPage += 1
  }
  return result
}

export async function createFeeBill(input: CreateFeeBillInput): Promise<void> {
  const body: Schemas['CreateFeeBillRequest'] = {
    studentId: Number(input.studentId),
    billType: input.billType,
    billingPeriod: input.billingPeriod.trim(),
    amount: input.amount,
    dueDate: input.dueDate
  }
  await http.post<Schemas['IdVO']>('/v1/fee-bills', body)
}

export async function getAvailableBeds(buildingId?: string): Promise<AvailableBedOption[]> {
  const result: AvailableBedOption[] = []
  let currentPage = 1
  let pages = 1
  while (currentPage <= pages) {
    const data = await http.get<Schemas['PageResponseBedVO']>('/v1/beds', {
      params: { page: currentPage, size: 100, status: 'AVAILABLE', ...(buildingId ? { buildingId } : {}) }
    })
    result.push(...(data.records ?? []).flatMap((bed) => bed.id ? [{
      id: bed.id,
      label: `${bed.buildingName ?? '楼栋'} ${bed.roomNo ?? '房间'} - ${bed.bedNo ?? '床'}号床（ID ${bed.id}）`
    }] : []))
    pages = data.pages ?? 1
    currentPage += 1
  }
  return result
}

export async function executeManagementAction(
  moduleKey: AdminModuleKey,
  recordId: string,
  action: ManagementAction,
  input: ManagementActionInput
): Promise<void> {
  const id = encodeURIComponent(recordId)
  if (moduleKey === AdminModuleKey.APPLICATIONS) {
    if (action === 'approve') return http.postVoid(`/v1/accommodation-applications/${id}/approve`, {
      bedId: input.bedId || null,
      remark: input.note || '审批通过'
    })
    if (action === 'reject') return http.postVoid(`/v1/accommodation-applications/${id}/reject`, { reason: input.note })
  }
  if (moduleKey === AdminModuleKey.REPAIRS) {
    if (action === 'accept') return http.postVoid(`/v1/repair-orders/${id}/accept`, { note: input.note || '已受理' })
    if (action === 'complete') return http.postVoid(`/v1/repair-orders/${id}/complete`, { result: input.note })
  }
  if (moduleKey === AdminModuleKey.VISITORS) {
    if (action === 'approve') return http.postVoid(`/v1/visitor-applications/${id}/approve`, { note: input.note || '核验通过' })
    if (action === 'reject') return http.postVoid(`/v1/visitor-applications/${id}/reject`, { reason: input.note })
  }
  if (moduleKey === AdminModuleKey.ANNOUNCEMENTS) {
    if (action === 'publish') return http.postVoid(`/v1/announcements/${id}/publish`, { note: input.note || '审核发布' })
    if (action === 'withdraw') return http.postVoid(`/v1/announcements/${id}/withdraw`, { reason: input.note })
  }
  if (moduleKey === AdminModuleKey.FEES && action === 'pay') {
    return http.postVoid(`/v1/fee-bills/${id}/payment-registration`, { paymentReference: input.note })
  }
  if (moduleKey === AdminModuleKey.EXCEPTIONS) {
    if (action === 'accept') return http.postVoid(`/v1/utility-alerts/${id}/accept`, { note: input.note || '已受理' })
    if (action === 'resolve') return http.postVoid(`/v1/utility-alerts/${id}/resolve`, { resolution: input.note })
  }
  throw new Error('当前记录不支持该操作')
}
