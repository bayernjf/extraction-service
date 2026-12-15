# extraction-service

基于 **LangChain4j** 的文档信息抽取服务。

- 技术栈：Java 21 · Mu Server 2.4.9 · LangChain4j 1.25.0 · mu-swagger + Swagger UI 5.36 · Maven
- 职责：上传文档（PDF / DOCX / 纯文本）→ 文本切分 → 分片抽取 → JSON Schema 校验 → 合并去重 → 输出结构化结果
- 状态：**文本抽取已跑通**（`POST /api/extract` → LangChain4j AiService → OpenAI 兼容端点）；文档上传 / 切分 / 合并待做

## 本地运行

```bash
export PATH="/Users/jiangfeng/000AAA-Java/apache-maven-3.9.8/bin:$PATH"

# 至少配 API Key 才能用 /api/extract（不配也能启动，只是 /api/extract 返回 503）
export EXTRACTION_LLM_API_KEY="sk-..."                      # 必填
export EXTRACTION_LLM_BASE_URL="https://api.openai.com/v1"  # 可选，OpenAI 兼容端点（DeepSeek 等改这里）
export EXTRACTION_LLM_MODEL="gpt-4o-mini"                   # 可选
# export EXTRACTION_LLM_TIMEOUT_SECONDS=60                  # 可选，单次请求超时
# export PORT=8080                                          # 可选

mvn compile exec:java
```

启动后：

| 地址 | 说明 |
|---|---|
| http://localhost:8080/ | 302 跳转到 Swagger UI |
| http://localhost:8080/swagger-ui/ | Swagger UI 页面 |
| http://localhost:8080/openapi.json | OpenAPI 规范（JSON；`.yaml` 同路径） |
| `GET /api/health` | 健康检查 |
| `POST /api/echo` | JSON 回显（验证 Jackson 绑定） |
| `POST /api/extract` | 文本信息抽取：`{"text":"...","instruction":"可选"}` → 摘要 + 带原文证据的字段列表 |

### /api/extract 示例

```bash
curl -s -X POST http://localhost:8080/api/extract \\
  -H 'Content-Type: application/json' \\
  -d '{"text":"甲方：某某科技有限公司；乙方：张三；签署日期：2026年12月1日；合同金额：人民币 100,000 元。","instruction":"抽取合同双方、签署日期、金额"}'
```

返回 `result.summary`、`result.fields[]`（name / value / evidence）、`model`、`durationMs`。