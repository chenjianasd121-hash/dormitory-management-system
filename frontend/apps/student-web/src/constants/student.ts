import {
  ApplicationType,
  PortalSectionKey,
  PortalStatus,
  type ApplicationPageConfig,
  type PortalSectionConfig
} from '../types/student'

export const PORTAL_STATUS_LABELS: Record<PortalStatus, { label: string; tone: string }> = {
  [PortalStatus.ACTIVE]: { label: '正常', tone: 'success' },
  [PortalStatus.PENDING]: { label: '待审核', tone: 'warning' },
  [PortalStatus.PROCESSING]: { label: '处理中', tone: 'primary' },
  [PortalStatus.APPROVED]: { label: '已通过', tone: 'success' },
  [PortalStatus.COMPLETED]: { label: '已完成', tone: 'success' },
  [PortalStatus.REJECTED]: { label: '已驳回', tone: 'danger' },
  [PortalStatus.CANCELLED]: { label: '已取消', tone: 'danger' },
  [PortalStatus.UNPAID]: { label: '待缴费', tone: 'danger' },
  [PortalStatus.PAID]: { label: '已缴费', tone: 'success' },
  [PortalStatus.PUBLISHED]: { label: '已发布', tone: 'primary' }
}

export const APPLICATION_CONFIGS: Record<ApplicationType, ApplicationPageConfig> = {
  [ApplicationType.CHECK_IN]: {
    type: ApplicationType.CHECK_IN,
    title: '入住申请',
    subtitle: '填写入住需求并提交审核，可在本页查看办理结果。',
    notice: '提交后请留意下方申请记录，实际审核时间以管理员处理进度为准。',
    fields: [
      {
        key: 'targetBuilding',
        label: '意向楼栋',
        placeholder: '请选择楼栋',
        kind: 'select',
        required: true,
        options: []
      },
      {
        key: 'roomType',
        label: '意向房型',
        placeholder: '请选择房型',
        kind: 'select',
        required: true,
        options: [
          { label: '四人间', value: 'FOUR_PERSON' },
          { label: '六人间', value: 'SIX_PERSON' }
        ]
      },
      {
        key: 'arrivalDate',
        label: '计划入住日期',
        placeholder: '选择日期',
        kind: 'date',
        required: true
      },
      {
        key: 'reason',
        label: '补充说明',
        placeholder: '可填写生活习惯或特殊住宿需求',
        kind: 'textarea',
        required: false
      }
    ]
  },
  [ApplicationType.TRANSFER]: {
    type: ApplicationType.TRANSFER,
    title: '调宿申请',
    subtitle: '发起宿舍调整申请，审核通过后请按通知时间办理交接。',
    notice: '涉及健康、安全等紧急情况时，请同步联系辅导员和宿管员。',
    fields: [
      {
        key: 'targetBuilding',
        label: '意向楼栋',
        placeholder: '请选择楼栋',
        kind: 'select',
        required: true,
        options: []
      },
      {
        key: 'targetRoomType',
        label: '意向房型',
        placeholder: '请选择房型',
        kind: 'select',
        required: true,
        options: [
          { label: '四人间', value: 'FOUR_PERSON' },
          { label: '六人间', value: 'SIX_PERSON' }
        ]
      },
      {
        key: 'preferredDate',
        label: '期望调整日期',
        placeholder: '选择日期',
        kind: 'date',
        required: true
      },
      {
        key: 'reason',
        label: '调宿原因',
        placeholder: '请真实、完整地说明调宿原因',
        kind: 'textarea',
        required: true
      }
    ]
  },
  [ApplicationType.CHECK_OUT]: {
    type: ApplicationType.CHECK_OUT,
    title: '退宿申请',
    subtitle: '提交退宿日期与原因，审批后需完成物品清点和费用结算。',
    notice: '退宿前请结清住宿相关账单并归还门禁凭证。',
    fields: [
      {
        key: 'checkoutDate',
        label: '计划退宿日期',
        placeholder: '选择日期',
        kind: 'date',
        required: true
      },
      {
        key: 'destination',
        label: '离校去向',
        placeholder: '请输入离校去向',
        kind: 'input',
        required: true
      },
      {
        key: 'reason',
        label: '退宿原因',
        placeholder: '请说明退宿原因',
        kind: 'textarea',
        required: true
      }
    ]
  }
}

export const SECTION_CONFIGS: Record<PortalSectionKey, PortalSectionConfig> = {
  [PortalSectionKey.REPAIRS]: {
    key: PortalSectionKey.REPAIRS,
    title: '我的报修',
    subtitle: '提交宿舍设施故障，随时跟踪受理和维修进度。',
    createLabel: '我要报修',
    primaryActionLabel: null,
    keywordPlaceholder: '搜索工单号、故障或位置',
    createFields: [
      {
        key: 'title',
        label: '故障类型',
        placeholder: '例如：空调无法制冷',
        kind: 'input',
        required: true
      },
      {
        key: 'detail',
        label: '问题描述',
        placeholder: '请说明故障现象，避免填写敏感个人信息',
        kind: 'textarea',
        required: true
      }
    ],
    columns: [
      { key: 'orderNo', label: '工单号', minWidth: 150 },
      { key: 'title', label: '报修内容', minWidth: 180 },
      { key: 'location', label: '报修位置', minWidth: 150 },
      { key: 'createdAt', label: '提交时间', width: 170 },
      { key: 'assignee', label: '维修人员', width: 110 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ]
  },
  [PortalSectionKey.VISITORS]: {
    key: PortalSectionKey.VISITORS,
    title: '访客预约',
    subtitle: '为亲友发起到访预约，访客入楼时需出示有效身份证件。',
    createLabel: '新增预约',
    primaryActionLabel: '取消预约',
    keywordPlaceholder: '搜索访客姓名或预约编号',
    createFields: [
      {
        key: 'name',
        label: '访客姓名',
        placeholder: '请输入真实姓名',
        kind: 'input',
        required: true
      },
      {
        key: 'phone',
        label: '联系电话',
        placeholder: '请输入访客手机号',
        kind: 'input',
        required: true
      },
      {
        key: 'visitTime',
        label: '来访日期',
        placeholder: '选择日期',
        kind: 'date',
        required: true
      },
      {
        key: 'detail',
        label: '来访事由',
        placeholder: '请简要填写来访事由',
        kind: 'textarea',
        required: true
      }
    ],
    columns: [
      { key: 'orderNo', label: '预约编号', minWidth: 150 },
      { key: 'visitor', label: '访客姓名', width: 110 },
      { key: 'phone', label: '联系电话', width: 140 },
      { key: 'visitTime', label: '来访时间', width: 170 },
      { key: 'purpose', label: '来访事由', minWidth: 160 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ]
  },
  [PortalSectionKey.ANNOUNCEMENTS]: {
    key: PortalSectionKey.ANNOUNCEMENTS,
    title: '通知公告',
    subtitle: '查看学校和宿管中心发布的住宿服务通知。',
    createLabel: null,
    primaryActionLabel: null,
    keywordPlaceholder: '搜索公告标题或发布单位',
    columns: [
      { key: 'title', label: '公告标题', minWidth: 280 },
      { key: 'publisher', label: '发布单位', width: 140 },
      { key: 'publishedAt', label: '发布时间', width: 170 },
      { key: 'scope', label: '范围', minWidth: 140 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ]
  },
  [PortalSectionKey.BILLS]: {
    key: PortalSectionKey.BILLS,
    title: '我的账单',
    subtitle: '查询住宿费和水电费账单，查看缴费状态与截止日期。',
    createLabel: null,
    primaryActionLabel: null,
    keywordPlaceholder: '搜索账单号或费用类型',
    columns: [
      { key: 'billNo', label: '账单号', minWidth: 160 },
      { key: 'type', label: '费用类型', minWidth: 140 },
      { key: 'period', label: '账期', width: 120 },
      { key: 'amount', label: '应缴金额', width: 125 },
      { key: 'dueDate', label: '缴费期限', width: 130 },
      { key: 'paidAt', label: '缴费时间', width: 170 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ]
  }
}
