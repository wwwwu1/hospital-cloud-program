package com.atguigu.java.ai.langchain4j.config;

import com.atguigu.java.ai.langchain4j.store.MongoChatMemoryStore;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * @author admin
 */
@Configuration
public class XiaoZhiChatAssistantConfig {
    //注入持久化对象
    @Autowired
    private MongoChatMemoryStore mongoChatMemoryStore;
    @Bean
    public ChatMemoryProvider XiaoZhichatMemoryProvider(){
        // Lambada表达式：  复制小括号  写死右箭头  落地大括号
        return (memoryId)-> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(20)//问和答 一共存储十条。
                .chatMemoryStore(mongoChatMemoryStore)//配置持久化对象
                .build();
    }

     /*@Bean
    public ContentRetriever contentRetrieverXiaozhi(){
        //1.加载文档
        Document document1 = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\医院信息.md");
        Document document2 = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\科室信息.md");
        Document document3 = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\神经内科.md");

        //2.向量数据库

         InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

         //3.加载文档并默认分割器，将类加载从硬盘加载到的数据存储到向量数据库
        EmbeddingStoreIngestor.builder()
                .embeddingStore(embeddingStore)
                .build()
                .ingest(Arrays.asList(document1,document2,document3));

        //4.返回ContentRetriever对象
        return EmbeddingStoreContentRetriever.from(embeddingStore);
    }*/
     @Autowired
     EmbeddingStore embeddingStore;

    @Autowired
    EmbeddingModel embeddingModel;

    @Bean
    public ContentRetriever contentRetrieverXiaozhiPinecone(){
        return  EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(1)
                .minScore(0.8)
                .build();
    }
}
