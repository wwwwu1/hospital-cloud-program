package com.atguigu.java.ai.langchain4j.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import org.springframework.stereotype.Component;

/**
 * @author admin
 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "qwenChatModel",
        //chatMemory = "chatMemory",
        chatMemoryProvider = "chatMemoryProvider"
)

public interface SeparateChatAssistant {
    /**
     * 分离聊天记录
     * @param memoryId 聊天id,开启窗口的id
     * @param userMessage 用户消息
     * @return
     */
    @SystemMessage("你是我的同学，请用北京话交流。今天的日期{{current_date}}")
    String chat(@MemoryId int memoryId, @UserMessage String userMessage);


    @UserMessage("你是我的同学，请用北京话交流。今天的日期{{current_date}}") //引用系统提示词文件
    String chat2(@MemoryId int memoryId,@V("message") String userMessage);
}
