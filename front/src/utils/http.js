import axios from 'axios'
import router from '@/router/router-static'
import storage from '@/utils/storage'
import { apiBase } from '@/utils/api-base'

const http = axios.create({
  timeout: 1000 * 15,
  withCredentials: true,
  baseURL: apiBase ? `${apiBase}/api` : '/api',
  headers: {
    'Content-Type': 'application/json; charset=utf-8',
  },
})
http.interceptors.request.use(
  (config) => {
    const token = storage.get('Token')
    if (token) {
      config.headers['Token'] = token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  },
)
http.interceptors.response.use(
  (response) => {
    if (response.data && response.data.code === 401) {
      // 401 必须清干净所有身份态，否则 localStorage 里的 role 仍让路由守卫放行后台
      storage.remove('Token')
      storage.remove('role')
      storage.remove('adminName')
      storage.remove('sessionTable')
      storage.remove('loginTable')
      try {
        const currentRoute = router.currentRoute
          ? router.currentRoute.value
            ? router.currentRoute.value.name
            : null
          : null
        if (
          currentRoute &&
          currentRoute !== 'frontHome' &&
          currentRoute !== 'frontMeishijianshang' &&
          currentRoute !== 'frontWodehaoyou' &&
          currentRoute !== 'frontStoreup' &&
          currentRoute !== 'frontMeishijianshangDetail' &&
          currentRoute !== 'login' &&
          currentRoute !== 'register'
        ) {
          router.push({ name: 'login' })
        } else if (currentRoute) {
          const currentPath = router.currentRoute.value.fullPath || '/front'
          router.push({ name: 'login', query: { redirect: currentPath } })
        }
      } catch {}
    }
    return response
  },
  (error) => {
    return Promise.reject(error)
  },
)
export default http
