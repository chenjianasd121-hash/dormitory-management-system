import { describe, expect, it } from 'vitest'

import { routes } from '../src/router/routes'

describe('admin route registry', () => {
  it('maps the login destination and default home to the utilities dashboard', () => {
    const layoutRoute = routes.find((route) => route.path === '/')
    expect(layoutRoute?.redirect).toBe('/dashboard')
    expect(layoutRoute?.children?.some((route) => route.path === 'dashboard')).toBe(true)
  })

  it('lazy-loads route page components', () => {
    const layoutRoute = routes.find((route) => route.path === '/')
    const dashboardRoute = layoutRoute?.children?.find((route) => route.path === 'dashboard')
    expect(typeof dashboardRoute?.component).toBe('function')
  })
})
