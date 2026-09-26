import { createRouter, createWebHistory } from 'vue-router'

import { registerStudentRouterGuards } from './guards'
import { routes } from './routes'

export const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

registerStudentRouterGuards(router)
