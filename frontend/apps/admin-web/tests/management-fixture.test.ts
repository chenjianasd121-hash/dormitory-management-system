import { describe, expect, it } from 'vitest'

import { ADMIN_MODULE_CONFIGS, ADMIN_MODULE_RECORDS } from '../src/fixtures/management-fixture'
import { AdminModuleKey } from '../src/types/management'

describe('admin management modules', () => {
  it('covers the management modules required by the frontend specification', () => {
    expect(Object.keys(ADMIN_MODULE_CONFIGS).sort()).toEqual(Object.values(AdminModuleKey).sort())
  })

  it('uses string IDs and keeps fixture data outside page components', () => {
    const records = Object.values(ADMIN_MODULE_RECORDS).flat()
    expect(records.length).toBeGreaterThan(20)
    expect(records.every((record) => typeof record.id === 'string' && record.id.length > 0)).toBe(true)
  })

  it('defines a visible status column for every module', () => {
    expect(
      Object.values(ADMIN_MODULE_CONFIGS).every((config) =>
        config.columns.some((column) => column.kind === 'status')
      )
    ).toBe(true)
  })
})
