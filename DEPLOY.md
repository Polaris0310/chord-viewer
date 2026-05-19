# 部署到 Railway（免费额度）

整个流程分三步：
1. 把项目推到 GitHub
2. 在 Railway 上连接 GitHub 仓库
3. 生成公网域名后任何人都能访问

总耗时大概 15-20 分钟（第一次构建 Maven 下载依赖会慢一点）。

**Railway 和 Render 的区别**：
- Railway 每月有 **$5 免费额度**，小项目跑不满
- **不会自动休眠**，访问没有冷启动延迟
- 跑超额度才会停服（不会扣钱，因为没绑卡）

---

## 准备：注册账号

需要两个账号（都免费，邮箱注册即可）：

1. **GitHub** — https://github.com/signup
2. **Railway** — https://railway.com/  （建议「Login with GitHub」直接用 GitHub 登录）

---

## 步骤 1：把项目推到 GitHub

### 1.1 在本地装 Git（如果还没有）

打开命令行，运行 `git --version`，如果显示版本号就跳到 1.2。
否则去 https://git-scm.com/download/win 下载 Windows 版安装，一路默认即可。

### 1.2 在 GitHub 上新建一个仓库

1. 登录 GitHub，点右上角 **+** → **New repository**
2. Repository name 填 `chord-viewer`
3. 选 **Public**（私有也能用，但免费层有限制）
4. **不要**勾选 "Add a README"、"Add .gitignore"、"Add a license"
5. 点 **Create repository**

创建后会跳到一个空仓库页，记下页面顶部那段 URL，类似：

```
https://github.com/你的用户名/chord-viewer.git
```

### 1.3 把本地代码推上去

打开 **命令提示符 (cmd)** 或 **PowerShell**，进入项目目录：

```bash
cd C:\Users\wuzx3\eclipse-workspace\ChordViewer
```

第一次用 Git 要配置一下身份（任意邮箱和昵称）：

```bash
git config --global user.name "你的昵称"
git config --global user.email "你的邮箱@example.com"
```

然后执行以下命令（依次复制粘贴，每行回车）：

```bash
git init
git add .
git commit -m "first commit"
git branch -M main
git remote add origin https://github.com/你的用户名/chord-viewer.git
git push -u origin main
```

**第一次 push 会弹出登录窗口**：
- 推荐选「Sign in with your browser」用浏览器登录
- 或者用 GitHub 的 Personal Access Token 当密码（不能直接用 GitHub 密码了）

成功后回到 GitHub 仓库页面刷新，应该能看到所有文件。

---

## 步骤 2：在 Railway 上部署

1. 登录 https://railway.com/dashboard
2. 点 **New Project**
3. 选 **Deploy from GitHub repo**
4. 第一次会让你授权 Railway 读取 GitHub 仓库
   - 推荐选 **Only select repositories** → 只勾 `chord-viewer` 一个
   - 然后点 **Install & Authorize**
5. 回到 Railway，在仓库列表里点 `chord-viewer`
6. Railway 自动开始构建，几秒内你会看到一个新建的服务卡片
7. 在卡片上点进去，进入 **Deployments** 标签可以看构建日志

第一次构建大概要 **3-5 分钟**（下载 Maven + Spring Boot 依赖）。
日志里看到 `Started ChordApplication in X.X seconds` 就是启动成功。

### 步骤 3：生成公网域名（默认是没有的！）

Railway 默认只给一个内网地址，要手动开公网：

1. 进入服务详情页 → **Settings** 标签
2. 拉到 **Networking / Public Networking** 区域
3. 点 **Generate Domain**
4. Railway 会给你一个类似 `chord-viewer-production-xxxx.up.railway.app` 的地址
5. 复制到浏览器打开，应该能看到你的和弦查看器

把这个网址发给任何人都能访问。

---

## 之后怎么更新代码？

只要往 GitHub 推新代码，Railway 会自动检测并重新部署：

```bash
cd C:\Users\wuzx3\eclipse-workspace\ChordViewer
git add .
git commit -m "改了什么"
git push
```

Railway 仪表盘会显示新的 Deployment，几分钟后自动上线。

---

## 注意事项（免费层限制）

- **每月 $5 免费额度**：Spring Boot 这种小应用 24 小时跑大概用 $3-5，刚好够用
- **不会休眠**：和 Render 不同，Railway 服务始终在线，访问无延迟
- **额度用完会暂停服务**（不会扣钱，因为没要求绑卡）：
  - 看用量：Dashboard 右上角点头像 → **Usage**
  - 用完后下个月 1 号自动重置
- **免费层没有自定义域名**：只能用 `*.up.railway.app`，但够分享了
- **数据库要单独算钱**：本项目没数据库所以不用管

---

## 排错常见问题

**问题 1**：构建失败 `Could not find or load main class`
- 原因：jar 文件名对不上
- 检查 `railway.json` 里的 `startCommand` 和 `pom.xml` 里的 `artifactId` + `version` 是否一致

**问题 2**：构建成功但访问 404 或打不开
- 原因 ① 端口绑定错误 → 检查 `application.properties` 里有 `server.port=${PORT:8080}`
- 原因 ② 没生成公网域名 → 回到上面「步骤 3」生成域名

**问题 3**：`git push` 报 `Authentication failed`
- 原因：GitHub 不再接受密码登录
- 解决：用浏览器登录方式，或者去 GitHub Settings → Developer settings → Personal access tokens 生成一个 token 当密码用

**问题 4**：Maven 构建报 Java 版本不对
- Railway 用 Nixpacks 通常会自动从 pom.xml 检测 Java 版本（17）
- 如果不对，在 Railway 服务的 **Variables** 标签里加一个变量：
  - Key: `NIXPACKS_JDK_VERSION`
  - Value: `17`

**问题 5**：日志看不到、Logs 是空的
- 进服务详情 → **Deployments** 标签 → 点最新的 Deployment → **View Logs**
- 或在 **Observability** 标签看实时日志
