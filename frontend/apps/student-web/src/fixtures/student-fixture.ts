import { UserRole, type CurrentUser } from '@dorm/shared'

import {
  PortalSectionKey,
  PortalStatus,
  type PortalRecord,
  type StudentPortalSnapshot
} from '../types/student'

export const STUDENT_SESSION_FIXTURE: CurrentUser = {
  id: 'student-preview-user',
  displayName: '陈子涵',
  roles: [UserRole.STUDENT],
  permissions: ['accommodation:application:create', 'repair:order:create'],
  avatarUrl: null,
  mustChangePassword: false
}

function record(
  id: string,
  status: PortalRecord['status'],
  values: Record<string, string>
): PortalRecord {
  return { id, status, values }
}

export const STUDENT_PORTAL_FIXTURE: StudentPortalSnapshot = {
  updatedAt: '2026-09-14T10:24:36+08:00',
  profile: {
    id: 'student-preview-user',
    studentNo: '2023010826',
    name: '陈子涵',
    college: '计算机与人工智能学院',
    majorClass: '软件工程 2023级2班',
    phone: '13860186018',
    emergencyContact: '陈慧娟 13945214521'
  },
  accommodation: {
    id: 'acc-001',
    area: '东校区',
    building: '银杏苑2栋',
    room: 'B416',
    bed: '2号床',
    roomType: '四人间',
    checkInDate: '2023-09-03',
    manager: '李慧',
    managerPhone: '139****1208',
    roommates: ['许诺', '沈亦航', '孟嘉']
  },
  metrics: [
    {
      id: 'metric-accommodation',
      label: '当前住宿',
      value: '银杏苑2栋',
      note: 'B416 · 2号床',
      tone: 'blue',
      routeName: 'StudentAccommodation'
    },
    {
      id: 'metric-application',
      label: '办理中申请',
      value: '1',
      note: '调宿申请审核中',
      tone: 'orange',
      routeName: 'StudentTransfer'
    },
    {
      id: 'metric-repair',
      label: '进行中报修',
      value: '1',
      note: '空调维修已受理',
      tone: 'green',
      routeName: 'StudentRepairs'
    },
    {
      id: 'metric-bill',
      label: '待缴账单',
      value: '¥ 68.40',
      note: '请于 9月25日前缴费',
      tone: 'red',
      routeName: 'StudentBills'
    }
  ],
  applications: [
    record('application-001', PortalStatus.PROCESSING, {
      orderNo: 'SQ202609140018',
      type: '调宿申请',
      submittedAt: '2026-09-14 08:56',
      result: '宿管中心审核中'
    }),
    record('application-002', PortalStatus.APPROVED, {
      orderNo: 'SQ202309010126',
      type: '入住申请',
      submittedAt: '2023-09-01 10:20',
      result: '已分配银杏苑2栋 B416-2'
    })
  ],
  sections: {
    [PortalSectionKey.REPAIRS]: [
      record('repair-001', PortalStatus.PROCESSING, {
        orderNo: 'BX202609140026',
        title: '空调无法制冷',
        location: '银杏苑2栋 B416',
        createdAt: '2026-09-14 07:15',
        assignee: '刘师傅'
      }),
      record('repair-002', PortalStatus.COMPLETED, {
        orderNo: 'BX202608260052',
        title: '书桌抽屉滑轨松动',
        location: '银杏苑2栋 B416',
        createdAt: '2026-08-26 16:40',
        assignee: '韩师傅'
      })
    ],
    [PortalSectionKey.VISITORS]: [
      record('visitor-001', PortalStatus.PENDING, {
        orderNo: 'FK202609140031',
        visitor: '陈慧娟',
        phone: '139****4521',
        visitTime: '2026-09-14 15:30',
        purpose: '送生活用品'
      }),
      record('visitor-002', PortalStatus.COMPLETED, {
        orderNo: 'FK202609020018',
        visitor: '陈明远',
        phone: '137****6402',
        visitTime: '2026-09-02 10:20',
        purpose: '家长来访'
      })
    ],
    [PortalSectionKey.ANNOUNCEMENTS]: [
      record('notice-001', PortalStatus.PUBLISHED, {
        title: '关于秋季学期宿舍安全检查的通知',
        publisher: '学生工作处',
        publishedAt: '2026-09-14 09:00',
        scope: '全校学生宿舍',
        content: '本周将开展宿舍消防与用电安全检查，请同学们保持公共区域畅通。'
      }),
      record('notice-002', PortalStatus.PUBLISHED, {
        title: '银杏苑片区临时停水通知',
        publisher: '后勤管理处',
        publishedAt: '2026-09-13 18:20',
        scope: '银杏苑1-3栋',
        content: '9月15日 13:00—16:00 进行供水管网维护，请提前做好储水准备。'
      }),
      record('notice-003', PortalStatus.PUBLISHED, {
        title: '国庆假期留校住宿登记提醒',
        publisher: '宿管中心',
        publishedAt: '2026-09-12 10:30',
        scope: '全校学生宿舍',
        content: '国庆假期留校同学请于9月25日前完成线上登记。'
      })
    ],
    [PortalSectionKey.BILLS]: [
      record('bill-001', PortalStatus.UNPAID, {
        billNo: 'ZD202609001286',
        type: '水电费',
        period: '2026年9月',
        amount: '¥ 68.40',
        dueDate: '2026-09-25',
        paidAt: '--'
      }),
      record('bill-002', PortalStatus.PAID, {
        billNo: 'ZD202608001052',
        type: '水电费',
        period: '2026年8月',
        amount: '¥ 54.20',
        dueDate: '2026-08-25',
        paidAt: '2026-08-18 09:32'
      }),
      record('bill-003', PortalStatus.PAID, {
        billNo: 'ZD202609000846',
        type: '住宿费',
        period: '2026-2027学年',
        amount: '¥ 1,200.00',
        dueDate: '2026-09-20',
        paidAt: '2026-09-12 14:08'
      })
    ]
  }
}
