import { getDashboardOverview, handleUtilityAlert, type DashboardOverview } from '../api/dashboard'
import { DASHBOARD_FIXTURE } from '../fixtures/dashboard-fixture'
import type { UtilityDashboardSnapshot } from '../types/dashboard'
import { ActivityTone, AlertSeverity, MetricKind, TrendDirection } from '../types/dashboard'

const isMockEnabled = import.meta.env.DEV && import.meta.env.VITE_ENABLE_MOCK === 'true'

function wait(milliseconds: number): Promise<void> {
  return new Promise((resolve) => window.setTimeout(resolve, milliseconds))
}

export async function loadUtilityDashboard(): Promise<UtilityDashboardSnapshot> {
  if (!isMockEnabled) {
    return mapDashboard(await getDashboardOverview())
  }
  await wait(280)
  return structuredClone(DASHBOARD_FIXTURE)
}

function numberLabel(value: string | undefined, fractionDigits = 0): string {
  const parsed = Number(value ?? 0)
  return Number.isFinite(parsed)
    ? parsed.toLocaleString('zh-CN', { minimumFractionDigits: fractionDigits, maximumFractionDigits: fractionDigits })
    : '0'
}

function mapDashboard(source: DashboardOverview): UtilityDashboardSnapshot {
  const metricKinds: Record<string, MetricKind> = {
    WATER: MetricKind.WATER,
    ELECTRICITY: MetricKind.ELECTRICITY,
    FEE: MetricKind.FEE,
    ALERT: MetricKind.ALERT
  }
  return {
    updatedAt: source.generatedAt ?? new Date().toISOString(),
    metrics: (source.metrics ?? []).flatMap((metric) => {
      const kind = metricKinds[metric.code ?? '']
      if (!kind) return []
      const isFee = kind === MetricKind.FEE
      return [{
        id: `metric-${metric.code?.toLocaleLowerCase() ?? 'unknown'}`,
        kind,
        label: metric.label ?? '--',
        value: isFee ? `¥ ${numberLabel(metric.value, 2)}` : numberLabel(metric.value),
        unit: isFee ? null : (metric.unit ?? null),
        comparisonLabel: '统计范围',
        changeValue: '近30日',
        trendDirection: TrendDirection.DOWN,
        isFavorable: true
      }]
    }),
    trend: (source.trend ?? []).map((point, index) => ({
      id: `trend-${index + 1}`,
      date: point.date?.slice(5) ?? '--',
      waterUsage: Number(point.water ?? 0),
      electricityUsage: Number(point.electricity ?? 0)
    })),
    alerts: (source.alerts ?? []).map((alert) => ({
      id: alert.id ?? alert.eventNo ?? crypto.randomUUID(),
      title: `${alert.buildingName ?? '未知楼栋'} · ${alert.title ?? '水电异常'}`,
      description: alert.description ?? alert.eventNo ?? '--',
      occurredAtLabel: alert.createdAt ? new Date(alert.createdAt).toLocaleString('zh-CN') : '--',
      severity: alert.severity === 'HIGH'
        ? AlertSeverity.HIGH
        : alert.severity === 'MEDIUM' ? AlertSeverity.MEDIUM : AlertSeverity.REVIEW,
      canHandle: alert.status === 'OPEN'
    })),
    rankings: (source.rankings ?? []).map((ranking, index) => ({
      id: ranking.buildingId ?? `ranking-${index + 1}`,
      rank: index + 1,
      buildingName: ranking.buildingName ?? '--',
      electricityUsage: numberLabel(ranking.electricityUsage, 3),
      waterUsage: numberLabel(ranking.waterUsage, 3),
      feeAmount: numberLabel(ranking.feeAmount, 2),
      yearOnYearChange: '--',
      trendDirection: TrendDirection.DOWN,
      isFavorable: true
    })),
    billingProgress: source.billingProgress ? [{
      id: 'billing-collection',
      label: '费用收缴进度',
      percentage: Number(source.billingProgress.completionRate ?? 0),
      detail: `已收缴 ¥ ${numberLabel(source.billingProgress.paidAmount, 2)} / 应收 ¥ ${numberLabel(source.billingProgress.totalAmount, 2)}`,
      tone: 'ACCENT'
    }] : [],
    activities: (source.activities ?? []).map((activity) => ({
      id: activity.id ?? crypto.randomUUID(),
      occurredAt: activity.createdAt ? new Date(activity.createdAt).toLocaleString('zh-CN') : '--',
      description: activity.summary ?? activity.actionCode ?? '--',
      tone: activity.result === 'SUCCESS' ? ActivityTone.SUCCESS : ActivityTone.INFO
    }))
  }
}

export async function processUtilityAlert(id: string): Promise<void> {
  if (!isMockEnabled) {
    return handleUtilityAlert(id)
  }
  await wait(420)
}
