package com.atguigu.java.ai.langchain4j.config;

import com.sun.tools.javac.Main;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeEmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeServerlessIndexConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmbeddingStoreConfig {

    @Autowired
    EmbeddingModel embeddingModel;

    /**
     * 声明嵌入式存储(向量数据库)
     */
    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        int dimension = embeddingModel.dimension(); //维度

        PineconeEmbeddingStore embeddingStore = PineconeEmbeddingStore.builder()
                .apiKey(System.getenv("PINECONE_API_KEY"))
                .index("xiaozhi-index")
                .nameSpace("xiaozhi-namespace")
                .createIndex(
                        PineconeServerlessIndexConfig.builder()
                                .cloud("AWS")
                                .dimension(dimension)
                                .region("us-east-1")
                                .build()
                ).build();

        return embeddingStore;
    }
}
