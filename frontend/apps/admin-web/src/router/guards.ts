import type { Router } from 'vue-router'
import { hasPermission } from '@dorm/shared'

import { useAuthStore } from '../stores/auth'

export function registerRouterGuards(router: Router): void {
  router.beforeEach(async (to) => {
    document.title = `${to.meta.title} - 哈基咪大学`

    if (!to.matched.some((record) => record.meta.requiresAuth)) {
      return true
    }

    const authStore = useAuthStore()
    await authStore.restoreSession()

    if (!authStore.isAuthenticated) {
      return { name: 'Login', query: { redirect: to.fullPath } }
    }

    const requiredRoles = to.matched.flatMap((record) => record.meta.roles ?? [])
    if (requiredRoles.length > 0 && authStore.currentUser) {
      if (!requiredRoles.some((role) => authStore.currentUser?.roles.includes(role))) {
        return { name: 'Forbidden' }
      }
    }

    const requiredPermissions = to.matched.flatMap((record) => record.meta.permissions ?? [])
    if (requiredPermissions.length > 0 && !hasPermission(authStore.permissions, requiredPermissions)) {
      return { name: 'Forbidden' }
    }

    return true
  })
}
