import type { components } from '../api/generated/schema'
import { UserRole, type CurrentUser } from '../types/user'

type CurrentUserSchema = components['schemas']['CurrentUserVO']

export function normalizeCurrentUser(input: CurrentUserSchema | undefined): CurrentUser {
  if (!input?.id || !input.displayName) throw new Error('认证响应缺少用户信息')
  const validRoles = new Set<string>(Object.values(UserRole))
  const roles = (input.roles ?? []).filter((role): role is UserRole => validRoles.has(role))
  if (roles.length === 0) throw new Error('认证响应缺少有效角色')
  return {
    id: input.id,
    displayName: input.displayName,
    roles,
    permissions: input.permissions ?? [],
    avatarUrl: input.avatarUrl ?? null,
    mustChangePassword: input.mustChangePassword ?? false
  }
}
