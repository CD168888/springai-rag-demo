package com.example.ragdemo.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;

/**
 * 用于处理文档摄入的业务逻辑类
 * 提供将文本内容转换为向量并存储的功能
 */
@Service
public class IngestService {

    private final VectorStore vectorStore;

    /**
     * 构造函数注入向量存储服务
     *
     * @param vectorStore 向量存储服务实例
     */
    public IngestService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * 将指定的文本内容转换为文档并向量化存储
     *
     * @param id   文档唯一标识符
     * @param text 需要处理的文本内容
     * @return Mono<Void> 异步操作结果
     */
    public Mono<Void> ingest(String id, String text) {
        return Mono.fromRunnable(() -> {
            // 构建文档对象，设置ID、文本内容和元数据
            Document doc = Document.builder()
                    .id(id)
                    .text(text)
                    .metadata("source", "user-upload") // 标记文档来源为用户上传
                    .build();
            // 将文档添加到向量存储中
            vectorStore.add(List.of(doc));
        }).subscribeOn(Schedulers.boundedElastic()).then(); // 在弹性调度器上执行，避免阻塞主线程
    }
}