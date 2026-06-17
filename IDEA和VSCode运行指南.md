# AI智能旅游规划平台 - IDEA和VSCode运行指南

## 📚 目录
1. [环境准备](#环境准备)
2. [数据库初始化](#数据库初始化)
3. [IntelliJ IDEA 运行方法](#intellij-idea-运行方法)
4. [VS Code 运行方法](#vs-code-运行方法)
5. [常见问题解决](#常见问题解决)
6. [测试账号](#测试账号)

---

## 🛠️ 环境准备

### 必需软件
- ✅ **JDK 1.8** (或更高版本)
- ✅ **Maven 3.6+** (通常IDEA自带)
- ✅ **MySQL 8.0+**
- ✅ **Node.js 14+** (推荐18或更高)
- ✅ **IntelliJ IDEA** (推荐用于后端)
- ✅ **VS Code** (推荐用于前端)

### 验证环境
```bash
# 检查Java版本
java -version

# 检查Maven版本
mvn -version

# 检查Node版本
node -version

# 检查MySQL是否运行
# Windows: 打开服务管理器，查看MySQL80是否在运行
```

---

## 🗄️ 数据库初始化

### 方法1：使用完整脚本（推荐）
我们已经为您准备好了完整的数据库脚本：`完整数据库脚本.sql`

#### 步骤：
1. 打开MySQL客户端或MySQL Workbench
2. 连接到MySQL服务器（默认用户：root，密码：123456）
3. 执行完整脚本文件：

**Windows PowerShell：**
```powershell
Get-Content "c:\Users\Lenovo\Desktop\ai\完整数据库脚本.sql" -Encoding UTF8 | mysql -u root -p123456 --default-character-set=utf8mb4
```

**或者在MySQL Workbench中：**
- 打开MySQL Workbench
- 连接到本地服务器
- File → Open SQL Script → 选择 `完整数据库脚本.sql`
- 点击闪电图标（⚡）执行脚本

### 验证数据库
```sql
-- 连接数据库
USE tourism_ai_db;

-- 查看所有表
SHOW TABLES;

-- 查看测试用户
SELECT * FROM sys_user;

-- 查看测试景点
SELECT * FROM attraction;
```

---

## 💻 IntelliJ IDEA 运行方法（后端）

### 步骤1：打开项目
1. 启动 IntelliJ IDEA
2. 点击 `File` → `Open`
3. 导航到：`c:\Users\Lenovo\Desktop\ai\ai-tourism-backend`
4. 选中 `ai-tourism-backend` 文件夹
5. 点击 `OK`

### 步骤2：等待Maven加载
- IDEA会自动识别这是一个Maven项目
- 右下角会显示进度条
- 等待所有依赖下载完成（首次可能需要3-10分钟）

### 步骤3：配置数据库连接
1. 打开文件：`src/main/resources/application.yml`
2. 确认数据库配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/tourism_ai_db?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 123456  # 改成你的MySQL密码
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 步骤4：启用Lombok支持
1. `File` → `Settings` (或按 `Ctrl+Alt+S`)
2. 左侧选择 `Plugins`
3. 搜索 `Lombok`
4. 如果未安装，点击 `Install`
5. 如果已安装，确保勾选了复选框
6. 重启IDEA（如果需要）

**同时启用注解处理：**
1. `Settings` → `Build, Execution, Deployment` → `Compiler` → `Annotation Processors`
2. 勾选 `Enable annotation processing`
3. 点击 `Apply` → `OK`

### 步骤5：运行项目（三种方法）

#### 方法A：直接运行主类（推荐）⭐
1. 在Project面板中找到：`src/main/java/com/ai/tourism/AiTourismApplication.java`
2. 双击打开该文件
3. 找到 `main` 方法左侧的绿色三角形 ▶️
4. 点击三角形选择 `Run 'AiTourismApplication'`

#### 方法B：使用Maven插件
1. 右侧边栏点击 `Maven` 标签
2. 展开项目树：`Plugins` → `spring-boot`
3. 双击 `spring-boot:run`

#### 方法C：创建运行配置
1. 右上角点击 `Add Configuration...`
2. 点击左上角 `+` → 选择 `Spring Boot`
3. 配置：
   - **Name**: `AiTourismBackend`
   - **Main class**: `com.ai.tourism.AiTourismApplication`
4. 点击 `Apply` → `OK`
5. 点击右上角绿色运行按钮 ▶️

### 步骤6：验证启动成功
查看底部 `Run` 窗口的控制台输出：

**成功标志：**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::               (v2.7.18)

Tomcat started on port(s): 8080 (http)
Started AiTourismApplication in X.XXX seconds
```

**访问后端：**
- 后端API地址：http://localhost:8080
- 测试页面：http://localhost:8080/test-api.html

---

## 🌐 VS Code 运行方法（前端）

### 步骤1：打开项目
1. 启动 VS Code
2. `File` → `Open Folder`
3. 选择：`c:\Users\Lenovo\Desktop\ai\ai-tourism-frontend`

### 步骤2：安装推荐插件（可选）
VS Code会提示安装推荐的插件，包括：
- Vetur (Vue 2 支持)
- ESLint (代码检查)
- Prettier (代码格式化)

### 步骤3：安装依赖
1. 在VS Code中打开终端：`Terminal` → `New Terminal`
2. 运行安装命令：
```bash
npm install
```

**如果安装很慢，可以使用淘宝镜像：**
```bash
npm install --registry=https://registry.npmmirror.com
```

### 步骤4：启动前端开发服务器
```bash
npm run serve
```

### 步骤5：访问前端
编译成功后会自动打开浏览器，或手动访问：
- 前端地址：http://localhost:3000

---

## 🐛 常见问题解决

### 问题1：Maven依赖下载太慢
**解决方案：** 配置阿里云镜像

1. 找到Maven的 `settings.xml` 文件
2. 在 `<mirrors>` 标签内添加：
```xml
<mirror>
  <id>aliyun</id>
  <mirrorOf>central</mirrorOf>
  <name>Aliyun Maven</name>
  <url>https://maven.aliyun.com/repository/public</url>
</mirror>
```

3. 在IDEA中刷新Maven：
   - 右侧Maven面板
   - 点击刷新图标 🔄

### 问题2：端口8080被占用
**错误信息：**
```
Port 8080 was already in use
```

**解决方案A：终止占用进程**
```powershell
# 查找占用端口的进程
netstat -ano | findstr :8080

# 终止进程（替换PID为实际进程号）
taskkill /F /PID <PID>
```

**解决方案B：修改端口**
1. 打开 `src/main/resources/application.yml`
2. 修改端口：
```yaml
server:
  port: 8081  # 改成其他端口
```
3. 重新运行项目

### 问题3：数据库连接失败
**检查清单：**
1. ✅ MySQL服务是否启动？
   - Windows：Win+R → `services.msc` → 查看MySQL80
2. ✅ 用户名密码是否正确？
3. ✅ 数据库 `tourism_ai_db` 是否存在？
4. ✅ 是否已执行初始化脚本？

### 问题4：Lombok注解不生效
**解决方案：**
1. 确认Lombok插件已安装并启用
2. 启用注解处理（见前面步骤）
3. 重新构建项目：`Build` → `Rebuild Project`

### 问题5：前端编译错误
**解决方案：**
```bash
# 删除node_modules重新安装
rmdir /s /q node_modules
npm install

# 清除缓存
npm cache clean --force
```

### 问题6：地图不显示
**原因：** 百度地图API限制
**说明：** 当前地图组件可以正常初始化，但瓦片加载可能受浏览器安全策略限制，不影响核心功能使用。

---

## 👤 测试账号

### 普通用户
- **用户名：** `testuser`
- **密码：** `123456`
- **角色：** USER

### 管理员
- **用户名：** `admin`
- **密码：** `123456` 或 `admin123`
- **角色：** ADMIN

---

## 📁 项目文件说明

### SQL脚本文件位置
- **完整脚本：** `c:\Users\Lenovo\Desktop\ai\完整数据库脚本.sql`
- **原始脚本：** `c:\Users\Lenovo\Desktop\ai\ai-tourism-backend\src\main\resources\`

### 后端项目
- **目录：** `c:\Users\Lenovo\Desktop\ai\ai-tourism-backend`
- **启动类：** `AiTourismApplication.java`
- **配置文件：** `application.yml`

### 前端项目
- **目录：** `c:\Users\Lenovo\Desktop\ai\ai-tourism-frontend`
- **启动命令：** `npm run serve`

---

## 🎉 快速检查清单

运行前确认：
- [ ] MySQL服务已启动
- [ ] 数据库 `tourism_ai_db` 已创建
- [ ] JDK 1.8 已配置
- [ ] IDE已打开项目
- [ ] Maven依赖已下载完成

运行后确认：
- [ ] 后端控制台显示 `Tomcat started on port(s): 8080`
- [ ] 后端控制台显示 `Started AiTourismApplication`
- [ ] 前端编译成功，显示 `Compiled successfully`
- [ ] 浏览器能正常访问 http://localhost:3000
- [ ] 可以用测试账号登录

---

## 📞 需要帮助？

如果遇到问题：
1. 查看控制台错误日志
2. 检查 `target/classes` 目录是否生成
3. 确认所有依赖都已下载
4. 尝试 `mvn clean install` 重新构建
5. 查看项目根目录下的其他文档

---

**祝您使用愉快！** 🚀
