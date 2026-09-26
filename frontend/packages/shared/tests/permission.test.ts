import { describe, expect, it } from 'vitest'

import { hasPermission } from '../src/auth/permission'

describe('hasPermission', () => {
  it('returns true when all required permissions exist', () => {
    expect(hasPermission(['utility:dashboard:view', 'repair:order:view'], 'utility:dashboard:view')).toBe(true)
  })

  it('returns false when any permission is missing', () => {
    expect(hasPermission(['repair:order:view'], ['repair:order:view', 'utility:dashboard:view'])).toBe(false)
  })
})
