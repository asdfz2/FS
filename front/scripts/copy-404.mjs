import { copyFileSync } from 'node:fs'

// GitHub Pages 无 SPA 回退：用 404.html 承接 history 深链接刷新（静态托管下仍返回 404 状态码，但页面可正常启动）
copyFileSync(new URL('../dist/index.html', import.meta.url), new URL('../dist/404.html', import.meta.url))
