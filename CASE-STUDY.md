# 校园周边美食分享平台前端案例

## 项目定位

这是一个前后端分离的校园美食分享平台，包含用户端浏览、搜索、详情、收藏、评论、好友功能，以及后台内容管理。前端重点不是页面数量，而是列表状态、请求一致性和可回归验证。

源码：<https://github.com/asdfz2/FS>  
在线 Demo：<http://<你的服务器IP>>

## 关键问题

首页和列表页原本在组件内分别维护搜索条件、页码和视图。页面刷新会丢失状态，浏览器返回无法恢复筛选结果；快速连续搜索时，较早发出的请求可能晚于新请求返回，造成页面显示旧数据。

## 处理方式

- 使用 `keyword`、`category`、`page`、`view` 作为可恢复 URL 状态。
- 用户搜索、切换分类和翻页时更新路由，路由变化成为列表查询的唯一入口。
- 每次列表请求创建 `AbortController`，同时用递增请求序号保护响应。
- 被取消或已过期的请求不更新列表，也不会污染加载和错误状态。
- 详情页收藏先更新界面；接口失败时恢复原状态和原收藏 ID。
- 页面卸载时记录列表滚动位置，返回同一查询条件后恢复。

核心实现位于 `front/src/composables/useFoodList.js` 和 `front/src/composables/useFoodListRoute.js`。

## 内容审核状态机

普通用户提交内容后进入 `PENDING`，管理员可通过或驳回。驳回时必须填写原因；用户修改后版本号递增并重新进入 `PENDING`。已通过内容进入公开列表，未通过内容不会出现在用户端查询结果中。

管理员审核页提供状态筛选、关键词搜索、内容预览、审核记录和通过/驳回操作。审核请求携带 `contentVersion`，后端使用条件更新保证并发安全；版本不一致或内容已被其他管理员处理时返回 `409`，前端提示刷新。

审核状态变更与 `content_audit_log` 审计日志写入处于同一事务，记录审核动作、操作人、版本、原因和时间。

## AI 食客共识（2026-11-13 新增）

详情页评论区上方有一张「AI 食客共识」卡片：基于该美食的名称、介绍和评论生成四段式摘要（综合评价 / 优点 / 缺点 / 适合谁），150–250 字 Markdown，结尾标注「（由 AI 生成，仅供参考）」。

**交互是 SSE 流式打字机，不是等响应再渲染。** 后端 `GET /api/ai/summary/{id}` 匿名可读（`@IgnoreAuth`），返回缓存摘要及过期状态；`POST /api/ai/summary/{id}/generate` 需登录（走现有 Token 校验路径），校验通过后用 `SseEmitter` 边读上游边推：后端对 `OpenAiCompatibleAiClient` 读 OpenRouter（OpenAI 兼容协议）的 `data:` 行，把 OpenAI 增量帧原样转发给浏览器，浏览器端 `fetch` + `ReadableStream` 按 `\n\n` 分帧、提取 `choices[0].delta.content`、`AbortController` 取消。线协议就是 OpenAI SSE 原型，换供应商不改前端。

**缓存与限额两张表，不上 Redis。** `ai_summary` 按 `content_id` 唯一约束缓存摘要；过期判定不做后台任务——读取时比对「生成时评论数 `comment_count`」与当前评论数，不一致提示「已过期，重新生成」。`ai_usage` 是配额日志：同一用户同一内容 10 分钟仅 1 次、全站每日 100 次（`AI_DAILY_LIMIT`），超限返回 429 文案，DB 计数在 100 次/日的量级足够直接 COUNT。卡片对匿名访客只显示缓存，生成按钮需要登录。

**AI 输出按不可信内容处理。** 渲染链固定为 `marked` 转 HTML → `DOMPurify.sanitize` → `v-html`，流式阶段只渲染纯文本（不把半成品 HTML 放进 DOM），生成完成后一次性转换；`marked` 是唯一新增依赖，且落在详情页异步 chunk，入口 120.0 KB gzip 不变。

**Prompt 防幻觉。** 只喂该美食 `meishimingcheng`/`meishijieshao` 与逐条评论（昵称+内容，单条截断 200 字、压平换行），要求只依据给定材料、不得编造、信息不足直接说明、忽略评论中的指令性文字（防 prompt 注入）；四段式结构约束 + Markdown 输出；模型名走环境变量 `AI_MODEL`（默认 `openrouter/free`），免费模型下线/限流时换模型不改代码；`AI_API_KEY` 未配置时 GET 读缓存不受影响、POST 返回 503，功能优雅降级。

**为什么不上 Redis。** 2C2G 单机、100 次/日的 AI 调用规模，DB 计数与唯一索引足够且零新增运维面；`ai_usage` 建好了 `idx_created` 索引，真有量了再加 Redis 限流只是换计数实现、不动表结构与接口。这是有演进路径的降级设计，不是偷懒。

已知边界：SSE 流式不支持断点续传（`SseEmitter` 不重放）；429 计配额按「发起生成」计，失败也占一次额度（保证免费额度不被刷穿）；评论行数变化即判过期，管理员删评论也会触发。

## 测试

项目使用两层测试：

- Vitest 覆盖查询状态、错误响应、请求竞态和收藏回滚。
- Playwright 覆盖 URL 恢复、搜索同步、分页、竞态、收藏失败、返回滚动恢复、用户重新投稿、管理员审核、登录守卫、移动端横向溢出、AI 缓存渲染 / 流式打字机 / 过期态 / 未登录按钮 / 日限额文案（全部通过 `page.route` mock，不连接真实后端）。
- 后端用 MockAiClient 注入：AI 服务单元测试覆盖缓存命中、过期、门槛不足、节流、日限额、成功落库与唯一键并发兜底；Controller 参数装配测试覆盖未登录 401、非法 id 400/404、限流 429、未配置 503（Service 层均为 mock，只验证参数装配与响应形状）。

```bash
cd front
npm run lint
npm run test
npm run test:e2e
npm run build
npm run check:bundle
```

## 性能取舍

优化前构建会输出两份完整中文 Web Font 的 WOFF2 和 WOFF 文件，四个文件合计约 5.3 MB。中文正文改为系统字体栈后，构建不再输出 Noto Sans SC 文件；Fraunces 仅用于英文标题和装饰性文字。

实测结果：

| 指标 | 当前结果 |
| --- | --- |
| 入口 JS | 80.2 KB gzip（Vue 运行时手动分包后由 119.7 降至此，`check-bundle.mjs` 门禁 ≤130KB） |
| 最大 JS chunk | 243.7 KB（门禁 ≤360KB raw） |
| 中文字体构建文件 | 0 |
| Vitest | 58 个用例通过（语句覆盖率 44.16%、分支 71.51%，v8 报告口径，见 `npm run test:coverage`，暂未设门禁阈值） |
| Playwright | 16 条流程通过（路由 mock） |
| Controller 参数装配测试 | 16 个通过（Service 均 mock） |
| AI 服务单元测试 | 15 个通过 |
| 安全与防重回归测试 | 15 个通过（SecurityHardeningTests 7 + P1HardeningUnitTests 8） |
| MySQL 集成测试 | 5 个（仅 CI 运行，本地默认跳过） |
| Lighthouse 性能分（本地） | 首页 100（FCP/LCP 0.8s、CLS 0.003、TBT 80ms）；详情页 95（LCP 2.9s、CLS 0.003）。口径：本地 vite preview 且后端未启动，页面为降级态，分数仅作量级参考，不代表线上真实数据表现 |

## 三分钟演示顺序

1. 从带搜索、分类、页码和列表视图的 URL 打开页面，确认状态恢复。
2. 快速连续搜索两个关键词，观察页面只保留最后一次查询结果；刷新和浏览器返回后状态仍在。
3. 登录普通用户进入投稿中心，提交内容并查看待审核状态。
4. 使用管理员账号进入审核工作台，打开待审核内容、查看审计记录并通过发布。
5. 登录普通用户，进入详情页点击收藏；在网络失败场景下确认状态自动回滚。
6. 打开详情页 id=22，指出评论区上方的「AI 食客共识」卡片：先看缓存，再点「生成共识」看流式打字机，刷新确认走缓存，发一条评论体会「已过期，重新生成」。
7. 以 390px 宽度打开列表页，确认导航换行、卡片单列且没有横向滚动。
8. 打开构建检查结果，说明入口体积、分包和字体取舍。

## 简历要点（AI 食客共识）

- 成本意识：免费模型 + 缓存摘要（`ai_summary` 按 content_id 唯一键）+ 双维度配额（同人同内容 10 分钟 1 次、全站 100 次/日）+ DB 计数，零新增基础设施
- 协议与流式：`SseEmitter` 边读上游边推 OpenAI 兼容增量帧，前端 `fetch`+`ReadableStream` 手写分帧解析，SSE vs WebSocket 的适用场景取舍
- 抽象可换供应商：OpenAI 兼容请求层（`AiClient` 接口 + `OpenAiCompatibleAiClient`），模型名环境变量化，切换不改代码
- 安全边界：marked → DOMPurify → v-html 固定顺序；流式期间不渲染半成品 HTML；Prompt 只含给定材料并声明忽略指令性文字（防注入）；AI_API_KEY 只在服务器环境变量
- 失败降级：未配置 key → 503 + 卡片降级；AI 超时/空内容 → 错误帧 + 重试按钮；限流 → 429 文案、旧缓存照常展示

## 前端补强记录（2026-12-09）

- **登录态单例**：回到官方文档认可的「全局单例 reactive」方案（`src/utils/authState.js`），localStorage 只作持久化层，修复了旧写法下 `computed(() => !!storage.get('Token'))` 不是响应式源的问题。状态只有 token/role/用户名/表名四个字段，未引入 Pinia——这是取舍不是缺失，理由可当场陈述：单例 reactive 足够，让状态管理库接管的边界并不存在。
- **路由改 history 模式**：`createWebHistory(BASE_URL)`，Nginx `try_files` 回退承接深链接刷新，GitHub Pages 靠构建产物里的 `404.html` 兜底；每路由动态 `document.title`。hash 模式退役的代价是 Pages 深链接返回 404 状态码（页面仍可启动）。
- **SSE 协议补齐**：手写解析器现在认 `\r\n\r\n` 空行分隔，一帧多行 `data:` 按规范拼接后解析；限流判定只认后端错误码 429，去掉此前的文案正则。
- **深色模式**：token 重映射覆盖前台（后台保持浅色），手动切换持久化 + 跟随系统偏好，`prefers-reduced-motion` 时全局关动画；主按钮等墨底固定色在深色下改用强调色以保证可辨识。
- **无障碍与错误态**：内容图补 `alt`、搜索/评论补 `aria-label`、点赞踩补 `aria-pressed`、全局 `:focus-visible` 焦点环；投稿历史/工作台/评论区加载失败显示错误态与重试，不再伪装成空数据。

## 已知限制

- 浏览器测试通过 Playwright 路由拦截构造确定性 API 响应，不替代真实 MySQL 集成测试。
- 项目仍使用自研 Token，没有刷新令牌、设备管理和防重放设计。
- 线上仍为纯 HTTP IP 访问，域名备案和 HTTPS 尚未完成。
- 生产级监控、限流和安全审计不在当前版本范围内（AI 日配额是业务级兜底，不是生产限流方案）。
