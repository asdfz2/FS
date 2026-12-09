const storage = {
  set(key, value) {
    localStorage.setItem(key, JSON.stringify(value))
  },
  get(key) {
    const raw = localStorage.getItem(key)
    if (raw == null) return ''
    try {
      const parsed = JSON.parse(raw)
      return parsed == null ? '' : parsed
    } catch {
      // 兼容早期手写裸字符串：仅去掉首尾引号
      return raw.replace(/^"|"$/g, '')
    }
  },
  getObj(key) {
    const raw = localStorage.getItem(key)
    if (raw == null) return null
    try {
      return JSON.parse(raw)
    } catch {
      return null
    }
  },
  remove(key) {
    localStorage.removeItem(key)
  },
}
export default storage
