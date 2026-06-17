# 🚀 AI智能旅游规划平台 - 运行指南

## 📋 环境要求

- **JDK**: 1.8+
- **Node.js**: 14+ (推荐 18)
- **MySQL**: 8.0+
- **IDE**: IntelliJ IDEA / VSCode

---

## 🔧 快速启动（5分钟）

### 方式1: 使用批处理脚本（推荐）

#### Windows用户
```bash
# 1. 启动后端
双击 start-backend.bat

# 2. 启动前端  
双击 deploy.bat
```

#### 访问地址
- 前端: http://localhost:3000
- 后端API: http://localhost:8080

---

### 方式2: 手动启动

#### 步骤1: 初始化数据库

```bash
# 进入项目根目录
cd c:\Users\Lenovo\Desktop\ai

# 执行数据库初始化
Get-Content ai-tourism-backend\src\main\resources\init.sql -Encoding UTF8 | mysql -u root -p你的密码 --default-character-set=utf8mb4

# 创建管理员账号（可选）
Get-Content ai-tourism-backend\src\main\resources\create-admin.sql -Encoding UTF8 | mysql -u root -p你的密码 --default-character-set=utf8mb4
```

#### 步骤2: 启动后端（IDEA）

1. **打开项目**
   - 启动 IntelliJ IDEA
   - File → Open → 选择 `ai-tourism-backend` 文件夹

2. **等待依赖下载**
   - IDEA会自动下载Maven依赖
   - 右下角显示进度条

3. **配置数据库连接**
   - 打开 `src/main/resources/application.yml`
   - 修改数据库密码：
     ```yaml
     spring:
       datasource:
         password: 你的MySQL密码
     ```

4. **运行项目**
   - 找到 `AiTourismApplication.java`
   - 右键 → Run 'AiTourismApplication'
   - 或点击绿色运行按钮 ▶️

5. **验证启动**
   - 控制台显示: `Started AiTourismApplication in X seconds`
   - 访问: http://localhost:8080/api/health

#### 步骤3: 启动前端（VSCode）

1. **打开项目**
   - 启动 VSCode
   - File → Open Folder → 选择 `ai-tourism-frontend` 文件夹

2. **安装依赖**（首次运行）
   ```bash
   npm install
   ```

3. **启动开发服务器**
   ```bash
   npm run serve
   ```

4. **自动打开浏览器**
   - 编译成功后会自动打开浏览器
   - 或手动访问: http://localhost:3000

---

## 👤 测试账号

### 普通用户
- 用户名: `testuser`
- 密码: `123456`
- 角色: USER

### 管理员
- 用户名: `admin`
- 密码: `admin123`
- 角色: ADMIN

**注意**: 登录时记得选择对应的角色！

---

## 🎯 核心功能

### 普通用户
1. **AI对话** - 与AI助手对话，生成旅游行程
2. **数据看板** - 查看旅行数据统计图表
3. **我的行程** - 管理历史行程记录
4. **个人中心** - 查看个人信息和API配置

### 管理员
1. **管理控制台** - 查看系统统计数据
2. **用户管理** - 管理用户账号
3. **景点管理** - 管理旅游景点
4. **行程管理** - 审核用户行程
5. **系统设置** - 配置系统参数

---

## 🔑 API配置（可选）

如果需要使用自己的API Key：

1. 登录后进入**个人中心**
2. 找到**API配置**卡片
3. 点击**添加API**按钮
4. 填写API信息：
   - API名称（如：DEEPSEEK、OPENAI等）
   - API Key（从对应平台获取）
   - API Secret（可选）
   - API地址（可选）
5. 保存后自动生效

**支持的API类型**：
- AI对话：DeepSeek、OpenAI、Claude、通义千问等
- 地图服务：高德、百度、Google Maps、Mapbox等
- 天气服务：和风天气、OpenWeather等
- 其他：任意第三方API

---

## ⚙️ 常见问题

### Q1: 后端启动失败？
```bash
# 检查端口是否被占用
netstat -ano | findstr :8080

# 如果被占用，结束进程
taskkill /F /PID <进程ID>

# 或者修改端口
# 编辑 application.yml，修改 server.port
```

### Q2: 前端编译错误？
```bash
# 删除node_modules重新安装
rm -rf node_modules
npm install

# 清除缓存
npm cache clean --force
```

### Q3: 数据库连接失败？
```bash
# 检查MySQL是否运行
mysql -u root -p

# 检查数据库是否存在
SHOW DATABASES;

# 重新初始化数据库
# 执行步骤1的数据库初始化命令
```

### Q4: API请求404？
- 确保后端已启动（端口8080）
- 检查前端代理配置 `vue.config.js`
- 清除浏览器缓存后重试

### Q5: 页面空白？
- 检查浏览器控制台错误
- 确认前后端都在运行
- 刷新页面（Ctrl+F5）

---

## 📁 项目结构

```
ai/
├── ai-tourism-backend/      # 后端项目（Spring Boot）
│   ├── src/main/java/       # Java源代码
│   ├── src/main/resources/  # 配置文件
│   └── pom.xml              # Maven配置
│
├── ai-tourism-frontend/     # 前端项目（Vue 2）
│   ├── src/                 # Vue源代码
│   ├── public/              # 静态资源
│   └── package.json         # NPM配置
│
├── start-backend.bat        # 后端启动脚本
├── deploy.bat               # 前端启动脚本
└── README_RUN.md            # 本文件
```

---

## 🔗 相关链接

- **前端界面**: http://localhost:3000
- **后端API**: http://localhost:8080
- **API文档**: http://localhost:8080/swagger-ui.html（如果启用）

---

## 💡 提示

1. **首次运行**需要较长时间下载依赖，请耐心等待
2. **修改代码**后：
   - 后端：IDEA会自动重新编译（DevTools）
   - 前端：自动热重载，刷新浏览器即可
3. **停止服务**：
   - 后端：在IDEA中点击停止按钮 ⏹️
   - 前端：在终端按 `Ctrl+C`
4. **查看日志**：
   - 后端：IDEA控制台
   - 前端：VSCode终端 + 浏览器控制台（F12）

---

## 🎉 开始使用

现在您可以：
1. ✅ 注册新账号或登录测试账号
2. ✅ 体验AI对话生成行程
3. ✅ 查看数据看板统计
4. ✅ 管理个人行程
5. ✅ 配置自己的API Key

**祝您使用愉快！** 🚀
