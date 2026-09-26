import { http, type components } from '@dorm/shared'

export type DashboardOverview = components['schemas']['DashboardOverviewVO']

export function getDashboardOverview(): Promise<DashboardOverview> {
  return http.get<DashboardOverview>('/v1/dashboard/overview')
}

export async function handleUtilityAlert(id: string): Promise<void> {
  await http.postVoid(`/v1/utility-alerts/${encodeURIComponent(id)}/accept`, { note: '从运营看板受理' })
}
