export const MetricKind = {
  WATER: 'WATER',
  ELECTRICITY: 'ELECTRICITY',
  FEE: 'FEE',
  ALERT: 'ALERT'
} as const

export type MetricKind = (typeof MetricKind)[keyof typeof MetricKind]

export const TrendDirection = {
  UP: 'UP',
  DOWN: 'DOWN'
} as const

export type TrendDirection = (typeof TrendDirection)[keyof typeof TrendDirection]

export const AlertSeverity = {
  HIGH: 'HIGH',
  MEDIUM: 'MEDIUM',
  REVIEW: 'REVIEW'
} as const

export type AlertSeverity = (typeof AlertSeverity)[keyof typeof AlertSeverity]

export const ActivityTone = {
  SUCCESS: 'SUCCESS',
  INFO: 'INFO',
  MUTED: 'MUTED'
} as const

export type ActivityTone = (typeof ActivityTone)[keyof typeof ActivityTone]

export interface DashboardMetric {
  id: string
  kind: MetricKind
  label: string
  value: string
  unit: string | null
  comparisonLabel: string
  changeValue: string
  trendDirection: TrendDirection
  isFavorable: boolean
}

export interface UtilityTrendPoint {
  id: string
  date: string
  waterUsage: number
  electricityUsage: number
}

export interface UtilityAlert {
  id: string
  title: string
  description: string
  occurredAtLabel: string
  severity: AlertSeverity
  canHandle: boolean
}

export interface BuildingEnergyRanking {
  id: string
  rank: number
  buildingName: string
  electricityUsage: string
  waterUsage: string
  feeAmount: string
  yearOnYearChange: string
  trendDirection: TrendDirection
  isFavorable: boolean
}

export interface BillingProgress {
  id: string
  label: string
  percentage: number
  detail: string
  tone: 'PRIMARY' | 'ACCENT'
}

export interface WorkActivity {
  id: string
  occurredAt: string
  description: string
  tone: ActivityTone
}

export interface UtilityDashboardSnapshot {
  updatedAt: string
  metrics: DashboardMetric[]
  trend: UtilityTrendPoint[]
  alerts: UtilityAlert[]
  rankings: BuildingEnergyRanking[]
  billingProgress: BillingProgress[]
  activities: WorkActivity[]
}
