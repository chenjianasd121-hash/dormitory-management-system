import type { Component } from 'vue'
import { Coin, Lightning, Pouring, Warning } from '@element-plus/icons-vue'

import {
  ActivityTone,
  AlertSeverity,
  MetricKind,
  type ActivityTone as ActivityToneValue,
  type AlertSeverity as AlertSeverityValue,
  type MetricKind as MetricKindValue
} from '../types/dashboard'

export interface MetricPresentation {
  icon: Component
  tone: string
}

export interface StatusPresentation {
  label: string
  tone: string
}

export const METRIC_PRESENTATION: Record<MetricKindValue, MetricPresentation> = {
  [MetricKind.WATER]: { icon: Pouring, tone: 'blue' },
  [MetricKind.ELECTRICITY]: { icon: Lightning, tone: 'orange' },
  [MetricKind.FEE]: { icon: Coin, tone: 'green' },
  [MetricKind.ALERT]: { icon: Warning, tone: 'red' }
}

export const ALERT_SEVERITY_PRESENTATION: Record<AlertSeverityValue, StatusPresentation> = {
  [AlertSeverity.HIGH]: { label: '高风险', tone: 'danger' },
  [AlertSeverity.MEDIUM]: { label: '中风险', tone: 'warning' },
  [AlertSeverity.REVIEW]: { label: '待核查', tone: 'info' }
}

export const ACTIVITY_TONE_CLASS: Record<ActivityToneValue, string> = {
  [ActivityTone.SUCCESS]: 'success',
  [ActivityTone.INFO]: 'info',
  [ActivityTone.MUTED]: 'muted'
}
