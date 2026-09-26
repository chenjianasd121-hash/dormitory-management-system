import 'vue-router'

import type { UserRole } from '@dorm/shared'
import type { AdminModuleKey } from './management'

declare module 'vue-router' {
  interface RouteMeta {
    title: string
    requiresAuth: boolean
    permissions?: string[]
    roles?: UserRole[]
    keepAlive?: boolean
    hidden?: boolean
    navOrder?: number
    navLabel?: string
    navGroup?: string
    moduleKey?: AdminModuleKey
  }
}

export {}
