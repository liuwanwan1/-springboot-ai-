# AI 智能大数据医疗诊断平台

基于 Spring Boot 的企业级医疗诊断后端，覆盖患者管理、AI 辅助诊断、大数据运营分析、安全认证、审计留痕与 OpenAPI 文档。

> 本仓库对应 GitHub 项目：`liuwanwan1/-springboot-ai-`

## 技术栈

- Java 21
- Spring Boot 3.4
- Spring Security + JWT
- Spring Data JPA
- H2 开发数据库
- PostgreSQL 生产数据库适配
- Springdoc OpenAPI
- Maven

## 核心能力

- 认证安全：注册、登录、BCrypt 密码、JWT 无状态鉴权、角色模型。
- 医疗诊断：患者建档、诊断提交、AI 辅助预测、医生复核、诊断记录分页查询。
- AI 扩展：`AiDiagnosisProvider` 接口隔离模型实现，当前内置本地规则引擎与 mock provider。
- 大数据分析：诊断总览、风险分布、疾病趋势、症状趋势、AI 命中率。
- 运维治理：Actuator 健康检查、审计事件表、OpenAPI 文档、Docker/Compose。

## 项目结构

```text
src/main/java/com/aizhineng/medical
├── analytics   # 大数据分析、看板聚合、趋势与命中率统计
├── audit       # 审计事件与留痕服务
├── common      # 统一响应、分页、异常与审计基类
├── config      # OpenAPI 配置
├── diagnosis   # 患者、诊断、AI Provider、分析适配器
├── security    # JWT、安全过滤器、登录注册服务
└── user        # 用户实体、角色与账号仓储
```

## 本地启动

```bash
mvn spring-boot:run
```

启动后访问：

- API 基础路径：http://localhost:8080/api
- Swagger UI：http://localhost:8080/swagger-ui/index.html
- H2 Console：http://localhost:8080/h2-console
- 健康检查：http://localhost:8080/actuator/health

## 接口主流程

1. `POST /api/auth/register` 注册并获取 JWT。
2. 使用 `Authorization: Bearer <token>` 调用受保护接口。
3. `POST /api/patients` 创建患者档案。
4. `POST /api/diagnoses` 提交症状和检查指标，触发 AI 辅助诊断。
5. `POST /api/diagnoses/{id}/review` 医生复核诊断结果。
6. `GET /api/analytics/dashboard` 查看诊断总览和运营分析。

## 测试与打包

```bash
mvn clean test
mvn clean package
```

## Docker 运行

```bash
mvn clean package
docker compose up --build
```

生产环境建议复制 `.env.example` 后替换数据库密码和 `JWT_SECRET`。

## API 示例

见 [docs/API_EXAMPLES.md](docs/API_EXAMPLES.md)。

## 验证状态

当前版本已通过：

```bash
mvn clean test
```

测试覆盖认证、JWT、患者建档、AI 诊断规则、诊断复核、分析看板和 Spring Security 端到端流程。

## 医疗合规提示

本项目提供工程平台和 AI 辅助诊断能力的技术样板，不能直接替代执业医师判断。生产使用前需要接入院内质控、脱敏、等保/隐私合规、模型验证、人工复核和医疗器械软件相关审查流程。
