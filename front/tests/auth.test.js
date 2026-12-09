import { beforeEach, describe, expect, it } from 'vitest'
import { authGuard } from '@/router/guards'
import { isAuth } from '@/utils/utils'
import { authState, clearAuth } from '@/utils/authState'

function route(meta = {}, fullPath = '/') {
  return {
    fullPath,
    matched: [{ meta }],
  }
}

describe('authGuard', () => {
  beforeEach(() => {
    clearAuth()
    localStorage.clear()
  })

  it('redirects anonymous users from protected user pages to login', () => {
    expect(authGuard(route({ requiresUser: true }, '/front/storeup'))).toEqual({
      path: '/login',
      query: { redirect: '/front/storeup' },
    })
  })

  it('allows only administrators into the admin shell', () => {
    authState.role = '用户'
    expect(authGuard(route({ requiresAdmin: true }, '/index'))).toEqual({ path: '/front' })

    authState.role = '管理员'
    expect(authGuard(route({ requiresAdmin: true }, '/index'))).toBe(true)
  })

  it('redirects anonymous users from the admin shell to login', () => {
    expect(authGuard(route({ requiresAdmin: true }, '/index'))).toEqual({
      path: '/login',
      query: { redirect: '/index' },
    })
  })
})

describe('isAuth', () => {
  beforeEach(() => {
    localStorage.clear()
  })

  it('does not grant administrator permissions without a role', () => {
    expect(isAuth('meishijianshang', '删除')).toBe(false)
  })

  it('checks permissions against the current role menu', () => {
    localStorage.setItem('role', JSON.stringify('管理员'))
    expect(isAuth('meishijianshang', '删除')).toBe(true)
  })
})
