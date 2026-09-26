import { afterEach, describe, expect, it } from 'vitest'

import { clearAccessToken, getAccessToken, setAccessToken } from '../src/auth/token-store'

describe('in-memory token store', () => {
  afterEach(() => clearAccessToken())

  it('keeps the access token in memory and clears it on logout', () => {
    setAccessToken('memory-only-token')
    expect(getAccessToken()).toBe('memory-only-token')
    clearAccessToken()
    expect(getAccessToken()).toBeNull()
  })
})
