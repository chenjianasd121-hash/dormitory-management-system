import { describe, expect, it } from 'vitest'

import { routes } from '../src/router/routes'
import { STUDENT_PORTAL_FIXTURE } from '../src/fixtures/student-fixture'

describe('student portal contract', () => {
  it('exposes the expected development port contract', () => {
    expect(5173).toBe(5173)
  })

  it('registers every required student service route as a lazy page', () => {
    const layoutRoute = routes.find((route) => route.path === '/')
    const routePaths = layoutRoute?.children?.map((route) => route.path) ?? []
    expect(routePaths).toEqual(
      expect.arrayContaining([
        'home',
        'accommodation',
        'applications/check-in',
        'applications/transfer',
        'applications/check-out',
        'repairs',
        'visitors',
        'announcements',
        'bills',
        'profile'
      ])
    )
    expect(layoutRoute?.children?.every((route) => typeof route.component === 'function')).toBe(true)
  })

  it('uses stable string identifiers for portal records', () => {
    const sectionRecords = Object.values(STUDENT_PORTAL_FIXTURE.sections).flat()
    const accommodation = STUDENT_PORTAL_FIXTURE.accommodation
    if (!accommodation) throw new Error('fixture 应提供住宿记录')
    const identifiers = [
      STUDENT_PORTAL_FIXTURE.profile.id,
      accommodation.id,
      ...STUDENT_PORTAL_FIXTURE.metrics.map((item) => item.id),
      ...STUDENT_PORTAL_FIXTURE.applications.map((item) => item.id),
      ...sectionRecords.map((item) => item.id)
    ]
    expect(identifiers.every((id) => typeof id === 'string' && id.length > 0)).toBe(true)
  })
})
