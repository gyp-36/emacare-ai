# Service 层架构规范

## 规则

1. **每个 Service 实现类只实现对应的 Service 接口，不允许继承其他类**
2. **MinIOService 这类基础设施服务不需要创建 impl 实现类**，保持原有的具体类形式
3. Service 接口放在 `service/` 目录，实现类放在 `service/impl/` 目录

## 需要拆分的 Service

| 接口 | 实现类 | 需要 impl |
|------|--------|----------|
| UserService | UserServiceImpl | ✅ |
| EmotionService | EmotionServiceImpl | ✅ |
| ReportService | ReportServiceImpl | ✅ |
| MinIOService | - | ❌ |
| KnowledgeService | KnowledgeServiceImpl | ✅ |
