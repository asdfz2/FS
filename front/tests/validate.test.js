import { describe, expect, it } from 'vitest'
import { checkIdCard, isEmail, isMobile } from '@/utils/validate'

describe('validate', () => {
  it('validates common form inputs', () => {
    expect(isEmail('student@example.com')).toBe(true)
    expect(isEmail('invalid-email')).toBe(false)
    expect(isMobile('13911112222')).toBe(true)
    expect(isMobile('12345')).toBe(false)
  })

  it('checks Chinese ID card format only', () => {
    expect(checkIdCard('11010120000101001X')).toBe(true)
    expect(checkIdCard('123')).toBe(false)
  })
})
