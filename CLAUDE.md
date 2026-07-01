# EmoCare AI 编码规范

> 本文档为项目级编码规范，由 Claude Code 自动遵循。
> 适用范围：本仓库（`EmoCare AI2/`）及其 `frontend/` submodule。

---

## 一、Service 层架构规范

1. **业务 Service 实现类只能 `implements` 对应的 Service 接口，不允许 `extends` 任何其他类**（含抽象类、基类）。
2. **接口放在 `service/` 目录，实现类放在 `service/impl/` 目录**。
3. **基础设施 / 工具组件类不拆分接口与实现**，保持原有的具体类形式（不需要建 `impl/`）。
4. Service 实现类命名统一为 `<接口名>Impl`，与接口一一对应。

---

## 二、命名规范

| 元素 | 规范 | 示例 |
|------|------|------|
| 类名 | UpperCamelCase | `EmotionServiceImpl` |
| 方法名 | lowerCamelCase | `analyzeText()` |
| 局部变量 | lowerCamelCase | `userId` |
| 常量 | UPPER_SNAKE_CASE | `MAX_RETRY_COUNT` |
| 包名 | 全小写 | `com.emocare.ai.controller` |
| Boolean 变量 | `is` / `has` / `can` 前缀 | `isDeleted`, `hasPermission` |
| Vue 组件 | PascalCase.vue | `EmotionInput.vue` |
| 枚举值 | UPPER_SNAKE_CASE | `RiskLevel.CRISIS` |

---

## 三、类与文件组织

1. **每个 Java 文件只定义一个公共类**。
2. **类注释** 须包含简要功能说明和架构位置（所在分层：controller / service / mapper / ...）。
3. **使用 Lombok** 减少样板代码（`@Data` / `@Slf4j` / `@RequiredArgsConstructor` 等）。
4. **业务枚举独立成文件**，放到 `enums/` 目录下，禁止把枚举写在某个 entity 内部类里。

---

## 四、Controller 层

1. 路径前缀统一为 `/api`，RESTful 风格（GET 查、POST 增、PUT 改、DELETE 删）。
2. Controller 负责参数校验与响应封装，不写业务逻辑。
3. 统一使用项目定义的 `Result<T>` 响应包装，禁止直接返回 `ResponseEntity`。
4. 错误抛出用业务异常（继承自业务异常基类），由全局异常处理器统一处理。

---

## 五、Mapper / 持久层

1. 使用 MyBatis-Plus，Mapper 接口放在 `mapper/` 目录。
2. 复杂查询（多表 JOIN / 动态条件）写在 `mapper/*.xml` 中，简单 CRUD 用 Wrapper。
3. 实体类使用 Lombok，逻辑删除字段统一为 `isDeleted`（MyBatis-Plus 已配置）。
4. 数据库表名统一 snake_case，复数形式：`user_notes`、`conversation_messages`。

---
