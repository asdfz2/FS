import { createApp } from 'vue'
import App from '@/App.vue'

// 标题字体自托管；中文正文使用系统字体，避免首屏下载完整中文字体包
import '@fontsource/fraunces/400.css'
import '@fontsource/fraunces/600.css'
import { ElLoadingDirective, ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import 'element-plus/es/components/notification/style/css'
import 'element-plus/es/components/loading/style/css'
// ElMessage / ElNotification 内部用 el-icon 渲染图标，缺这套样式时弹窗容器没尺寸，
// icon 和 content 都不可见（看起来只剩一个纯色方块，没有 icon 也没有文字）
import 'element-plus/es/components/icon/style/css'
// 顺序很关键：先 token，再用 token 覆盖 Element 变量，最后全局微调
import '@/assets/css/tokens.scss'
import '@/assets/css/element-variables.scss'
import '@/assets/css/style.scss'
// 加载路由
import router from '@/router/router-static.js'
// 面包屑导航，注册为全局组件
import BreadCrumbs from '@/components/common/BreadCrumbs'
// ajax
import http from '@/utils/http.js'
// 基础配置
import base from '@/utils/base'
// 工具类
import { isAuth } from '@/utils/utils'
// storage 封装
import storage from '@/utils/storage'
// 上传组件
import FileUpload from '@/components/common/FileUpload'
// 数据校验工具类
import * as validate from '@/utils/validate.js'

// 主题初始化（挂载前完成，避免深色模式首屏闪白）：本地保存优先，否则跟系统
try {
  const saved = JSON.parse(localStorage.getItem('theme') || 'null')
  document.documentElement.dataset.theme =
    saved || (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light')
} catch {
  document.documentElement.dataset.theme = 'light'
}

const app = createApp(App)

app.config.globalProperties.$validate = validate
app.config.globalProperties.$http = http
app.config.globalProperties.$base = base.get()
app.config.globalProperties.$project = base.getProjectName()
app.config.globalProperties.$storage = storage
app.config.globalProperties.isAuth = isAuth

app.use(router)

app.config.globalProperties.$message = ElMessage
app.config.globalProperties.$confirm = ElMessageBox.confirm
app.config.globalProperties.$prompt = ElMessageBox.prompt
app.config.globalProperties.$alert = ElMessageBox.alert
app.config.globalProperties.$notify = ElNotification
app.directive('loading', ElLoadingDirective)

// 注册全局组件
app.component('bread-crumbs', BreadCrumbs)
app.component('file-upload', FileUpload)

app.mount('#app')
