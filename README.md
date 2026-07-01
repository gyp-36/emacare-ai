# EmoCare AI

> AI Agent 心理情绪识别与健康疏导系统
>
> 最后更新：2026-07-01

本仓库为 EmoCare AI 项目的后端主仓库，前端代码已抽离为独立 submodule（`frontend/`），通过 git submodule 引入。

---

## 一、项目说明

### 1.1 项目定位

EmoCare AI 是一个面向 C 端的心理健康 AI 助手，提供多模态情绪识别、对话式疏导、会话小结、报告生成、用户笔记 AI 分析等能力。

### 1.2 技术栈

**后端（`src/`）**

- Spring Boot 3.5.6（Java 17）
- MyBatis-Plus 3.5.15（PostgreSQL 驱动）
- Spring AI 1.1.2（OpenAI 兼容接口，当前对接 DeepSeek）
- 阿里云 DashScope SDK 2.17.0
- Spring Security + JWT（jjwt 0.12.5）+ Sa-Token 1.44.0
- Redis
- MinIO 8.5.9（对象存储，用于图片/语音附件）
- WebFlux（HTTP Client，用于调用 AI 服务）
- Lombok 1.18.46

**前端（`frontend/` submodule）**

- Vue 3 + Vite 5
- Pinia（状态管理）、Vue Router 4
- Element Plus、ECharts、Axios、marked

### 1.3 仓库结构

```
EmoCare AI2/
├── src/                                # Spring Boot 后端
│   ├── main/java/com/emocare/ai/
│   │   ├── adapter/                    # 外部能力适配
│   │   ├── chain/                      # 责任链：情绪识别多模态处理器
│   │   ├── config/                     # 配置类（Redis/MinIO/Sa-Token/AI/...）
│   │   ├── constant/                   # 常量（RedisKeys）
│   │   ├── controller/                 # REST 控制器
│   │   ├── dto/  entity/  enums/  exception/  handler/
│   │   ├── factory/                    # 工厂
│   │   ├── mapper/                     # MyBatis-Plus Mapper
│   │   ├── prompt/                     # Prompt 模板提供器
│   │   ├── security/                   # Spring Security + JWT
│   │   ├── service/                    # Service 接口 + 实现
│   │   │   ├── impl/                   # Service 实现类（除 MinIOService 外）
│   │   │   ├── MinIOService.java       # 基础设施服务，保持具体类形式
│   │   │   └── ...其他接口/实现
│   │   ├── strategy/                   # 策略模式
│   │   ├── task/                       # 定时任务
│   │   └── template/                   # 模板方法（ComfortGenerator）
│   └── main/resources/
│       ├── application.yml             # 主配置
│       ├── prompt/  role-style/
│       └── sql/init.sql                # 数据库初始化脚本
├── frontend/                           # 前端 git submodule
├── pom.xml
└── CLAUDE.md                           # 项目内部规范（Service 层架构等）
```

### 1.4 核心模块


| 模块                 | 职责                                                                                                                                          |
| -------------------- | --------------------------------------------------------------------------------------------------------------------------------------------- |
| `controller/`        | REST 接口：User / Emotion / Conversation / Report / Note                                                                                      |
| `service/`           | 业务层，按 CLAUDE.md 规范划分为接口 +`impl/` 实现                                                                                             |
| `chain/`             | 情绪识别责任链：`EmotionHandler` 抽象 + `TextHandler`/`VoiceHandler`/`FaceHandler`/`RiskLevelHandler`                                         |
| `template/`          | 模板方法：`ComfortGenerator` 抽象骨架 + `TextComfortGenerator` 实现                                                                           |
| `prompt/`            | Prompt 模板提供器：`PromptTemplateProvider` / `RoleStyleProvider` / `NotePromptProvider`                                                      |
| `task/`              | 定时任务：`SessionTimeoutTask` / `DailySessionSummaryTask` / `ReportGenerateTask`                                                             |
| `security/`          | Spring Security + JWT                                                                                                                         |
| `entity/`            | 主要实体：`User` / `Conversation` / `ConversationMessage` / `MessageAttachment` / `EmotionRecord` / `Report` / `ComfortTemplate` / `UserNote` |
| `constant/` `enums/` | 常量与枚举：ErrorCode、ComfortType、RiskLevel、Gender、FileType、InputType、ReportType                                                        |

## 二、安装启动

### 2.1 环境要求


| 依赖       | 版本              |
| ---------- | ----------------- |
| JDK        | 17                |
| Maven      | 3.9+              |
| PostgreSQL | 14+               |
| Redis      | 6+                |
| MinIO      | 最新稳定版        |
| Node.js    | 18+（前端开发时） |

### 2.2 后端启动

#### 1. 准备中间件

启动 PostgreSQL、Redis、MinIO，并创建数据库 `emocare`：

```sql
CREATE DATABASE emocare;
```

#### 2. 初始化数据库

```bash
psql -U <user> -d emocare -f src/main/resources/sql/init.sql
```

#### 3. 配置 `application.yml`

编辑 `src/main/resources/application.yml`，把所有带 `#` 注释的占位字段都替换为本机实际值：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/emocare
    username: <your_pg_user>          # 数据库用户名
    password: <your_pg_password>      # 数据库密码
  ai:
    openai:
      api-key: <your_deepseek_key>     # deepseek 密钥
      base-url: https://api.deepseek.com
      chat:
        options:
          model: deepseek-v4-flash

ai:
  deepseek:
    api-key: <your_deepseek_key>       # deepseek 密钥
    model: deepseek-v4-flash
    match-threshold: 0.75
  dashscope:
    api-key: <your_dashscope_key>      # 阿里云百炼密钥
    model: qwen3-vl-flash
    voice-model: qwen3-asr-flash

jwt:
  secret: <your_jwt_secret>            # jwt 密钥

minio:
  endpoint: http://localhost:9000
  access-key: <your_minio_access_key> # minio 访问密钥
  secret-key: <your_minio_secret_key> # minio 私有密钥
  bucket: emocare
  secure: false
```

需要替换的字段汇总（按 `application.yml` 中 `#`）


| 字段                         | 说明                              | 来源                                                                              |
| ---------------------------- | --------------------------------- | --------------------------------------------------------------------------------- |
| `spring.datasource.username` | 数据库用户名                      | 本机/服务器 PostgreSQL 自建账号                                                   |
| `spring.datasource.password` | 数据库密码                        | 同上                                                                              |
| `spring.ai.openai.api-key`   | DeepSeek 密钥                     | [DeepSeek 开放平台](https://platform.deepseek.com/) → 「API Keys」创建           |
| `ai.deepseek.api-key`        | DeepSeek 密钥（与上一项保持一致） | 同上                                                                              |
| `ai.dashscope.api-key`       | 阿里云百炼密钥                    | [阿里云百炼控制台](https://dashscope.console.aliyun.com/) → 「API-Key 管理」创建 |
| `jwt.secret`                 | JWT 密钥                          | 终端输入`openssl rand -base64 32` 本地生成                                        |
| `minio.access-key`           | MinIO 访问密钥                    | 登录控制台创建                                                                    |
| `minio.secret-key`           | MinIO 私有密钥                    | 同上                                                                              |

其余保持默认值即可。

#### 4. 编译运行

```bash
# 编译
mvn clean package -DskipTests

# 启动（开发模式）
mvn spring-boot:run

# 或直接运行 jar
java -jar target/emocare-ai-1.0.0.jar
```

服务默认监听 `http://localhost:8080`。

### 2.3 前端启动

`frontend/` 是 git submodule，初次拉取需同步：

```bash
git submodule update --init --recursive
cd frontend
npm install
npm run dev        # 开发模式（默认 http://localhost:5173）
npm run build      # 生产构建
```

### 2.4 健康检查

```bash
curl http://localhost:8080/actuator/health
```
