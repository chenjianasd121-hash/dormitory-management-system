import type { RouteRecordRaw } from 'vue-router'
import { UserRole } from '@dorm/shared'

import { ApplicationType, PortalSectionKey } from '../types/student'

const ApplicationPage = () => import('../views/application/index.vue')
const ServiceListPage = () => import('../views/service-list/index.vue')

export const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'StudentLogin',
    component: () => import('../views/login/index.vue'),
    meta: { title: '学生登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('../layouts/StudentLayout.vue'),
    redirect: '/home',
    meta: { title: '学生住宿服务', requiresAuth: true, roles: [UserRole.STUDENT] },
    children: [
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('../views/home/index.vue'),
        meta: { title: '服务首页', navLabel: '服务首页', navOrder: 1, requiresAuth: true }
      },
      {
        path: 'accommodation',
        name: 'StudentAccommodation',
        component: () => import('../views/accommodation/index.vue'),
        meta: { title: '我的住宿', navLabel: '我的住宿', navOrder: 2, requiresAuth: true }
      },
      {
        path: 'applications/check-in',
        name: 'StudentCheckIn',
        component: ApplicationPage,
        meta: {
          title: '入住申请',
          navLabel: '入住申请',
          navOrder: 3,
          applicationType: ApplicationType.CHECK_IN,
          requiresAuth: true
        }
      },
      {
        path: 'applications/transfer',
        name: 'StudentTransfer',
        component: ApplicationPage,
        meta: {
          title: '调宿申请',
          navLabel: '调宿申请',
          navOrder: 4,
          applicationType: ApplicationType.TRANSFER,
          requiresAuth: true
        }
      },
      {
        path: 'applications/check-out',
        name: 'StudentCheckOut',
        component: ApplicationPage,
        meta: {
          title: '退宿申请',
          navLabel: '退宿申请',
          navOrder: 5,
          applicationType: ApplicationType.CHECK_OUT,
          requiresAuth: true
        }
      },
      {
        path: 'repairs',
        name: 'StudentRepairs',
        component: ServiceListPage,
        meta: {
          title: '我的报修',
          navLabel: '我的报修',
          navOrder: 6,
          portalSection: PortalSectionKey.REPAIRS,
          requiresAuth: true
        }
      },
      {
        path: 'visitors',
        name: 'StudentVisitors',
        component: ServiceListPage,
        meta: {
          title: '访客预约',
          navLabel: '访客预约',
          navOrder: 7,
          portalSection: PortalSectionKey.VISITORS,
          requiresAuth: true
        }
      },
      {
        path: 'announcements',
        name: 'StudentAnnouncements',
        component: ServiceListPage,
        meta: {
          title: '通知公告',
          navLabel: '通知公告',
          navOrder: 8,
          portalSection: PortalSectionKey.ANNOUNCEMENTS,
          requiresAuth: true
        }
      },
      {
        path: 'bills',
        name: 'StudentBills',
        component: ServiceListPage,
        meta: {
          title: '我的账单',
          navLabel: '我的账单',
          navOrder: 9,
          portalSection: PortalSectionKey.BILLS,
          requiresAuth: true
        }
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('../views/profile/index.vue'),
        meta: { title: '个人资料', navLabel: '个人资料', navOrder: 10, requiresAuth: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'StudentNotFound',
    component: () => import('../views/error/NotFoundPage.vue'),
    meta: { title: '页面不存在', requiresAuth: false }
  }
]
