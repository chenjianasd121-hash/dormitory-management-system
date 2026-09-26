export const PortalStatus = {
  ACTIVE: 'ACTIVE',
  PENDING: 'PENDING',
  PROCESSING: 'PROCESSING',
  APPROVED: 'APPROVED',
  COMPLETED: 'COMPLETED',
  REJECTED: 'REJECTED',
  CANCELLED: 'CANCELLED',
  UNPAID: 'UNPAID',
  PAID: 'PAID',
  PUBLISHED: 'PUBLISHED'
} as const

export type PortalStatus = (typeof PortalStatus)[keyof typeof PortalStatus]

export const ApplicationType = {
  CHECK_IN: 'check-in',
  TRANSFER: 'transfer',
  CHECK_OUT: 'check-out'
} as const

export type ApplicationType = (typeof ApplicationType)[keyof typeof ApplicationType]

export const PortalSectionKey = {
  REPAIRS: 'repairs',
  VISITORS: 'visitors',
  ANNOUNCEMENTS: 'announcements',
  BILLS: 'bills'
} as const

export type PortalSectionKey = (typeof PortalSectionKey)[keyof typeof PortalSectionKey]

export interface StudentProfile {
  id: string
  studentNo: string
  name: string
  college: string
  majorClass: string
  phone: string
  emergencyContact: string
}

export interface AccommodationDetail {
  id: string
  area: string
  building: string
  room: string
  bed: string
  roomType: string
  checkInDate: string
  manager: string
  managerPhone: string
  roommates: string[]
}

export interface PortalMetric {
  id: string
  label: string
  value: string
  note: string
  tone: 'blue' | 'green' | 'orange' | 'red'
  routeName: string
}

export interface PortalRecord {
  id: string
  values: Record<string, string>
  status: PortalStatus
}

export interface PortalColumn {
  key: string
  label: string
  minWidth?: number
  width?: number
  kind?: 'text' | 'status'
}

export interface PortalSectionConfig {
  key: PortalSectionKey
  title: string
  subtitle: string
  createLabel: string | null
  primaryActionLabel: string | null
  keywordPlaceholder: string
  columns: PortalColumn[]
  createFields?: ApplicationField[]
}

export interface FormOption {
  label: string
  value: string
}

export interface ApplicationField {
  key: string
  label: string
  placeholder: string
  kind: 'input' | 'select' | 'textarea' | 'date'
  required: boolean
  options?: FormOption[]
}

export interface ApplicationPageConfig {
  type: ApplicationType
  title: string
  subtitle: string
  notice: string
  fields: ApplicationField[]
}

export interface StudentPortalSnapshot {
  updatedAt: string
  profile: StudentProfile
  accommodation: AccommodationDetail | null
  metrics: PortalMetric[]
  applications: PortalRecord[]
  sections: Record<PortalSectionKey, PortalRecord[]>
}

export interface StudentSubmission {
  category: string
  values: Record<string, string>
}
