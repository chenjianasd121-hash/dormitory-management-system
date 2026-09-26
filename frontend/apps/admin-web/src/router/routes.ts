import type { RouteRecordRaw } from 'vue-router'
import { UserRole } from '@dorm/shared'

import { AdminModuleKey } from '../types/management'

const ManagementPage = () => import('../views/management/index.vue')

function managementRoute(
  path: string,
  name: string,
  title: string,
  navGroup: string,
  navOrder: number,
  moduleKey: AdminModuleKey,
  permission: string
): RouteRecordRaw {
  return {
    path,
    name,
    component: ManagementPage,
    meta: {
      title,
      navLabel: title,
      navGroup,
      navOrder,
      moduleKey,
      requiresAuth: true,
      permissions: [permission]
    }
  }
}

export const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false, hidden: true }
  },
  {
    path: '/',
    component: () => import('../layouts/AdminLayout.vue'),
    redirect: '/dashboard',
    meta: {
      title: '管理端',
      requiresAuth: true,
      roles: [UserRole.ADMIN, UserRole.DORM_MANAGER],
      hidden: true
    },
    children: [
      {
        path: 'home',
        name: 'AdminHome',
        redirect: '/dashboard',
        meta: { title: '首页', requiresAuth: true, hidden: true }
      },
      {
        path: 'dashboard',
        name: 'UtilitiesDashboard',
        component: () => import('../views/dashboard/index.vue'),
        meta: {
          title: '水电运营工作台',
          navLabel: '水电运营',
          navGroup: '运营工作台',
          navOrder: 1,
          requiresAuth: true,
          permissions: ['dashboard:overview:view']
        }
      },
      managementRoute('students', 'StudentManagement', '学生管理', '人员与权限', 2, AdminModuleKey.STUDENTS, 'user:student:view'),
      managementRoute('managers', 'DormManagerManagement', '宿管员管理', '人员与权限', 3, AdminModuleKey.MANAGERS, 'user:manager:view'),
      managementRoute('roles', 'RoleManagement', '角色与权限', '人员与权限', 4, AdminModuleKey.ROLES, 'user:role:view'),
      managementRoute('buildings', 'BuildingManagement', '楼栋管理', '住宿资源', 5, AdminModuleKey.BUILDINGS, 'dorm:building:view'),
      managementRoute('rooms', 'RoomBedManagement', '房间与床位', '住宿资源', 6, AdminModuleKey.ROOMS, 'dorm:room:view'),
      managementRoute('accommodation', 'AccommodationOperation', '住宿记录', '住宿业务', 7, AdminModuleKey.ACCOMMODATION, 'accommodation:record:view'),
      managementRoute('applications', 'ApplicationApproval', '住宿申请审批', '住宿业务', 8, AdminModuleKey.APPLICATIONS, 'accommodation:application:view'),
      managementRoute('repairs', 'RepairDispatch', '报修调度', '服务运营', 9, AdminModuleKey.REPAIRS, 'repair:order:view'),
      managementRoute('visitors', 'VisitorManagement', '访客登记', '服务运营', 10, AdminModuleKey.VISITORS, 'visitor:application:view'),
      managementRoute('announcements', 'AnnouncementManagement', '公告管理', '服务运营', 11, AdminModuleKey.ANNOUNCEMENTS, 'announcement:view'),
      managementRoute('fees', 'FeeManagement', '费用与账单', '服务运营', 12, AdminModuleKey.FEES, 'fee:bill:view'),
      managementRoute('exceptions', 'ExceptionHandling', '异常处置', '系统治理', 13, AdminModuleKey.EXCEPTIONS, 'fee:utility:view'),
      managementRoute('audit', 'AuditLog', '审计日志', '系统治理', 14, AdminModuleKey.AUDIT, 'audit:log:view')
    ]
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('../views/error/ForbiddenPage.vue'),
    meta: { title: '无权限', requiresAuth: false, hidden: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/error/NotFoundPage.vue'),
    meta: { title: '页面不存在', requiresAuth: false, hidden: true }
  }
]
