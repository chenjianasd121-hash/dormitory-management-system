import {
  AdminModuleKey,
  BusinessStatus,
  type AdminModuleConfig,
  type ManagementFilterOption,
  type ManagementRecord
} from '../types/management'

const ACCOUNT_STATUS = [{ label: '正常', value: 'ACTIVE' }, { label: '已停用', value: 'INACTIVE' }]
const statusFilter = (options: ManagementFilterOption[]) => ({
  key: 'status',
  label: '状态',
  placeholder: '全部状态',
  options
})

export const ADMIN_MODULE_CONFIGS: Record<AdminModuleKey, AdminModuleConfig> = {
  [AdminModuleKey.STUDENTS]: {
    key: AdminModuleKey.STUDENTS,
    title: '学生管理',
    subtitle: '维护住宿学生档案与在校状态，支持按学号、姓名和楼栋快速检索。',
    entityLabel: '学生',
    createLabel: '新增学生',
    primaryActionLabel: null,
    primaryActionConfirm: false,
    keywordPlaceholder: '搜索姓名、学号或手机号',
    columns: [
      { key: 'studentNo', label: '学号', width: 130 },
      { key: 'name', label: '姓名', width: 100 },
      { key: 'college', label: '院系', minWidth: 150 },
      { key: 'room', label: '住宿位置', minWidth: 145 },
      { key: 'phone', label: '手机号', width: 140 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter(ACCOUNT_STATUS)]
  },
  [AdminModuleKey.MANAGERS]: {
    key: AdminModuleKey.MANAGERS,
    title: '宿管员管理',
    subtitle: '维护宿管人员、值班楼栋与联系方式。',
    entityLabel: '宿管员',
    createLabel: '新增宿管员',
    primaryActionLabel: null,
    primaryActionConfirm: false,
    keywordPlaceholder: '搜索姓名、工号或手机号',
    columns: [
      { key: 'jobNo', label: '工号', width: 130 },
      { key: 'name', label: '姓名', width: 110 },
      { key: 'buildings', label: '负责楼栋', minWidth: 180 },
      { key: 'shift', label: '值班班次', width: 130 },
      { key: 'phone', label: '手机号', width: 140 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter(ACCOUNT_STATUS)]
  },
  [AdminModuleKey.ROLES]: {
    key: AdminModuleKey.ROLES,
    title: '角色与权限',
    subtitle: '查看系统内置角色、成员数与数据范围。',
    entityLabel: '角色',
    createLabel: null,
    primaryActionLabel: null,
    primaryActionConfirm: false,
    keywordPlaceholder: '搜索角色名称或编码',
    columns: [
      { key: 'name', label: '角色名称', minWidth: 150 },
      { key: 'code', label: '角色编码', minWidth: 160 },
      { key: 'memberCount', label: '成员数', width: 100, align: 'right' },
      { key: 'scope', label: '数据范围', minWidth: 180 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter(ACCOUNT_STATUS)]
  },
  [AdminModuleKey.BUILDINGS]: {
    key: AdminModuleKey.BUILDINGS,
    title: '楼栋管理',
    subtitle: '统一维护宿舍园区、楼栋容量与运营状态。',
    entityLabel: '楼栋',
    createLabel: '新增楼栋',
    primaryActionLabel: null,
    primaryActionConfirm: false,
    keywordPlaceholder: '搜索楼栋名称或园区',
    columns: [
      { key: 'name', label: '楼栋名称', minWidth: 150 },
      { key: 'area', label: '所属园区', width: 130 },
      { key: 'floors', label: '楼层数', width: 100, align: 'right' },
      { key: 'beds', label: '总床位', width: 110, align: 'right' },
      { key: 'occupied', label: '已入住', width: 110, align: 'right' },
      { key: 'manager', label: '宿管员', width: 110 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter(ACCOUNT_STATUS)]
  },
  [AdminModuleKey.ROOMS]: {
    key: AdminModuleKey.ROOMS,
    title: '房间与床位',
    subtitle: '查询房间设施、床位占用和维修停用情况。',
    entityLabel: '房间',
    createLabel: '新增房间',
    primaryActionLabel: null,
    primaryActionConfirm: false,
    keywordPlaceholder: '搜索楼栋、房间或床位编号',
    columns: [
      { key: 'building', label: '楼栋', width: 130 },
      { key: 'roomNo', label: '房间号', width: 110 },
      { key: 'type', label: '房型', width: 100 },
      { key: 'beds', label: '床位总数', width: 110, align: 'right' },
      { key: 'available', label: '可用床位', width: 110, align: 'right' },
      { key: 'facilities', label: '设施情况', minWidth: 180 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter(ACCOUNT_STATUS)]
  },
  [AdminModuleKey.ACCOMMODATION]: {
    key: AdminModuleKey.ACCOMMODATION,
    title: '住宿记录',
    subtitle: '查询学生当前住宿、入住时间与床位分配记录。',
    entityLabel: '住宿记录',
    createLabel: null,
    primaryActionLabel: null,
    primaryActionConfirm: true,
    keywordPlaceholder: '搜索学生、学号或房间',
    columns: [
      { key: 'studentNo', label: '学号', width: 130 },
      { key: 'name', label: '学生姓名', width: 110 },
      { key: 'location', label: '住宿位置', minWidth: 170 },
      { key: 'checkInDate', label: '入住日期', width: 130 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter([{ label: '在住', value: 'ACTIVE' }, { label: '已结束', value: 'ENDED' }])]
  },
  [AdminModuleKey.APPLICATIONS]: {
    key: AdminModuleKey.APPLICATIONS,
    title: '住宿申请审批',
    subtitle: '集中审批入住、调宿和退宿申请，完整保留流转记录。',
    entityLabel: '申请',
    createLabel: null,
    primaryActionLabel: '立即审批',
    primaryActionConfirm: true,
    keywordPlaceholder: '搜索申请人、学号或申请单号',
    columns: [
      { key: 'orderNo', label: '申请单号', minWidth: 150 },
      { key: 'applicant', label: '申请人', width: 110 },
      { key: 'type', label: '申请类型', width: 120 },
      { key: 'target', label: '目标宿舍', minWidth: 150 },
      { key: 'submittedAt', label: '提交时间', width: 170 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter([{ label: '待审批', value: 'SUBMITTED' }, { label: '已通过', value: 'APPROVED' }, { label: '已驳回', value: 'REJECTED' }, { label: '已撤回', value: 'WITHDRAWN' }])]
  },
  [AdminModuleKey.REPAIRS]: {
    key: AdminModuleKey.REPAIRS,
    title: '报修调度',
    subtitle: '跟踪宿舍报修的受理、处理和完成状态。',
    entityLabel: '报修工单',
    createLabel: null,
    primaryActionLabel: '派单',
    primaryActionConfirm: true,
    keywordPlaceholder: '搜索工单号、报修人或位置',
    columns: [
      { key: 'orderNo', label: '工单号', minWidth: 145 },
      { key: 'category', label: '报修类型', width: 110 },
      { key: 'location', label: '报修位置', minWidth: 160 },
      { key: 'reporter', label: '报修人', width: 100 },
      { key: 'assignee', label: '处理人', width: 110 },
      { key: 'createdAt', label: '报修时间', width: 165 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter([{ label: '待受理', value: 'PENDING' }, { label: '处理中', value: 'PROCESSING' }, { label: '已完成', value: 'COMPLETED' }, { label: '已取消', value: 'CANCELLED' }])]
  },
  [AdminModuleKey.VISITORS]: {
    key: AdminModuleKey.VISITORS,
    title: '访客登记',
    subtitle: '审核学生提交的访客预约并查询处理结果。',
    entityLabel: '访客记录',
    createLabel: null,
    primaryActionLabel: '核验放行',
    primaryActionConfirm: true,
    keywordPlaceholder: '搜索访客、被访人或证件尾号',
    columns: [
      { key: 'visitor', label: '访客姓名', width: 110 },
      { key: 'phone', label: '联系电话', width: 140 },
      { key: 'student', label: '被访学生', width: 110 },
      { key: 'building', label: '访问楼栋', width: 130 },
      { key: 'visitTime', label: '预约时间', width: 170 },
      { key: 'purpose', label: '来访事由', minWidth: 150 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter([{ label: '待审批', value: 'PENDING' }, { label: '已通过', value: 'APPROVED' }, { label: '已驳回', value: 'REJECTED' }, { label: '已取消', value: 'CANCELLED' }])]
  },
  [AdminModuleKey.ANNOUNCEMENTS]: {
    key: AdminModuleKey.ANNOUNCEMENTS,
    title: '公告管理',
    subtitle: '发布面向全校学生宿舍的住宿服务公告。',
    entityLabel: '公告',
    createLabel: '新建公告',
    primaryActionLabel: '发布',
    primaryActionConfirm: true,
    keywordPlaceholder: '搜索公告标题或发布人',
    columns: [
      { key: 'title', label: '公告标题', minWidth: 230 },
      { key: 'scope', label: '发布范围', width: 140 },
      { key: 'publisher', label: '发布人', width: 110 },
      { key: 'publishedAt', label: '发布时间', width: 170 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter([{ label: '草稿', value: 'DRAFT' }, { label: '已发布', value: 'PUBLISHED' }, { label: '已撤回', value: 'WITHDRAWN' }])]
  },
  [AdminModuleKey.FEES]: {
    key: AdminModuleKey.FEES,
    title: '费用与账单',
    subtitle: '统一查询住宿费、水电费账单与缴费状态。',
    entityLabel: '账单',
    createLabel: '新建账单',
    primaryActionLabel: null,
    primaryActionConfirm: true,
    keywordPlaceholder: '搜索账单号、学生或房间',
    columns: [
      { key: 'billNo', label: '账单号', minWidth: 150 },
      { key: 'student', label: '缴费人', width: 110 },
      { key: 'type', label: '费用类型', width: 120 },
      { key: 'amount', label: '应缴金额', width: 125, align: 'right' },
      { key: 'dueDate', label: '缴费期限', width: 130 },
      { key: 'paidAt', label: '缴费时间', width: 165 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter([{ label: '待缴费', value: 'UNPAID' }, { label: '已缴费', value: 'PAID' }, { label: '已作废', value: 'VOID' }])]
  },
  [AdminModuleKey.EXCEPTIONS]: {
    key: AdminModuleKey.EXCEPTIONS,
    title: '异常处置',
    subtitle: '跟踪水电异常的受理与处理结果。',
    entityLabel: '异常事件',
    createLabel: null,
    primaryActionLabel: '立即处置',
    primaryActionConfirm: true,
    keywordPlaceholder: '搜索事件、楼栋或设备',
    columns: [
      { key: 'eventNo', label: '事件编号', minWidth: 145 },
      { key: 'title', label: '异常事件', minWidth: 190 },
      { key: 'location', label: '发生位置', minWidth: 145 },
      { key: 'level', label: '风险等级', width: 105 },
      { key: 'reportedAt', label: '发现时间', width: 165 },
      { key: 'owner', label: '处置人', width: 105 },
      { key: 'status', label: '状态', width: 100, kind: 'status' }
    ],
    filters: [statusFilter([{ label: '待处理', value: 'OPEN' }, { label: '处理中', value: 'PROCESSING' }, { label: '已解决', value: 'RESOLVED' }])]
  },
  [AdminModuleKey.AUDIT]: {
    key: AdminModuleKey.AUDIT,
    title: '审计日志',
    subtitle: '检索并追溯关键管理操作。',
    entityLabel: '审计记录',
    createLabel: null,
    primaryActionLabel: null,
    primaryActionConfirm: false,
    keywordPlaceholder: '搜索操作人、模块或请求编号',
    columns: [
      { key: 'operator', label: '操作人', width: 120 },
      { key: 'module', label: '业务模块', width: 130 },
      { key: 'action', label: '操作内容', minWidth: 220 },
      { key: 'ip', label: 'IP 地址', width: 140 },
      { key: 'traceId', label: '请求编号', minWidth: 175 },
      { key: 'createdAt', label: '操作时间', width: 170 },
      { key: 'status', label: '结果', width: 90, kind: 'status' }
    ],
    filters: [statusFilter([{ label: '成功', value: 'SUCCESS' }, { label: '失败', value: 'FAILURE' }])]
  }
}

function row(
  id: string,
  status: ManagementRecord['status'],
  values: Record<string, string>
): ManagementRecord {
  return { id, status, values }
}

export const ADMIN_MODULE_RECORDS: Record<AdminModuleKey, ManagementRecord[]> = {
  students: [
    row('stu-001', BusinessStatus.ACTIVE, { studentNo: '2023010826', name: '陈子涵', college: '计算机与人工智能学院', room: '银杏苑2栋 B416-2', phone: '138****6018' }),
    row('stu-002', BusinessStatus.ACTIVE, { studentNo: '2023020412', name: '周雨桐', college: '经济管理学院', room: '松风苑1栋 A302-1', phone: '137****9205' }),
    row('stu-003', BusinessStatus.PENDING, { studentNo: '2024011037', name: '林晓雨', college: '外国语学院', room: '待分配', phone: '159****3371' }),
    row('stu-004', BusinessStatus.ACTIVE, { studentNo: '2022010721', name: '王浩然', college: '土木工程学院', room: '春华苑5栋 C218-3', phone: '136****1720' }),
    row('stu-005', BusinessStatus.INACTIVE, { studentNo: '2021010316', name: '刘佳宁', college: '文学与新闻学院', room: '已退宿', phone: '188****4862' })
  ],
  managers: [
    row('mgr-001', BusinessStatus.ACTIVE, { jobNo: 'SG2026001', name: '李慧', buildings: '银杏苑1-2栋', shift: '早班', phone: '139****1208' }),
    row('mgr-002', BusinessStatus.ACTIVE, { jobNo: 'SG2026002', name: '赵海峰', buildings: '梧桐苑3栋', shift: '晚班', phone: '136****0836' }),
    row('mgr-003', BusinessStatus.ACTIVE, { jobNo: 'SG2026003', name: '顾文静', buildings: '松风苑1-2栋', shift: '轮班', phone: '158****5722' }),
    row('mgr-004', BusinessStatus.INACTIVE, { jobNo: 'SG2025016', name: '孙立军', buildings: '暂未分配', shift: '停班', phone: '135****8310' })
  ],
  roles: [
    row('role-001', BusinessStatus.ACTIVE, { name: '系统管理员', code: 'ADMIN', memberCount: '3', scope: '全校数据', updatedAt: '2026-09-12 16:20' }),
    row('role-002', BusinessStatus.ACTIVE, { name: '宿管员', code: 'DORM_MANAGER', memberCount: '28', scope: '负责楼栋', updatedAt: '2026-09-10 09:45' }),
    row('role-003', BusinessStatus.ACTIVE, { name: '财务人员', code: 'FINANCE_STAFF', memberCount: '6', scope: '费用与账单', updatedAt: '2026-09-08 14:12' }),
    row('role-004', BusinessStatus.INACTIVE, { name: '临时审核员', code: 'TEMP_REVIEWER', memberCount: '0', scope: '指定申请', updatedAt: '2026-08-29 11:30' })
  ],
  buildings: [
    row('bld-001', BusinessStatus.HIGH_RISK, { name: '梧桐苑3栋', area: '东校区', floors: '12', beds: '480', occupied: '442', manager: '赵海峰' }),
    row('bld-002', BusinessStatus.ACTIVE, { name: '银杏苑2栋', area: '东校区', floors: '10', beds: '420', occupied: '363', manager: '李慧' }),
    row('bld-003', BusinessStatus.ACTIVE, { name: '松风苑1栋', area: '西校区', floors: '8', beds: '320', occupied: '250', manager: '顾文静' }),
    row('bld-004', BusinessStatus.ACTIVE, { name: '知行苑4栋', area: '南校区', floors: '9', beds: '360', occupied: '288', manager: '陈锦程' }),
    row('bld-005', BusinessStatus.ACTIVE, { name: '春华苑5栋', area: '西校区', floors: '10', beds: '400', occupied: '310', manager: '吴冬梅' })
  ],
  rooms: [
    row('room-001', BusinessStatus.ACTIVE, { building: '银杏苑2栋', roomNo: 'B416', type: '四人间', beds: '4', available: '1', facilities: '空调、独卫、阳台' }),
    row('room-002', BusinessStatus.ACTIVE, { building: '梧桐苑3栋', roomNo: 'A312', type: '四人间', beds: '4', available: '0', facilities: '空调、独卫、阳台' }),
    row('room-003', BusinessStatus.PROCESSING, { building: '松风苑1栋', roomNo: 'B208', type: '六人间', beds: '6', available: '2', facilities: '空调维修中' }),
    row('room-004', BusinessStatus.ACTIVE, { building: '知行苑4栋', roomNo: 'C506', type: '四人间', beds: '4', available: '1', facilities: '空调、公共卫浴' }),
    row('room-005', BusinessStatus.INACTIVE, { building: '春华苑5栋', roomNo: 'A101', type: '无障碍间', beds: '2', available: '0', facilities: '装修改造中' })
  ],
  accommodation: [
    row('acc-001', BusinessStatus.ACTIVE, { studentNo: '2023010826', name: '陈子涵', location: '银杏苑2栋 B416-2', checkInDate: '2023-09-03', counselor: '徐老师' }),
    row('acc-002', BusinessStatus.ACTIVE, { studentNo: '2023020412', name: '周雨桐', location: '松风苑1栋 A302-1', checkInDate: '2023-09-04', counselor: '何老师' }),
    row('acc-003', BusinessStatus.PENDING, { studentNo: '2024011037', name: '林晓雨', location: '待分配', checkInDate: '待审批', counselor: '赵老师' }),
    row('acc-004', BusinessStatus.ACTIVE, { studentNo: '2022010721', name: '王浩然', location: '春华苑5栋 C218-3', checkInDate: '2022-09-02', counselor: '陈老师' })
  ],
  applications: [
    row('app-001', BusinessStatus.PENDING, { orderNo: 'SQ202609140021', applicant: '林晓雨', type: '调宿申请', target: '梧桐苑3栋', submittedAt: '2026-09-14 09:21' }),
    row('app-002', BusinessStatus.PENDING, { orderNo: 'SQ202609140018', applicant: '陈子涵', type: '入住申请', target: '银杏苑2栋', submittedAt: '2026-09-14 08:56' }),
    row('app-003', BusinessStatus.PROCESSING, { orderNo: 'SQ202609130076', applicant: '周雨桐', type: '退宿申请', target: '松风苑1栋', submittedAt: '2026-09-13 17:30' }),
    row('app-004', BusinessStatus.COMPLETED, { orderNo: 'SQ202609130052', applicant: '王浩然', type: '调宿申请', target: '春华苑5栋', submittedAt: '2026-09-13 16:12' })
  ],
  repairs: [
    row('rep-001', BusinessStatus.PENDING, { orderNo: 'BX202609140031', category: '水电维修', location: '梧桐苑3栋 A312', reporter: '张沐阳', assignee: '待指派', createdAt: '2026-09-14 08:32' }),
    row('rep-002', BusinessStatus.PROCESSING, { orderNo: 'BX202609140026', category: '空调维修', location: '银杏苑2栋 B208', reporter: '陈子涵', assignee: '刘师傅', createdAt: '2026-09-14 07:15' }),
    row('rep-003', BusinessStatus.PROCESSING, { orderNo: 'BX202609130089', category: '门窗维修', location: '松风苑1栋 A306', reporter: '周雨桐', assignee: '韩师傅', createdAt: '2026-09-13 22:18' }),
    row('rep-004', BusinessStatus.COMPLETED, { orderNo: 'BX202609130066', category: '网络维修', location: '知行苑4栋 C502', reporter: '王浩然', assignee: '信息中心', createdAt: '2026-09-13 16:03' })
  ],
  visitors: [
    row('vis-001', BusinessStatus.PENDING, { visitor: '陈慧娟', phone: '139****4521', student: '陈子涵', building: '银杏苑2栋', visitTime: '2026-09-14 15:30', purpose: '送生活用品' }),
    row('vis-002', BusinessStatus.COMPLETED, { visitor: '周明远', phone: '137****9920', student: '周雨桐', building: '松风苑1栋', visitTime: '2026-09-14 10:00', purpose: '家长来访' }),
    row('vis-003', BusinessStatus.REJECTED, { visitor: '王建国', phone: '158****3077', student: '王浩然', building: '春华苑5栋', visitTime: '2026-09-13 19:40', purpose: '非探访时段' }),
    row('vis-004', BusinessStatus.PENDING, { visitor: '林志华', phone: '136****6418', student: '林晓雨', building: '梧桐苑3栋', visitTime: '2026-09-15 09:30', purpose: '家长来访' })
  ],
  announcements: [
    row('ann-001', BusinessStatus.PUBLISHED, { title: '关于秋季学期宿舍安全检查的通知', scope: '全校学生宿舍', publisher: '学生工作处', publishedAt: '2026-09-14 09:00', readRate: '86%' }),
    row('ann-002', BusinessStatus.PUBLISHED, { title: '银杏苑片区临时停水通知', scope: '银杏苑1-3栋', publisher: '后勤管理处', publishedAt: '2026-09-13 18:20', readRate: '93%' }),
    row('ann-003', BusinessStatus.PENDING, { title: '国庆假期留校住宿登记提醒', scope: '全校学生宿舍', publisher: '宿管中心', publishedAt: '计划 09-16', readRate: '--' }),
    row('ann-004', BusinessStatus.INACTIVE, { title: '暑期宿舍调整安排', scope: '2023级本科生', publisher: '宿管中心', publishedAt: '2026-07-02 10:00', readRate: '98%' })
  ],
  fees: [
    row('fee-001', BusinessStatus.PENDING, { billNo: 'ZD202609001286', student: '陈子涵', type: '9月水电费', amount: '¥ 68.40', dueDate: '2026-09-25', paidAt: '--' }),
    row('fee-002', BusinessStatus.COMPLETED, { billNo: 'ZD202609001175', student: '周雨桐', type: '9月水电费', amount: '¥ 54.20', dueDate: '2026-09-25', paidAt: '2026-09-14 09:45' }),
    row('fee-003', BusinessStatus.OVERDUE, { billNo: 'ZD202608000962', student: '王浩然', type: '8月水电费', amount: '¥ 73.80', dueDate: '2026-09-10', paidAt: '--' }),
    row('fee-004', BusinessStatus.COMPLETED, { billNo: 'ZD202609000846', student: '林晓雨', type: '住宿费', amount: '¥ 1,200.00', dueDate: '2026-09-20', paidAt: '2026-09-12 14:08' })
  ],
  exceptions: [
    row('exc-001', BusinessStatus.HIGH_RISK, { eventNo: 'YC202609140017', title: '用水量突增', location: '梧桐苑3栋', level: '高风险', reportedAt: '2026-09-14 08:32', owner: '待分配' }),
    row('exc-002', BusinessStatus.PROCESSING, { eventNo: 'YC202609140013', title: '电表离线', location: '银杏苑2栋', level: '中风险', reportedAt: '2026-09-14 07:15', owner: '刘师傅' }),
    row('exc-003', BusinessStatus.PROCESSING, { eventNo: 'YC202609130041', title: '夜间高耗', location: '松风苑1栋', level: '中风险', reportedAt: '2026-09-13 22:18', owner: '王老师' }),
    row('exc-004', BusinessStatus.COMPLETED, { eventNo: 'YC202609130036', title: '门禁重复告警', location: '知行苑4栋', level: '低风险', reportedAt: '2026-09-13 16:03', owner: '陈老师' })
  ],
  audit: [
    row('log-001', BusinessStatus.COMPLETED, { operator: '张管理员', module: '住宿申请', action: '批准陈子涵入住申请', ip: '10.24.16.32', traceId: 'TRC-0914-102436', createdAt: '2026-09-14 10:24:36' }),
    row('log-002', BusinessStatus.COMPLETED, { operator: '赵海峰', module: '报修调度', action: '指派工单 BX202609140026', ip: '10.24.18.11', traceId: 'TRC-0914-095120', createdAt: '2026-09-14 09:51:20' }),
    row('log-003', BusinessStatus.REJECTED, { operator: '未知用户', module: '角色权限', action: '尝试修改系统管理员权限', ip: '10.24.32.89', traceId: 'TRC-0914-093405', createdAt: '2026-09-14 09:34:05' }),
    row('log-004', BusinessStatus.COMPLETED, { operator: '李慧', module: '访客登记', action: '核验访客陈慧娟身份', ip: '10.24.21.43', traceId: 'TRC-0914-091812', createdAt: '2026-09-14 09:18:12' })
  ]
}
