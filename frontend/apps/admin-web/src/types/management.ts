import type { PageQuery, PageResponse } from '@dorm/shared'

export const AdminModuleKey = {
  STUDENTS: 'students',
  MANAGERS: 'managers',
  ROLES: 'roles',
  BUILDINGS: 'buildings',
  ROOMS: 'rooms',
  ACCOMMODATION: 'accommodation',
  APPLICATIONS: 'applications',
  REPAIRS: 'repairs',
  VISITORS: 'visitors',
  ANNOUNCEMENTS: 'announcements',
  FEES: 'fees',
  EXCEPTIONS: 'exceptions',
  AUDIT: 'audit'
} as const

export type AdminModuleKey = (typeof AdminModuleKey)[keyof typeof AdminModuleKey]

export const BusinessStatus = {
  ACTIVE: 'ACTIVE',
  INACTIVE: 'INACTIVE',
  PENDING: 'PENDING',
  PROCESSING: 'PROCESSING',
  COMPLETED: 'COMPLETED',
  REJECTED: 'REJECTED',
  OVERDUE: 'OVERDUE',
  HIGH_RISK: 'HIGH_RISK',
  PUBLISHED: 'PUBLISHED'
} as const

export type BusinessStatus = (typeof BusinessStatus)[keyof typeof BusinessStatus]

export type StatusTone = 'success' | 'warning' | 'danger' | 'primary' | 'info'

export interface StatusPresentation {
  label: string
  tone: StatusTone
}

export interface ManagementColumn {
  key: string
  label: string
  minWidth?: number
  width?: number
  align?: 'left' | 'center' | 'right'
  kind?: 'text' | 'status'
}

export interface ManagementFilterOption {
  label: string
  value: string
}

export interface ManagementFilter {
  key: string
  label: string
  placeholder: string
  options: ManagementFilterOption[]
}

export interface ManagementRecord {
  id: string
  values: Record<string, string>
  status: BusinessStatus
  statusLabel?: string
}

export interface AdminModuleConfig {
  key: AdminModuleKey
  title: string
  subtitle: string
  entityLabel: string
  createLabel: string | null
  primaryActionLabel: string | null
  primaryActionConfirm: boolean
  keywordPlaceholder: string
  columns: ManagementColumn[]
  filters: ManagementFilter[]
}

export interface ManagementQuery extends PageQuery {
  keyword: string
  filters: Record<string, string>
}

export interface ManagementPageData {
  config: AdminModuleConfig
  page: PageResponse<ManagementRecord>
}

export interface CreateManagementRecordInput {
  name: string
  code: string
  remark: string
  floorCount: number
  managerPhone: string
}

export type ManagementAction = 'approve' | 'reject' | 'accept' | 'complete' | 'publish' | 'withdraw' | 'pay' | 'resolve'

export interface ManagementActionInput {
  bedId?: string
  note?: string
}

export interface AvailableBedOption {
  id: string
  label: string
}
