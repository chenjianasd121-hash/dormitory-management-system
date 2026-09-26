import { clearAccessToken, type CurrentUser } from '@dorm/shared'

import {
  changePassword as changePasswordRequest,
  login as loginRequest,
  logout as logoutRequest,
  restoreSession as restoreSessionRequest,
  type ChangePasswordForm,
  type LoginForm
} from '../api/auth'
import { SESSION_FIXTURE } from '../fixtures/session-fixture'

const isMockEnabled = import.meta.env.DEV && import.meta.env.VITE_ENABLE_MOCK === 'true'

function wait(milliseconds: number): Promise<void> {
  return new Promise((resolve) => window.setTimeout(resolve, milliseconds))
}

export async function loginUser(form: LoginForm): Promise<CurrentUser> {
  if (!isMockEnabled) {
    return loginRequest(form)
  }
  await wait(260)
  return structuredClone(SESSION_FIXTURE)
}

export async function restoreUserSession(): Promise<CurrentUser> {
  if (!isMockEnabled) {
    return restoreSessionRequest()
  }
  await wait(80)
  return structuredClone(SESSION_FIXTURE)
}

export async function logoutUser(): Promise<void> {
  try {
    if (!isMockEnabled) {
      await logoutRequest()
    }
  } finally {
    clearAccessToken()
  }
}

export async function changeUserPassword(form: ChangePasswordForm): Promise<void> {
  if (!isMockEnabled) await changePasswordRequest(form)
  clearAccessToken()
}
