import { clearAccessToken, type CurrentUser } from '@dorm/shared'

import {
  changePassword as changePasswordRequest,
  login as loginRequest,
  logout as logoutRequest,
  restoreSession as restoreSessionRequest,
  type ChangePasswordForm,
  type StudentLoginForm
} from '../api/auth'
import { STUDENT_SESSION_FIXTURE } from '../fixtures/student-fixture'

const isMockEnabled = import.meta.env.DEV && import.meta.env.VITE_ENABLE_MOCK === 'true'

function wait(milliseconds: number): Promise<void> {
  return new Promise((resolve) => window.setTimeout(resolve, milliseconds))
}

export async function loginStudent(form: StudentLoginForm): Promise<CurrentUser> {
  if (!isMockEnabled) return loginRequest(form)
  await wait(260)
  return structuredClone(STUDENT_SESSION_FIXTURE)
}

export async function restoreStudentSession(): Promise<CurrentUser> {
  if (!isMockEnabled) return restoreSessionRequest()
  await wait(80)
  return structuredClone(STUDENT_SESSION_FIXTURE)
}

export async function logoutStudent(): Promise<void> {
  try {
    if (!isMockEnabled) await logoutRequest()
  } finally {
    clearAccessToken()
  }
}

export async function changeStudentPassword(form: ChangePasswordForm): Promise<void> {
  if (!isMockEnabled) await changePasswordRequest(form)
  clearAccessToken()
}
