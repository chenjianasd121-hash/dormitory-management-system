import type { Router } from 'vue-router'
import { UserRole } from '@dorm/shared'

import { useStudentAuthStore } from '../stores/auth'

export function registerStudentRouterGuards(router: Router): void {
  router.beforeEach(async (to) => {
    document.title = `${to.meta.title} - 哈基咪大学`
    if (!to.matched.some((record) => record.meta.requiresAuth)) return true

    const authStore = useStudentAuthStore()
    await authStore.restoreSession()
    if (!authStore.isAuthenticated) {
      return { name: 'StudentLogin', query: { redirect: to.fullPath } }
    }
    if (!authStore.currentUser?.roles.includes(UserRole.STUDENT)) {
      return { name: 'StudentLogin' }
    }
    return true
  })
}
