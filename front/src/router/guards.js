import { authState } from '@/utils/authState'

export function authGuard(to) {
  const requiresUser = to.matched.some((record) => record.meta.requiresUser)
  const requiresAdmin = to.matched.some((record) => record.meta.requiresAdmin)
  const role = authState.role

  if (requiresUser && role !== '用户') {
    if (!role) return { path: '/login', query: { redirect: to.fullPath } }
    return { path: '/front' }
  }
  if (requiresAdmin && role !== '管理员') {
    if (!role) return { path: '/login', query: { redirect: to.fullPath } }
    return { path: '/front' }
  }
  return true
}
