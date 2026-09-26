import { type components } from '@dorm/shared'

import {
  cancelVisitorApplication,
  createAccommodationApplication,
  createRepairOrder,
  createVisitorApplication,
  getAccommodationApplications,
  getActiveBuildings,
  getAnnouncements,
  getCurrentAccommodation,
  getCurrentStudent,
  getFeeBills,
  getRepairOrders,
  getVisitorApplications,
  updateStudentProfile,
  withdrawAccommodationApplication
} from '../api/student'
import { STUDENT_PORTAL_FIXTURE } from '../fixtures/student-fixture'
import {
  ApplicationType,
  PortalSectionKey,
  PortalStatus,
  type AccommodationDetail,
  type PortalRecord,
  type StudentPortalSnapshot,
  type StudentSubmission
} from '../types/student'

type Schemas = components['schemas']

const isMockEnabled = import.meta.env.DEV && import.meta.env.VITE_ENABLE_MOCK === 'true'
const mockSnapshot = structuredClone(STUDENT_PORTAL_FIXTURE)

export interface StudentBuildingOption {
  id: string
  name: string
  campus: string
}

export async function loadStudentBuildings(): Promise<StudentBuildingOption[]> {
  if (isMockEnabled) return [{ id: '1', name: '银杏苑 2 栋', campus: '主校区' }]
  const buildings: StudentBuildingOption[] = []
  let currentPage = 1
  let pages = 1
  while (currentPage <= pages) {
    const result = await getActiveBuildings(currentPage)
    buildings.push(...(result.records ?? []).flatMap((item) => item.id ? [{
      id: item.id, name: item.name ?? '楼栋', campus: item.campus ?? '主校区'
    }] : []))
    pages = result.pages ?? 1
    currentPage += 1
  }
  return buildings
}

function wait(milliseconds: number): Promise<void> {
  return new Promise((resolve) => window.setTimeout(resolve, milliseconds))
}

function record(id: string | undefined, status: PortalStatus, values: Record<string, string>): PortalRecord {
  return { id: id ?? crypto.randomUUID(), status, values }
}

function portalStatus(status: string | undefined): PortalStatus {
  switch (status) {
    case 'ACTIVE': return PortalStatus.ACTIVE
    case 'SUBMITTED':
    case 'PENDING': return PortalStatus.PENDING
    case 'PROCESSING': return PortalStatus.PROCESSING
    case 'APPROVED': return PortalStatus.APPROVED
    case 'COMPLETED':
    case 'PAID':
    case 'RESOLVED': return PortalStatus.COMPLETED
    case 'REJECTED': return PortalStatus.REJECTED
    case 'CANCELLED':
    case 'WITHDRAWN':
    case 'VOID': return PortalStatus.CANCELLED
    case 'UNPAID': return PortalStatus.UNPAID
    case 'PUBLISHED': return PortalStatus.PUBLISHED
    default: return PortalStatus.PENDING
  }
}

function dateTime(value: string | undefined): string {
  return value ? value.replace('T', ' ').replace(/\+08:00$/, '') : '--'
}

function applicationLabel(type: string | undefined): string {
  return ({ CHECK_IN: '入住申请', TRANSFER: '调宿申请', CHECK_OUT: '退宿申请' } as Record<string, string>)[type ?? ''] ?? '住宿申请'
}

function currentAccommodation(source: Schemas['AccommodationRecordVO']): AccommodationDetail {
  return {
    id: source.id ?? '',
    area: source.campus ?? '--',
    building: source.buildingName ?? '--',
    room: source.roomNo ?? '--',
    bed: source.bedNo ? `${source.bedNo}号床` : '--',
    roomType: source.roomType === 'FOUR_PERSON' ? '四人间' : source.roomType === 'SIX_PERSON' ? '六人间' : source.roomType ?? '--',
    checkInDate: source.checkInDate ?? '--',
    manager: source.managerName ?? '--',
    managerPhone: source.managerPhone ?? '--',
    roommates: source.roommates ?? []
  }
}

async function fetchCurrentAccommodation(): Promise<AccommodationDetail | null> {
  const accommodation = await getCurrentAccommodation()
  return accommodation ? currentAccommodation(accommodation) : null
}

export async function loadStudentPortal(): Promise<StudentPortalSnapshot> {
  if (isMockEnabled) {
    await wait(160)
    return structuredClone(mockSnapshot)
  }
  const [student, accommodation, applications, repairs, visitors, announcements, bills] = await Promise.all([
    getCurrentStudent(),
    fetchCurrentAccommodation(),
    getAccommodationApplications(),
    getRepairOrders(),
    getVisitorApplications(),
    getAnnouncements(),
    getFeeBills()
  ])
  const applicationRecords = (applications.records ?? []).map((item) => record(item.id, portalStatus(item.status), {
    orderNo: item.requestNo ?? '--',
    type: applicationLabel(item.applicationType),
    submittedAt: dateTime(item.submittedAt),
    result: item.decisionReason ?? item.assignedLocation ?? (item.status === 'SUBMITTED' ? '等待宿管中心审核' : '--')
  }))
  const repairRecords = (repairs.records ?? []).map((item) => record(item.id, portalStatus(item.status), {
    orderNo: item.orderNo ?? '--', title: item.title ?? '--', location: item.location ?? '--',
    createdAt: dateTime(item.createdAt), assignee: item.handlerName ?? '待指派'
  }))
  const visitorRecords = (visitors.records ?? []).map((item) => record(item.id, portalStatus(item.status), {
    orderNo: item.requestNo ?? '--', visitor: item.visitorName ?? '--', phone: item.visitorPhone ?? '--',
    visitTime: dateTime(item.visitTime), purpose: item.purpose ?? '--'
  }))
  const announcementRecords = (announcements.records ?? []).map((item) => record(item.id, portalStatus(item.status), {
    title: item.title ?? '--', publisher: item.publisherName ?? '宿管中心', publishedAt: dateTime(item.publishedAt),
    scope: item.scopeType === 'ALL' ? '全校学生宿舍' : item.buildingName ?? '指定楼栋', content: item.content ?? ''
  }))
  const billRecords = (bills.records ?? []).map((item) => record(item.id, portalStatus(item.status), {
    billNo: item.billNo ?? '--', type: item.billType ?? '--', period: item.billingPeriod ?? '--',
    amount: `¥ ${item.amount ?? '0.00'}`, dueDate: item.dueDate ?? '--', paidAt: dateTime(item.paidAt)
  }))
  const pendingApplications = applicationRecords.filter((item) => item.status === PortalStatus.PENDING).length
  const processingRepairs = repairRecords.filter((item) =>
    item.status === PortalStatus.PENDING || item.status === PortalStatus.PROCESSING
  ).length
  const unpaidBills = (bills.records ?? []).filter((item) => item.status === 'UNPAID')
  const unpaidAmount = unpaidBills.reduce((sum, item) => sum + Number(item.amount ?? 0), 0)
  return {
    updatedAt: new Date().toISOString(),
    profile: {
      id: student.id ?? '', studentNo: student.studentNo ?? '--', name: student.name ?? '--',
      college: student.college ?? '--', majorClass: student.majorClass ?? '--', phone: student.phone ?? '',
      emergencyContact: student.emergencyContact ?? ''
    },
    accommodation,
    metrics: [
      { id: 'metric-accommodation', label: '当前住宿', value: accommodation?.building ?? '暂未入住', note: accommodation ? `${accommodation.room} · ${accommodation.bed}` : '提交入住申请后分配床位', tone: 'blue', routeName: 'StudentAccommodation' },
      { id: 'metric-application', label: '办理中申请', value: String(pendingApplications), note: pendingApplications ? '等待宿管中心审核' : '暂无待处理申请', tone: 'orange', routeName: 'StudentTransfer' },
      { id: 'metric-repair', label: '进行中报修', value: String(processingRepairs), note: processingRepairs ? '可在我的报修查看进度' : '暂无待处理报修', tone: 'green', routeName: 'StudentRepairs' },
      { id: 'metric-bill', label: '待缴账单', value: `¥ ${unpaidAmount.toFixed(2)}`, note: unpaidBills.length ? `共 ${unpaidBills.length} 笔待缴` : '暂无待缴账单', tone: 'red', routeName: 'StudentBills' }
    ],
    applications: applicationRecords,
    sections: {
      [PortalSectionKey.REPAIRS]: repairRecords,
      [PortalSectionKey.VISITORS]: visitorRecords,
      [PortalSectionKey.ANNOUNCEMENTS]: announcementRecords,
      [PortalSectionKey.BILLS]: billRecords
    }
  }
}

export async function createStudentRequest(input: StudentSubmission): Promise<void> {
  if (isMockEnabled) return createMockRequest(input)
  if (input.category === PortalSectionKey.REPAIRS) {
    await createRepairOrder({
      clientRequestId: crypto.randomUUID(), title: input.values.title ?? '宿舍设施报修',
      description: input.values.detail ?? '', category: 'GENERAL'
    })
    return
  }
  if (input.category === PortalSectionKey.VISITORS) {
    await createVisitorApplication({
      clientRequestId: crypto.randomUUID(), visitorName: input.values.name ?? '', visitorPhone: input.values.phone ?? '',
      visitTime: `${input.values.visitTime ?? ''}T12:00:00+08:00`, purpose: input.values.detail ?? ''
    })
    return
  }
  const type = input.category === ApplicationType.CHECK_IN ? 'CHECK_IN'
    : input.category === ApplicationType.TRANSFER ? 'TRANSFER' : 'CHECK_OUT'
  const plannedDate = input.values.arrivalDate ?? input.values.preferredDate ?? input.values.checkoutDate ?? ''
  await createAccommodationApplication({
    clientRequestId: crypto.randomUUID(), applicationType: type, plannedDate,
    desiredCampus: input.values.campus ?? '主校区',
    desiredBuildingId: input.values.targetBuilding ? Number(input.values.targetBuilding) : undefined,
    desiredRoomType: input.values.roomType ?? input.values.targetRoomType,
    reason: [input.values.destination, input.values.reason].filter(Boolean).join('；') || undefined
  })
}

export async function withdrawStudentApplication(id: string): Promise<void> {
  if (isMockEnabled) {
    const application = mockSnapshot.applications.find((item) => item.id === id)
    if (!application || application.status !== PortalStatus.PENDING) throw new Error('该申请已无法撤回')
    application.status = PortalStatus.CANCELLED
    return
  }
  await withdrawAccommodationApplication(id, '学生主动撤回申请')
}

export async function runStudentRecordAction(section: string, id: string): Promise<void> {
  if (isMockEnabled) {
    const visitor = mockSnapshot.sections.visitors.find((item) => item.id === id)
    if (visitor) visitor.status = PortalStatus.CANCELLED
    return
  }
  if (section === PortalSectionKey.VISITORS) await cancelVisitorApplication(id)
  else throw new Error('当前业务不支持在线支付，请按账单指引办理')
}

export async function saveStudentProfile(input: Record<string, string>): Promise<void> {
  if (isMockEnabled) {
    mockSnapshot.profile.phone = input.phone ?? mockSnapshot.profile.phone
    mockSnapshot.profile.emergencyContact = input.emergencyContact ?? mockSnapshot.profile.emergencyContact
    return
  }
  await updateStudentProfile({ phone: input.phone ?? '', emergencyContact: input.emergencyContact ?? '' })
}

async function createMockRequest(input: StudentSubmission): Promise<void> {
  await wait(180)
  const id = crypto.randomUUID()
  if (input.category === PortalSectionKey.REPAIRS) {
    mockSnapshot.sections.repairs.unshift(record(id, PortalStatus.PENDING, {
      orderNo: `BX${Date.now()}`, title: input.values.title ?? '宿舍设施报修', location: '当前住宿', createdAt: '刚刚', assignee: '待指派'
    }))
    return
  }
  if (input.category === PortalSectionKey.VISITORS) {
    mockSnapshot.sections.visitors.unshift(record(id, PortalStatus.PENDING, {
      orderNo: `FK${Date.now()}`, visitor: input.values.name ?? '--', phone: input.values.phone ?? '--',
      visitTime: input.values.visitTime ?? '--', purpose: input.values.detail ?? '--'
    }))
    return
  }
  mockSnapshot.applications.unshift(record(id, PortalStatus.PENDING, {
    orderNo: `SQ${Date.now()}`, type: input.values.applicationLabel ?? '住宿申请', submittedAt: '刚刚', result: '等待宿管中心审核'
  }))
}
