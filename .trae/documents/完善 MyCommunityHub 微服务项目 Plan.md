## 目标
1. 提升安全性：移除敏感信息硬编码、统一鉴权与Token策略。
2. 提升工程化：统一依赖与版本、减少重复配置、规范返回与异常。
3. 提升稳定性：完善超时/重试/熔断、消息可靠性与幂等。
4. 提升可观测性：日志与链路追踪、关键指标暴露。

## 现状要点（基于代码扫描）
- 网关鉴权存在 JWT 密钥硬编码风险：[JwtAuthFilter.java](file:///d:/%E5%88%98%E7%95%85/springCloud/MyCommunityHub/Gateway/src/main/java/cn/lc/gateway/Jwt/JwtAuthFilter.java)
- 根聚合 POM 未声明 modules，子服务各自继承 Spring Boot Parent，版本治理分散：[pom.xml](file:///d:/%E5%88%98%E7%95%85/springCloud/MyCommunityHub/pom.xml)
- 各服务返回体存在多套 Result（common-library 与 User-Service 自己的 Result）：[Result.java](file:///d:/%E5%88%98%E7%95%85/springCloud/MyCommunityHub/common-library/src/main/java/cn/lc/commonlibrary/Result/Result.java)
- Controller 层依赖网关透传 userId header 的方式可行，但需要更严格的校验与约束示例：[PostController.java](file:///d:/%E5%88%98%E7%95%85/springCloud/MyCommunityHub/Post-Service/src/main/java/cn/lc/postservice/Controller/PostController.java)

## 计划（按优先级与落地顺序）

## 1) 依赖与构建治理（先做，收益最大）
1. 将根 [pom.xml](file:///d:/%E5%88%98%E7%95%85/springCloud/MyCommunityHub/pom.xml) 改造成真正的 Parent + 聚合工程：
   - 补齐 `<modules>`，纳入 Gateway、各业务服务、common-library。
   - 在根 POM 使用 `<dependencyManagement>` 统一 Spring Boot / Spring Cloud / Alibaba Nacos / jjwt / pagehelper 等版本。
2. 子模块 POM 统一改为继承根 POM（不再各自继承 spring-boot-starter-parent），移除重复版本号。
3. 统一编码与构建插件（maven-compiler、surefire/failsafe 等），确保 Java 17 一致。

## 2) 安全性：JWT 密钥与鉴权策略
1. 把 JWT secret 从硬编码迁移到配置（application.yml / Nacos），并支持环境变量覆盖。
2. 统一鉴权规则：
   - 把白名单从硬编码迁移到配置列表（便于扩展与审计）。
   - 对下游透传 header 进行规范：仅透传必要字段（userId/username），并约束格式与空值处理。
3. 登出黑名单策略完善：
   - Redis 黑名单 key 设置 TTL 与 token 剩余过期时间一致，避免永久增长。

## 3) 统一响应与全局异常处理（提升一致性与可维护性）
1. 在 common-library 内增强 Result：
   - 引入统一状态码枚举（SUCCESS/INVALID_PARAM/UNAUTHORIZED/FORBIDDEN/NOT_FOUND/INTERNAL_ERROR 等）。
   - 扩展 `Result.error(code, msg)` / `Result.fail(enum)` 等方法。
2. 各服务新增统一 `@RestControllerAdvice`：
   - 处理参数校验异常、业务异常、Feign/Rabbit 等常见异常。
   - 保证对外响应结构一致。
3. User-Service 中自定义 Result 逐步替换为 common-library 的 Result，避免“多套返回体”。

## 4) 可靠性：Feign、MQ、幂等与事务边界
1. Feign：配置超时、重试策略；为关键调用提供 fallback/fallbackFactory（优先给 Comment↔User、Post↔Comment）。
2. MQ：
   - 生产端启用 confirm/return（若已配置则补齐日志与失败处理）。
   - 消费端补充幂等：以 `eventId` 或 (业务主键+操作类型) 做去重；失败进入 DLQ 或重试上限。
3. Seata 使用边界：梳理哪些业务需要分布式事务，避免所有服务入口都加 `@GlobalTransactional` 带来额外成本（按具体用例保留）。

## 5) 可观测性：日志、追踪与指标
1. 统一日志格式：输出 traceId/spanId（若引入 tracing），并规范敏感字段脱敏。
2. 引入 Micrometer Tracing（Spring Boot 3 推荐）+ Zipkin/SkyWalking（二选一），实现跨服务链路定位。
3. 暴露 Actuator 指标与健康检查，网关/服务注册结合健康状态。

## 6) 测试与回归验证（每步改动都可验证）
1. 为 common-library 的 Result/异常处理写单测。
2. 为 Gateway 鉴权过滤器写基础测试（白名单、token 缺失/过期/伪造、header 透传）。
3. 针对 Post/Comment/Search 的核心链路做集成测试或最小可跑用例（发布帖子→MQ→ES 同步→搜索可查）。

## 交付物（你确认后我会实际改动并提交可运行结果）
- 统一后的父子 POM 与依赖版本治理
- JWT secret/白名单配置化与黑名单 TTL
- common-library 的统一 Result + 全局异常处理
- Feign 超时/降级与 MQ 幂等/失败策略（先覆盖关键路径）
- 基础单测/回归验证脚本（复用现有测试框架，不新增文档文件）

## 风险与控制
- POM 重构可能引发依赖冲突：我会逐模块编译并修复冲突，确保所有服务能通过构建。
- 统一 Result/异常处理会影响前端/调用方：我会保持字段兼容（code/message/data 不变），仅增强能力。

如果你确认这个 plan，我将按 1→6 的顺序开始落地改造，并在每个阶段完成后做构建/测试验证。