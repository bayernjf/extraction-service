# extraction-service

基于 **LangChain4j** 的文档信息抽取服务。

- 技术栈：Java 21 · Spring Boot 3 · LangChain4j · Maven
- 职责：上传文档（PDF / DOCX / 纯文本）→ 文本切分 → 分片抽取 → JSON Schema 校验 → 合并去重 → 输出结构化结果
- 状态：脚手架阶段

## 本地运行

```bash
export PATH="/Users/jiangfeng/000AAA-Java/apache-maven-3.9.8/bin:$PATH"
mvn spring-boot:run
```
