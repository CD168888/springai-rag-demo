完整的 **Spring Boot 3 + Spring AI + WebFlux + Qdrant RAG Demo** 最小工程

解压后即可运行：

```
docker-compose up -d   # 启动 Qdrant
mvn spring-boot:run    # 启动 Spring Boot 应用
```

需要设置环境变量：

```
export OPENAI_API_KEY=your_openai_api_key
```

然后调用接口：

- **文档入库**：`POST http://localhost:8080/api/ingest`

  ```
  { "id": "doc1", "text": "Spring AI is a new project for AI integrations." }
  ```

- **问答**：`GET http://localhost:8080/api/qa?q=What is Spring AI?`

- **流式问答 (SSE)**：`GET http://localhost:8080/api/qa/stream?q=What is Spring AI?`