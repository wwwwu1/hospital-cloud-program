package com.atguigu.java.ai.langchain4j.test;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

/**
 * @author admin
 */
@SpringBootTest
public class EmbeddingTest {
    //前提要配置好文件操作，要配置这个模块要指定的yml文件的模块api-key和模型的名字
    @Autowired
    EmbeddingModel embeddingModel; //    嵌入模型/向量模型   将自然语言转换为向量

    @Autowired
    EmbeddingStore<TextSegment> embeddingStore; //注入具体类型：PineconeEmbeddingStore

    //基于内存存储的向量数据
    @Test
    public void testEmbedding() throws Exception {
        Response<Embedding> response = embeddingModel.embed("你好");
        Embedding embedding = response.content();
        float[] vectors = embedding.vector();
        System.out.println("vectors.length = " + vectors.length); //默认维度：1024
        System.out.println("=======================================================");
        System.out.println("embedding.toString() = " + embedding.toString());
        System.out.println("response.toString() = " + response.toString());
    }

    //将数据存储到线上的向量数据库中的操作
    @Test
    public void testSaveEmbedding() throws Exception {
        TextSegment textSegment = TextSegment.from("我喜欢打羽毛球");
        Response<Embedding> response = embeddingModel.embed(textSegment);
        Embedding embedding = response.content();
        embeddingStore.add(embedding, textSegment);

        TextSegment textSegment2 = TextSegment.from("我喜欢写代码");
        Response<Embedding> response2 = embeddingModel.embed(textSegment2);
        Embedding embedding2 = response2.content();
        embeddingStore.add(embedding2, textSegment2);
    }

    //将对向量数据库的相似度查找进行操作的
    @Test
    public void testEmbeddingSearch() throws Exception {
        Embedding embedding = embeddingModel.embed(TextSegment.from("你喜欢的运动是什么")).content();

        EmbeddingSearchRequest embeddingSearchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(embedding)
                .maxResults(1) //获取数据的条数
                .minScore(0.8) //  0-1之间，值越大越精准
                .build();

        EmbeddingSearchResult<TextSegment> embeddingSearchResult = embeddingStore.search(embeddingSearchRequest);

        List<EmbeddingMatch<TextSegment>> embeddingMatchList = embeddingSearchResult.matches();
        for (EmbeddingMatch<TextSegment> embeddingMatch : embeddingMatchList) {
            System.out.println("score = " + embeddingMatch.score());

            System.out.println("embeddingMatch.embedded().text() = " + embeddingMatch.embedded().text());

            System.out.println("embeddingMatch.embedding().vector().length = " + embeddingMatch.embedding().vector().length);
        }
    }

    /**
     * 加载md文件到pinecone的向量数据库中
     *
     * @throws Exception
     */
    @Test
    public void uploadFileToPineCone() throws Exception {
        //1.加载文档
        Document document = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\医院信息.md");
        Document document1 = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\科室信息.md");
        Document document2 = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\神经内科.md");

        //3.加载文档并默认分割器，存储到向量数据库
        EmbeddingStoreIngestor.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .build()
                .ingest(Arrays.asList(document1, document2, document));
    }
}
