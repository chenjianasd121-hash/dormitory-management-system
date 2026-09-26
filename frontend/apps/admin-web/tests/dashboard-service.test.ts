import { describe, expect, it } from 'vitest'

import { DASHBOARD_FIXTURE } from '../src/fixtures/dashboard-fixture'

describe('utility dashboard fixture contract', () => {
  it('provides stable string identifiers for every dashboard record', () => {
    const identifiers = [
      ...DASHBOARD_FIXTURE.metrics.map((item) => item.id),
      ...DASHBOARD_FIXTURE.alerts.map((item) => item.id),
      ...DASHBOARD_FIXTURE.rankings.map((item) => item.id),
      ...DASHBOARD_FIXTURE.activities.map((item) => item.id)
    ]
    expect(identifiers.every((id) => typeof id === 'string' && id.length > 0)).toBe(true)
  })

  it('keeps percentages within the semantic progress range', () => {
    expect(DASHBOARD_FIXTURE.billingProgress.every((item) => item.percentage >= 0 && item.percentage <= 100)).toBe(true)
  })
})
