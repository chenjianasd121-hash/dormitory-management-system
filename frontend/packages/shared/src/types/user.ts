export const UserRole = {
  STUDENT: 'STUDENT',
  DORM_MANAGER: 'DORM_MANAGER',
  ADMIN: 'ADMIN'
} as const

export type UserRole = (typeof UserRole)[keyof typeof UserRole]

export interface CurrentUser {
  id: string
  displayName: string
  roles: UserRole[]
  permissions: string[]
  avatarUrl: string | null
  mustChangePassword: boolean
}
