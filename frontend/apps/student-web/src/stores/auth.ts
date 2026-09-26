import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import type { CurrentUser } from '@dorm/shared'

import type { ChangePasswordForm, StudentLoginForm } from '../api/auth'
import {
  changeStudentPassword,
  loginStudent,
  logoutStudent,
  restoreStudentSession
} from '../services/auth-service'

export const useStudentAuthStore = defineStore('student-auth', () => {
  const currentUser = ref<CurrentUser | null>(null)
  const isSessionChecked = ref(false)
  const isAuthenticated = computed(() => currentUser.value !== null)

  async function restoreSession(): Promise<void> {
    if (isSessionChecked.value) return
    try {
      currentUser.value = await restoreStudentSession()
    } catch (error: unknown) {
      currentUser.value = null
      if (!(error instanceof Error)) throw new Error('恢复登录状态失败')
    } finally {
      isSessionChecked.value = true
    }
  }

  async function login(form: StudentLoginForm): Promise<void> {
    currentUser.value = await loginStudent(form)
    isSessionChecked.value = true
  }

  async function logout(): Promise<void> {
    await logoutStudent()
    currentUser.value = null
    isSessionChecked.value = true
  }

  async function changePassword(form: ChangePasswordForm): Promise<void> {
    await changeStudentPassword(form)
    currentUser.value = null
    isSessionChecked.value = true
  }

  return {
    currentUser,
    isSessionChecked,
    isAuthenticated,
    restoreSession,
    login,
    logout,
    changePassword
  }
})
