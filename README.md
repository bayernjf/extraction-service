# extraction-service

基于 **LangChain4j** 的文档信息抽取服务。

- 技术栈：Java 21 · Mu Server 2.4.9 · LangChain4j 1.25.0 · mu-swagger + Swagger UI 5.36 · Maven
- 职责：上传文档（PDF / DOCX / 纯文本）→ 文本切分 → 分片抽取 → JSON Schema 校验 → 合并去重 → 输出结构化结果
- 状态：脚手架阶段（依赖已就位，入口类待写）

## 本地构建

```bash
export PATH="/Users/jiangfeng/000AAA-Java/apache-maven-3.9.8/bin:$PATH"
mvn compile
```

> 入口类写好后再补运行命令（`mvn exec:java` / `java -jar`）。