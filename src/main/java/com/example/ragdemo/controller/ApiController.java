package com.example.ragdemo.controller;

import com.example.ragdemo.dto.IngestRequest;
import com.example.ragdemo.service.IngestService;
import com.example.ragdemo.service.RagService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * API控制器类，提供文档摄入和问答功能的RESTful接口
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private final IngestService ingestService;
    private final RagService ragService;

    /**
     * 构造函数注入服务依赖
     *
     * @param ingestService 文档摄入服务
     * @param ragService    检索增强生成服务
     */
    public ApiController(IngestService ingestService, RagService ragService) {
        this.ingestService = ingestService;
        this.ragService = ragService;
    }

    /**
     * 接收文档摄入请求，将文本内容向量化并存储
     *
     * @param request 包含文档ID和文本内容的请求体
     * @return Mono<ResponseEntity<Void>> 响应结果
     */
    @PostMapping("/ingest")
    public Mono<ResponseEntity<Void>> ingest(@RequestBody IngestRequest request) {
        return ingestService.ingest(request.getId(), request.getText())
                .thenReturn(ResponseEntity.ok().<Void>build());
    }

    /**
     * 处理问答请求，根据问题检索相关文档并生成答案
     *
     * @param q    用户提出的问题
     * @param topK 返回最相似的文档数量，默认为3
     * @return Mono<String> 包含答案的字符串
     */
    @GetMapping("/qa")
    public Mono<String> qa(@RequestParam("q") String q,
                           @RequestParam(value = "topK", defaultValue = "3") int topK) {
        return ragService.answer(q, topK);
    }

    /**
     * 流式处理问答请求，实时返回生成的答案
     *
     * @param q    用户提出的问题
     * @param topK 返回最相似的文档数量，默认为3
     * @return Flux<String> 包含答案的字符串流
     */
    @GetMapping(value = "/qa/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> qaStream(@RequestParam("q") String q,
                                 @RequestParam(value = "topK", defaultValue = "3") int topK) {
        return ragService.streamAnswer(q, topK);
    }
}