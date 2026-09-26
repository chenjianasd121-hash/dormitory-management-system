import {
  http,
  normalizeCurrentUser,
  setAccessToken,
  type components,
  type CurrentUser
} from '@dorm/shared'

export type StudentLoginForm = components['schemas']['LoginRequest']
export type ChangePasswordForm = components['schemas']['ChangePasswordRequest']
type AuthSession = components['schemas']['AuthSessionVO']

function acceptSession(session: AuthSession): CurrentUser {
  if (!session.accessToken) throw new Error('认证响应缺少访问令牌')
  setAccessToken(session.accessToken)
  return normalizeCurrentUser(session.currentUser)
}

export async function login(form: StudentLoginForm): Promise<CurrentUser> {
  return acceptSession(await http.post<AuthSession>('/v1/auth/login', form))
}

export async function restoreSession(): Promise<CurrentUser> {
  return acceptSession(await http.post<AuthSession>('/v1/auth/refresh'))
}

export async function changePassword(form: ChangePasswordForm): Promise<void> {
  await http.postVoid('/v1/auth/change-password', form)
}

export async function logout(): Promise<void> {
  await http.postVoid('/v1/auth/logout')
}
