import {
  ActivityTone,
  AlertSeverity,
  MetricKind,
  TrendDirection,
  type UtilityDashboardSnapshot
} from '../types/dashboard'

export const DASHBOARD_FIXTURE: UtilityDashboardSnapshot = {
  updatedAt: '2026-09-14T10:24:00+08:00',
  metrics: [
    {
      id: 'metric-water',
      kind: MetricKind.WATER,
      label: '本月用水',
      value: '12,846',
      unit: 'm³',
      comparisonLabel: '较上月',
      changeValue: '-8.2%',
      trendDirection: TrendDirection.DOWN,
      isFavorable: true
    },
    {
      id: 'metric-electricity',
      kind: MetricKind.ELECTRICITY,
      label: '本月用电',
      value: '286,430',
      unit: 'kWh',
      comparisonLabel: '较上月',
      changeValue: '+5.6%',
      trendDirection: TrendDirection.UP,
      isFavorable: false
    },
    {
      id: 'metric-fee',
      kind: MetricKind.FEE,
      label: '应缴费用',
      value: '¥ 342,680.00',
      unit: null,
      comparisonLabel: '较上月',
      changeValue: '+3.1%',
      trendDirection: TrendDirection.UP,
      isFavorable: false
    },
    {
      id: 'metric-alert',
      kind: MetricKind.ALERT,
      label: '异常事件',
      value: '17',
      unit: null,
      comparisonLabel: '较昨日',
      changeValue: '+6',
      trendDirection: TrendDirection.UP,
      isFavorable: false
    }
  ],
  trend: [
    ['08-16', 362, 13000], ['08-17', 386, 14200], ['08-18', 408, 15300],
    ['08-19', 398, 14700], ['08-20', 378, 13800], ['08-21', 350, 13300],
    ['08-22', 375, 13600], ['08-23', 374, 14300], ['08-24', 402, 15700],
    ['08-25', 446, 15400], ['08-26', 477, 15700], ['08-27', 442, 16300],
    ['08-28', 438, 15900], ['08-29', 469, 15300], ['08-30', 444, 16700],
    ['08-31', 472, 18100], ['09-01', 474, 17000], ['09-02', 503, 16600],
    ['09-03', 564, 17900], ['09-04', 545, 19000], ['09-05', 518, 18100],
    ['09-06', 542, 17400], ['09-07', 598, 17300], ['09-08', 568, 17600],
    ['09-09', 571, 18400], ['09-10', 607, 19500], ['09-11', 623, 20200],
    ['09-12', 634, 20400], ['09-13', 658, 21100], ['09-14', 612, 19800]
  ].map(([date, waterUsage, electricityUsage], index) => ({
    id: `trend-${index + 1}`,
    date: String(date),
    waterUsage: Number(waterUsage),
    electricityUsage: Number(electricityUsage)
  })),
  alerts: [
    {
      id: 'alert-1',
      title: '梧桐苑3栋 · 用水突增',
      description: '近24小时用水量较昨日同期上升320%',
      occurredAtLabel: '今天 08:32',
      severity: AlertSeverity.HIGH,
      canHandle: true
    },
    {
      id: 'alert-2',
      title: '银杏苑2栋 · 电表离线',
      description: '智能电表通讯中断，已持续6小时',
      occurredAtLabel: '今天 07:15',
      severity: AlertSeverity.MEDIUM,
      canHandle: false
    },
    {
      id: 'alert-3',
      title: '松风苑1栋 · 夜间高耗',
      description: '夜间用电量持续偏高，疑似违规电器',
      occurredAtLabel: '昨天 22:18',
      severity: AlertSeverity.MEDIUM,
      canHandle: false
    },
    {
      id: 'alert-4',
      title: '知行苑4栋 · 账单逾期',
      description: '该宿舍9月账单已逾期3天',
      occurredAtLabel: '昨天 16:03',
      severity: AlertSeverity.REVIEW,
      canHandle: false
    }
  ],
  rankings: [
    { id: 'rank-1', rank: 1, buildingName: '梧桐苑3栋', electricityUsage: '52,430', waterUsage: '1,248', feeAmount: '62,910.00', yearOnYearChange: '+18.6%', trendDirection: TrendDirection.UP, isFavorable: false },
    { id: 'rank-2', rank: 2, buildingName: '银杏苑2栋', electricityUsage: '46,210', waterUsage: '980', feeAmount: '55,390.00', yearOnYearChange: '+12.3%', trendDirection: TrendDirection.UP, isFavorable: false },
    { id: 'rank-3', rank: 3, buildingName: '松风苑1栋', electricityUsage: '38,905', waterUsage: '875', feeAmount: '46,680.00', yearOnYearChange: '+8.7%', trendDirection: TrendDirection.UP, isFavorable: false },
    { id: 'rank-4', rank: 4, buildingName: '知行苑4栋', electricityUsage: '32,680', waterUsage: '760', feeAmount: '39,210.00', yearOnYearChange: '+5.1%', trendDirection: TrendDirection.UP, isFavorable: false },
    { id: 'rank-5', rank: 5, buildingName: '春华苑5栋', electricityUsage: '28,340', waterUsage: '698', feeAmount: '34,020.00', yearOnYearChange: '-2.4%', trendDirection: TrendDirection.DOWN, isFavorable: true }
  ],
  billingProgress: [
    { id: 'billing-collection', label: '费用收缴进度', percentage: 78, detail: '已收缴 ¥ 267,430.00 / 应收 ¥ 342,680.00', tone: 'ACCENT' },
    { id: 'meter-reading', label: '抄表完成进度', percentage: 92, detail: '已完成 46 栋 / 共 50 栋', tone: 'PRIMARY' }
  ],
  activities: [
    { id: 'activity-1', occurredAt: '2026-09-14 10:12', description: '春华苑5栋  完成9月水电抄表', tone: ActivityTone.SUCCESS },
    { id: 'activity-2', occurredAt: '2026-09-14 09:45', description: '知行苑4栋  费用已收缴', tone: ActivityTone.SUCCESS },
    { id: 'activity-3', occurredAt: '2026-09-14 08:30', description: '松风苑1栋  已安排现场核查', tone: ActivityTone.INFO },
    { id: 'activity-4', occurredAt: '2026-09-13 17:20', description: '银杏苑2栋  电表已恢复在线', tone: ActivityTone.INFO },
    { id: 'activity-5', occurredAt: '2026-09-13 14:05', description: '梧桐苑3栋  已生成异常工单', tone: ActivityTone.MUTED }
  ]
}
