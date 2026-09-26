import { BusinessStatus, type StatusPresentation } from '../types/management'

export const STATUS_PRESENTATIONS: Record<BusinessStatus, StatusPresentation> = {
  [BusinessStatus.ACTIVE]: { label: '正常', tone: 'success' },
  [BusinessStatus.INACTIVE]: { label: '停用', tone: 'info' },
  [BusinessStatus.PENDING]: { label: '待处理', tone: 'warning' },
  [BusinessStatus.PROCESSING]: { label: '处理中', tone: 'primary' },
  [BusinessStatus.COMPLETED]: { label: '已完成', tone: 'success' },
  [BusinessStatus.REJECTED]: { label: '已驳回', tone: 'danger' },
  [BusinessStatus.OVERDUE]: { label: '已逾期', tone: 'danger' },
  [BusinessStatus.HIGH_RISK]: { label: '高风险', tone: 'danger' },
  [BusinessStatus.PUBLISHED]: { label: '已发布', tone: 'primary' }
}
