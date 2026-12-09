# 阿里云单机部署指南（国内环境）

架构：一台服务器跑三个容器 —— MySQL 8 + Spring Boot 后端 + Nginx（托管前端构建产物并反代 `/api`）。同源部署，无跨域问题。

## 一、准备服务器

推荐**轻量应用服务器**（2核2G 起步，选 Ubuntu 22.04/24 镜像即可；价格和新用户/学生优惠以阿里云官网为准，本文不承诺具体数字）。

买好后记下公网 IP，安全组/防火墙放行：

| 端口 | 用途 | 建议 |
| --- | --- | --- |
| 80 | HTTP 访问 | 对公网开放 |
| 22 | SSH | 建议限制为你常用 IP |

MySQL 3306 **不对公网开放**（compose 里没有映射），只有容器网络内能连。

## 二、部署步骤

```bash
# 1. 登录服务器后安装 Docker（自带 Docker 镜像可跳过）
curl -fsSL https://get.docker.com | bash
systemctl enable --now docker

# 2. 拉代码
git clone https://github.com/asdfz2/FS.git
cd FS

# 3. 生成数据库强密码并写入 .env
openssl rand -base64 18   # 复制输出
cp .env.example .env
vi .env                   # DB_PASSWORD=粘贴强密码

# 4. 构建并启动（首次构建约几分钟）
docker compose up -d --build

# 5. 看状态
docker compose ps
docker compose logs -f app   # 看到 Started SpringbootSchemaApplication 即成功
```

浏览器访问 `http://<你的公网IP>/`。

首次启动 MySQL 会自动执行 `FS.sql` 建表导演示数据；之后重启不会重复导入（数据在 `mysql-data` 卷里持久化）。

## 三、上线前必做（安全）

1. **改掉演示密码**。仓库和 README 里有公开的演示账号口令（管理员 `admin / ***REDACTED***`，普通用户见 README 演示账号表）。存量库先执行迁移 `sql/migrations/20261209_rotate_seed_passwords.sql` 轮换旧种子口令，然后登录后台改密，或直接改库：

   ```bash
   # 先本地生成 BCrypt 哈希（保留 $2 开头完整字符串），然后：
   docker compose exec mysql mysql -uroot -p<你的DB_PASSWORD> fs \
     -e "UPDATE users SET password='<新BCrypt哈希>' WHERE username='admin';"
   ```

2. `.env` 不要提交到 Git（`.gitignore` 已排除 `.env` / `.env.*`，保留 `.env.example` 模板）。
3. 服务器定期 `apt update && apt upgrade`。

## 四、域名与备案（重要前提）

- 中国大陆服务器**绑域名对外提供网站服务需要 ICP 备案**（要有域名，流程约 1–2 周，在阿里云备案控制台走）。
- 简历项目链接如果用纯 IP 形式能访问，但观感差且无法上 HTTPS；正式对外建议：注册域名 → 备案 → Nginx 配证书（可用 certbot 或阿里云免费证书）。
- 不想备案的替代：买香港/海外节点（免备案，延迟略高）。

## 五、日常更新

```bash
cd /root/FS
git pull --ff-only
docker compose stop mysql          # 见下方"构建期间"——必须
docker compose build web
docker compose up -d web
docker compose start mysql
```

上传的图片存在 `upload-data` 卷中，重建容器不丢失；数据库同理。

### 内容审核工作流升级

本次升级新增投稿状态、内容版本和审核日志表。先备份数据库，再执行迁移：

```bash
cd /root/FS
git pull --ff-only
docker compose exec -T mysql sh -c \
  'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" fs' \
  < sql/migrations/20261109_content_review_workflow.sql
docker compose stop mysql
docker compose build app web
docker compose up -d mysql app web
```

## 六、AI 食客共识（2026-11-13 升级）

本次升级新增：`ai_summary`（摘要缓存）、`ai_usage`（生成配额日志）两张表、详情页「AI 食客共识」卡片（SSE 流式生成）、后端 `/api/ai/summary/*` 两个接口。

**密钥只放服务器 `.env`，绝不进仓库、绝不写进镜像。** 前端任何时候都接触不到这把 key（浏览器只连 `/api`）。

### 1. 备份数据库

```bash
cd /root/FS
docker compose exec -T mysql sh -c \
  'exec mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" fs' > /tmp/fs-backup-$(date +%Y%m%d).sql
```

### 2. 服务器 `.env` 注入 AI 配置

在服务器上直接编辑（key 不走聊天、不进 git）：

```bash
vi /root/FS/.env
# 追加（没有 key 就先把 AI_API_KEY= 留空，功能降级不影响其余页面）：
AI_API_KEY=<你在 OpenRouter 申请的 key，https://openrouter.ai/keys>
AI_BASE_URL=https://openrouter.ai/api/v1
# 线上推荐 baidu/ernie-5.5-flash-preview:free：直连实测 finish=stop、正文 205 字、中文四段结构稳定
# openrouter/free 是路由型号，2026-11-13 实测会挑中递归/推理型小模型（recursive/flint-v1.0、liquid/lfm-3-1.7b 等），
# 它们把 1024 token 全花在 reasoning 上、正文为空 —— 客户端已加 max_tokens=4096 + effort=low 兜底，但不如直接切到验证过的型号
AI_MODEL=baidu/ernie-5.5-flash-preview:free
AI_DAILY_LIMIT=100
```

- 未配置 `AI_API_KEY` 时：`GET /api/ai/summary/{id}` 读缓存正常，`POST .../generate` 返回 503，卡片显示「AI 共识暂时不可用」。页面其余功能零影响。

### 3. 执行迁移与补种

```bash
cd /root/FS
git pull --ff-only
docker compose exec -T mysql sh -c \
  'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" fs' \
  < sql/migrations/20261113_ai_summary.sql        # 建表，可重复执行

docker compose exec -T mysql sh -c \
  'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" fs' \
  < sql/migrations/20261113_ai_summary_seed.sql   # 给 22/24 号美食补评论到 4 条，可重复执行
```

迁移文件已内置 `SET NAMES`，默认客户端字符集即可正常导入。补种**只增不删**，与现有演示数据一致。

### 4. 重建后端、更新前端

```bash
cd /root/FS
# 构建前先停 MySQL（见上文「构建期间：先停 MySQL」）
docker compose stop mysql
docker compose build app
docker compose up -d mysql app

# 前端按你现有的 2C2G 路径：本地 build + docker cp 注入
# 本地
cd front && npm ci && npm run build
tar -czf dist-new.tar.gz -C dist .
scp dist-new.tar.gz root@<你的公网IP>:/tmp/
# 服务器
ssh root@<你的公网IP>
mkdir -p /tmp/dist && tar -xzf /tmp/dist-new.tar.gz -C /tmp/dist
docker cp /tmp/dist/. fs-web-1:/usr/share/nginx/html/
```

### 5. 线上实测清单

1. 浏览器打开 `http://<server-ip>/#/front/meishijianshang/detail?id=22`，确认评论区上方出现「AI 食客共识」卡片（未登录可见缓存，按钮为「登录后可生成」）
2. 登录 `用户1 / ***REDACTED***`，卡片变为「生成共识」（无缓存时）/「重新生成」（有缓存时）
3. 点生成 → 看到逐字流式渲染 → 完成后显示四段 Markdown 摘要（综合评价/优点/缺点/适合谁，结尾「（由 AI 生成，仅供参考）」）
4. 刷新页面 → 直接读缓存，秒开，不再调用模型
5. 过期演示：发一条新评论 → 刷新 → 卡片出现「评论数已变化……可能已过期」→ 点「重新生成」→ 摘要恢复
6. 限流文案：连续两次生成（同一账号同一内容 10 分钟内），第二次看到「同一内容 10 分钟内只能生成一次」
7. 从 `.env` 删掉 `AI_API_KEY` 并 `docker compose up -d app` → 「生成」返回 503、卡片显示「AI 共识暂时不可用」；恢复 key 再重启即可

### 6. 当日可用免费模型（2026-11-13 核对）

`AI_MODEL` 走环境变量，默认 `openrouter/free`（仓库默认值）；**线上推荐 `baidu/ernie-5.5-flash-preview:free`**（2026-11-13 实测唯一稳定出正文的免费模型）。当日 `:free` 清单（摘录常用）：

| 模型 | 说明 |
| --- | --- |
| `baidu/ernie-5.5-flash-preview:free` | **线上当前值**。中文原生，直连实测稳定：finish=stop、正文 205 字、四段结构 + 结尾标注 |
| `openrouter/free` | 路由型号。2026-11-13 实测路由到 recursive/flint-v1.0:free（max_tokens 全吃 reasoning，正文为空），不推荐 |
| `google/gemma-4-31b-it:free` | 多语言通用，但上游频繁 429 限流，可用性差 |
| `nvidia/nemotron-3-ultra-550b-a55b:free` | 大参数，但默认 reasoning 预算吃不下正文，需 effort=low |
| `liquid/lfm-3-1.7b:free` | 勿用，正文必空（与 apodex-1.1-mini 同类问题） |

> 已知坑（2026-11-13 实测结论，务必读）：**免费推理型模型会把 token 全部花在 reasoning 字段上，`delta.content` 为空**——这是"AI 返回内容为空"的唯一根因。客户端已内置 `max_tokens=4096` + `reasoning: {effort: "low"}` 兜底；若换到新模型仍空正文，优先怀疑这一点，直接换 ernie。

> 免费型号随时可能下线。查看最新清单：
> `curl -s https://openrouter.ai/api/v1/models | jq '.data[].id | select(endswith(":free"))'`

切换模型**只改 `.env` 的 `AI_MODEL`，不改代码**，`docker compose up -d app` 后生效。

> 临时切换（例：免费池当日耗尽、演示前临时用付费低价模型如 `qwen/qwen3.8-flash`）演示结束后**记得切回** `baidu/ernie-5.5-flash-preview:free` 并 `docker compose up -d app`——付费模型会按 token 计费，虽然单次不到一分钱，但别让它长期跑着。

### 7. 回滚

功能降级不需要回滚代码：从 `.env` 删掉 `AI_API_KEY` 重启 `app`，卡片保留缓存展示、生成返回 503。
彻底下线：`docker compose stop app` 前先确认 Nginx 静态页不依赖 `/api`；数据库两张表可留存（不占用业务逻辑）。

迁移会给历史内容写入 `APPROVED` 状态和版本 `1`，不会删除原有记录。

### 只改前端时

改 `front/` 下的文件时，`app` 和 `mysql` 都不需要动：

```bash
cd /root/FS
git pull --ff-only
docker compose stop mysql
docker compose build web
docker compose up -d web
docker compose start mysql
```

### 构建期间：先停 MySQL

2核2G 机器上同时跑 MySQL + Spring Boot + Vite 构建，内存和 CPU 都会打满。
实测后果是 **sshd 握手超时，连不上机器**（`kex_exchange_identification: Connection timed out`），
阿里云控制台的远程连接也会一并失败，只能去控制台点「重启」。

构建前 `docker compose stop mysql` 能腾出约 400MB，构建完记得 `start` 回来。
构建本身放后台跑，避免 SSH 会话被长时间占住：

```bash
nohup docker compose build --progress plain web > /tmp/webbuild.log 2>&1 &
tail -f /tmp/webbuild.log     # 另开一个会话观察
```

### SSH 连不上时的排查

先确认是机器的问题还是本地网络的问题：

```bash
curl -s -o /dev/null -w "%{http_code}\n" http://<公网IP>/    # 网站还活着吗
Test-NetConnection <公网IP> -Port 22                          # 端口通吗
```

网站 200 但 SSH banner 超时 = 机器负载过高，等构建结束或去控制台重启。
端口不通 = 安全组或防火墙问题。

SSH 会话**间隔开**，连续快速发起多次连接也会触发超时。

### 服务器上的代码应该是 git 工作副本

如果 `cd /root/FS && git status` 报 `not a git repository`，说明代码是 ZIP 解压或
scp 上传的副本，`git pull` 执行不了。要转成 git 工作副本（先备份，确认无独有改动再换）：

```bash
cd /root && tar czf /root/FS-backup.tar.gz FS     # 1. 备份
git clone https://github.com/<owner>/<repo>.git FS-git   # 2. 拉到旁边
cd FS-git && git ls-files | while IFS= read -r f; do
  mkdir -p "/root/FS/$(dirname "$f")" && cp "$f" "/root/FS/$f"
done                                           # 3. 同步跟踪文件
mv /root/FS-git/.git /root/FS/.git && rm -rf /root/FS-git   # 4. 只搬 .git 进去
cd /root/FS && git checkout -- . && git status  # 5. 校验
```

第 3 步只覆盖 git 跟踪的文件，`.env`、`back/log.txt` 等运行时文件原地不动。
第 5 步 `git status` 应该只显示 `?? .env`，或因 `.gitignore` 已排除 `.env` 而完全干净。

> `git checkout -- .` 会还原**所有被 git 跟踪**的文件。如果你把运行时文件误提交进了仓库，
> 这一步会把它一并覆盖掉——所以第 1 步的 tar 备份不是走形式，别跳过。
> 验证完确认网站正常，备份可保留几天后再删。

### .env 不进版本库

`.env` 只存在于部署机器上，含 `DB_PASSWORD`，绝不能提交。
仓库 `.gitignore` 已排除 `.env` / `.env.*`（保留 `.env.example`）。
新增部署机器时按第二节生成 `.env` 即可，仓库里只有无密码的模板。

### 磁盘清理

构建缓存会累积，2G 机器尤其明显：

```bash
docker system df                    # 看占用
docker builder prune -f             # 清构建缓存，不影响运行中的容器
```

上传图片（`upload-data` 卷）和数据库（`mysql-data` 卷）**不要动**，删了数据就没了。
