import { http, type components } from '@dorm/shared'

type Schemas = components['schemas']

export function getCurrentStudent(): Promise<Schemas['StudentVO']> {
  return http.get<Schemas['StudentVO']>('/v1/students/current')
}
export function getCurrentAccommodation(): Promise<Schemas['AccommodationRecordVO'] | null> {
  return http.getNullable<Schemas['AccommodationRecordVO']>('/v1/accommodation-records/current')
}
export function getAccommodationApplications(): Promise<Schemas['PageResponseAccommodationApplicationVO']> {
  return http.get<Schemas['PageResponseAccommodationApplicationVO']>('/v1/accommodation-applications', { params: { page: 1, size: 100 } })
}
export function getRepairOrders(): Promise<Schemas['PageResponseRepairOrderVO']> {
  return http.get<Schemas['PageResponseRepairOrderVO']>('/v1/repair-orders', { params: { page: 1, size: 100 } })
}
export function getVisitorApplications(): Promise<Schemas['PageResponseVisitorApplicationVO']> {
  return http.get<Schemas['PageResponseVisitorApplicationVO']>('/v1/visitor-applications', { params: { page: 1, size: 100 } })
}
export function getAnnouncements(): Promise<Schemas['PageResponseAnnouncementVO']> {
  return http.get<Schemas['PageResponseAnnouncementVO']>('/v1/announcements', { params: { page: 1, size: 100 } })
}
export function getFeeBills(): Promise<Schemas['PageResponseFeeBillVO']> {
  return http.get<Schemas['PageResponseFeeBillVO']>('/v1/fee-bills', { params: { page: 1, size: 100 } })
}
export function getActiveBuildings(page: number): Promise<Schemas['PageResponseBuildingVO']> {
  return http.get<Schemas['PageResponseBuildingVO']>('/v1/buildings', { params: { page, size: 100, status: 'ACTIVE' } })
}
export async function createAccommodationApplication(input: Schemas['CreateAccommodationApplicationRequest']): Promise<void> {
  await http.post<Schemas['IdVO']>('/v1/accommodation-applications', input)
}
export async function withdrawAccommodationApplication(id: string, reason: string): Promise<void> {
  await http.postVoid(`/v1/accommodation-applications/${encodeURIComponent(id)}/withdraw`, { reason })
}
export async function createRepairOrder(input: Schemas['CreateRepairOrderRequest']): Promise<void> {
  await http.post<Schemas['IdVO']>('/v1/repair-orders', input)
}
export async function createVisitorApplication(input: Schemas['CreateVisitorApplicationRequest']): Promise<void> {
  await http.post<Schemas['IdVO']>('/v1/visitor-applications', input)
}
export async function cancelVisitorApplication(id: string): Promise<void> {
  await http.postVoid(`/v1/visitor-applications/${encodeURIComponent(id)}/cancel`, { reason: '学生主动取消预约' })
}
export async function updateStudentProfile(input: Schemas['UpdateOwnProfileRequest']): Promise<void> {
  await http.patchVoid('/v1/students/current', input)
}
