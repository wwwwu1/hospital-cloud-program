package com.atguigu.java.ai.langchain4j.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * @author admin
 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        streamingChatModel = "qwenStreamingChatModel",//流式输出
        //聊天记忆拿取错误，导致报错。****
        chatMemoryProvider = "XiaoZhichatMemoryProvider",
        tools = "appointmentTools",//引用函数库+*+
//        contentRetriever ="contentRetrieverXiaozhi" //引入外部RAG知识库
        contentRetriever ="contentRetrieverXiaozhiPinecone" //引入外部知识库   RAG
)
public interface XiZhiChatAssistant {
    /**
     * 分离聊天记录
     * @param memoryId 聊天id,开启窗口的id
     * @param userMessage 用户消息
     * @return
     */
    @SystemMessage(fromResource = "my-prompt-template.txt")
    Flux<String> chat(@MemoryId Long memoryId, @UserMessage String userMessage);
}
