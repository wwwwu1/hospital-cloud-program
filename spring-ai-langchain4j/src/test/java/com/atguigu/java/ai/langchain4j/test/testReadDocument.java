package com.atguigu.java.ai.langchain4j.test;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.IngestionResult;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.FileSystems;
import java.nio.file.PathMatcher;
import java.util.List;

/**
 * @author admin
 */
@SpringBootTest
public class testReadDocument {
    @Test
    public void ReadDocument() throws Exception {
        //加载单给类配置文件的以.txt格式开启的操作
        Document document = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\测试.txt");
        System.out.println("document.text() = " + document.text());
        //加s，表示加载多个配置文档的操作,// 从一个目录中加载所有文档
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge", new TextDocumentParser());
        //获取所有文件的数量的操作
        System.out.println("documents.size() = " + documents.size());
    }

    @Test
    public void testFileSystem() throws Exception {
        //pathMatcher 相当于一个查询封装条件，想mybaits-plus中的queryWrapper操作一样
        PathMatcher pathMatcher = FileSystems.getDefault().getPathMatcher("glob:*.txt");
        PathMatcher pathMatcher2 = FileSystems.getDefault().getPathMatcher("glob:test[0-9].txt");
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge", pathMatcher, new TextDocumentParser());
        List<Document> documents2 = FileSystemDocumentLoader.loadDocuments("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge", pathMatcher2, new TextDocumentParser());

        documents.forEach(System.out::println);
        System.out.println("documents.size() = " + documents.size());
        System.out.println("documents2.size() = " + documents2.size());
    }

    @Test
    public void testLoadDoc() throws Exception {
        List<Document> documents = FileSystemDocumentLoader.loadDocumentsRecursively("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge");
        System.out.println("documents = " + documents.size());
    }

    /**
     * 测试加载pdf，并进行解析
     */
    @Test
    public void testPdf() throws Exception {
        //new TextDocumentParser()方法无法解析pdf格式的操作，需要修改解析器，使用new ApachePdfBoxDocumentParser()，进行解析
//         Document document = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\科室信息.pdf", new TextDocumentParser());
        Document document = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\科室信息.pdf", new ApachePdfBoxDocumentParser());
        System.out.println("document = " + document.text());
    }

    //进行测试基于内存存储的向量数据库的操作
    @Test
    public void testInMemoryEmbeddingStore() throws Exception {
        //1，获取文档操作
        Document document = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\医院信息.md");
        //2，获取向量数据库的操作
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore();
        //3.将文档分割，生成向量，并保存到向量数据库
        EmbeddingStoreIngestor.ingest(document,embeddingStore);
        System.out.println("embeddingStore = " + embeddingStore);
    }

    @Test
    public void testInMemoryEmbeddingStore2() throws Exception{
        //1 文档
        Document document = FileSystemDocumentLoader.loadDocument("F:\\dailyInformation\\张宇老师\\new_node\\day07_小智医疗\\资料\\knowledge\\医院信息.md");

        //2.向量数据库
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore(); //基于内存存储的向量数据库


        //3.将文档分割，生成向量，并保存到向量数据库
        EmbeddingStoreIngestor embeddingStoreIngestor = EmbeddingStoreIngestor.builder()
                .embeddingStore(embeddingStore)
                .documentSplitter(new DocumentByParagraphSplitter(300, 30))
                .build();

        IngestionResult ingestionResult = embeddingStoreIngestor.ingest(document);

        System.out.println("embeddingStore = " + embeddingStore);
    }
}
