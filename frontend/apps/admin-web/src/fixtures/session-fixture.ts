import { UserRole, type CurrentUser } from '@dorm/shared'

export const SESSION_FIXTURE: CurrentUser = {
  id: 'admin-preview-user',
  displayName: '张管理员',
  roles: [UserRole.ADMIN],
  permissions: [
    'dashboard:overview:view',
    'fee:alert:resolve',
    'accommodation:record:view',
    'repair:order:view',
    'fee:bill:view',
    'fee:utility:view',
    'user:student:view',
    'user:manager:view',
    'user:role:view',
    'dorm:building:view',
    'dorm:room:view',
    'accommodation:application:view',
    'visitor:application:view',
    'announcement:view',
    'audit:log:view'
  ],
  avatarUrl: null,
  mustChangePassword: false
}
