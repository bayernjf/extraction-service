# extraction-service

基于 **LangChain4j** 的文档信息抽取服务。

- 技术栈：Java 21 · Mu Server 2.4.9 · LangChain4j 1.25.0 · mu-swagger + Swagger UI 5.36 · Maven
- 职责：上传文档（PDF / DOCX / 纯文本）→ 文本切分 → 分片抽取 → JSON Schema 校验 → 合并去重 → 输出结构化结果
- 状态：脚手架阶段（服务可启动，带健康检查 / JSON 回显 / OpenAPI / Swagger UI；抽取能力待接入）

## 本地运行

```bash
export PATH="/Users/jiangfeng/000AAA-Java/apache-maven-3.9.8/bin:$PATH"
mvn compile exec:java          # 默认 8080；可用环境变量 PORT 覆盖，如 PORT=18080 mvn compile exec:java
```

启动后：

| 地址 | 说明 |
|---|---|
| http://localhost:8080/ | 302 跳转到 Swagger UI |
| http://localhost:8080/swagger-ui/ | Swagger UI 页面 |
| http://localhost:8080/openapi.json | OpenAPI 规范（JSON；`.yaml` 同路径） |
| `GET /api/health` | 健康检查 |
| `POST /api/echo` | JSON 回显（验证 Jackson 绑定） |