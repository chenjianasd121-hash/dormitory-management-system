import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import type { CurrentUser } from '@dorm/shared'

import type { ChangePasswordForm, LoginForm } from '../api/auth'
import { changeUserPassword, loginUser, logoutUser, restoreUserSession } from '../services/auth-service'

export const useAuthStore = defineStore('auth', () => {
  const currentUser = ref<CurrentUser | null>(null)
  const isSessionChecked = ref(false)
  const permissions = computed(() => currentUser.value?.permissions ?? [])
  const isAuthenticated = computed(() => currentUser.value !== null)

  async function restoreSession(): Promise<void> {
    if (isSessionChecked.value) return
    try {
      currentUser.value = await restoreUserSession()
    } catch (error: unknown) {
      currentUser.value = null
      if (!(error instanceof Error)) {
        throw new Error('恢复登录状态失败')
      }
    } finally {
      isSessionChecked.value = true
    }
  }

  async function login(form: LoginForm): Promise<void> {
    currentUser.value = await loginUser(form)
    isSessionChecked.value = true
  }

  async function logout(): Promise<void> {
    await logoutUser()
    reset()
  }

  async function changePassword(form: ChangePasswordForm): Promise<void> {
    await changeUserPassword(form)
    currentUser.value = null
    isSessionChecked.value = true
  }

  function reset(): void {
    currentUser.value = null
    isSessionChecked.value = true
  }

  return {
    currentUser,
    permissions,
    isAuthenticated,
    isSessionChecked,
    restoreSession,
    login,
    logout,
    changePassword,
    reset
  }
})
