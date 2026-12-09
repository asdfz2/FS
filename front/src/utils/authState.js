import { computed, reactive } from 'vue'
import storage from '@/utils/storage'

/**
 * 登录态单例：全局唯一响应式状态，localStorage 只作持久化层。
 * 状态只有 token/role/adminName/sessionTable 四个字段，官方文档认可的
 * 「全局单例 reactive」是足够解法；大规模共享状态再上 Pinia。
 */
export const authState = reactive({
  token: storage.get('Token') || '',
  role: storage.get('role') || '',
  adminName: storage.get('adminName') || '',
  sessionTable: storage.get('sessionTable') || '',
})

export const isLoggedIn = computed(() => !!authState.token)

const KEYS = ['token', 'role', 'adminName', 'sessionTable']
const STORAGE_KEYS = {
  token: 'Token',
  role: 'role',
  adminName: 'adminName',
  sessionTable: 'sessionTable',
}

export function setAuth(partial = {}) {
  for (const key of KEYS) {
    if (partial[key] !== undefined) {
      authState[key] = partial[key]
      storage.set(STORAGE_KEYS[key], partial[key])
    }
  }
}

export function clearAuth() {
  for (const key of KEYS) {
    authState[key] = ''
    storage.remove(STORAGE_KEYS[key])
  }
  storage.remove('loginTable')
}
