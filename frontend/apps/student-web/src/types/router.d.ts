import 'vue-router'

import type { UserRole } from '@dorm/shared'
import type { ApplicationType, PortalSectionKey } from './student'

declare module 'vue-router' {
  interface RouteMeta {
    title: string
    requiresAuth: boolean
    roles?: UserRole[]
    navLabel?: string
    navOrder?: number
    applicationType?: ApplicationType
    portalSection?: PortalSectionKey
  }
}

export {}
