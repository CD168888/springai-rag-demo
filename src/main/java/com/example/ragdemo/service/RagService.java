package com.example.ragdemo.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG服务类，提供基于检索增强生成的答案生成功能
 */
@Service
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient.Builder chatClientBuilder;

    /**
     * 构造函数
     *
     * @param vectorStore       向量存储实例，用于相似性搜索
     * @param chatClientBuilder 聊天客户端构建器，用于构建AI聊天客户端
     */
    public RagService(VectorStore vectorStore, ChatClient.Builder chatClientBuilder) {
        this.vectorStore = vectorStore;
        this.chatClientBuilder = chatClientBuilder;
    }

    /**
     * 根据问题生成答案
     *
     * @param question 用户提出的问题
     * @param topK     返回最相似的文档数量
     * @return 包含答案的Mono字符串
     */
    public Mono<String> answer(String question, int topK) {
        return Mono.fromCallable(() -> {
            // 构建搜索请求
            SearchRequest req = SearchRequest.builder()
                    .query(question)
                    .topK(topK)
                    .build();

            // 执行相似性搜索
            List<Document> docs = vectorStore.similaritySearch(req);

            // 构建上下文字符串
            String context = docs.stream()
                    .map(d -> "【来源=" + d.getMetadata().getOrDefault("source", "未知") + "】\n" + d.getText())
                    .collect(Collectors.joining("\n\n---\n\n"));

            // 构建聊天客户端
            ChatClient chatClient = chatClientBuilder.build();
            
            // 设置系统提示和用户提示
            String system = "你是一个有用的助手。请使用提供的上下文来回答用户的问题。" +
                    "如果答案不在上下文中，请回答“我不知道”。";
            String user = "上下文：\n" + context + "\n\n问题：" + question;

            // 调用AI模型生成答案
            return chatClient.prompt()
                    .system(system)
                    .user(user)
                    .call()
                    .content();
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * 流式返回答案
     *
     * @param question 用户提出的问题
     * @param topK     返回最相似的文档数量
     * @return 包含答案的Flux字符串流
     */
    public Flux<String> streamAnswer(String question, int topK) {
        return Mono.fromCallable(() -> {
            // 构建搜索请求
            SearchRequest req = SearchRequest.builder()
                    .query(question)
                    .topK(topK)
                    .build();
            // 执行相似性搜索
            return vectorStore.similaritySearch(req);
        }).subscribeOn(Schedulers.boundedElastic())
          .flatMapMany(docs -> {
              // 构建上下文字符串
              String context = docs.stream()
                      .map(d -> "【来源=" + d.getMetadata().getOrDefault("source", "未知") + "】\n" + d.getText())
                      .collect(Collectors.joining("\n\n---\n\n"));

              // 构建聊天客户端
              ChatClient chatClient = chatClientBuilder.build();

              // 设置系统提示和用户提示
              String system = "你是一个有用的助手。请使用提供的上下文来回答用户的问题。" +
                      "如果答案不在上下文中，请回答“我不知道”。";
              String user = "上下文：\n" + context + "\n\n问题：" + question;

              // 流式调用AI模型生成答案
              return chatClient.prompt()
                      .system(system)
                      .user(user)
                      .stream()
                      .content();
          });
    }
}