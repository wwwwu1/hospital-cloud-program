package com.atguigu.java.ai.langchain4j.assistant;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import org.springframework.stereotype.Component;

/**
 * @author admin
 */

@AiService(
wiringMode = AiServiceWiringMode.EXPLICIT, //明确指定装配谁
chatModel ="qwenChatModel"
)

public interface Assistant {
    /**
     * 聊天    文生文
     * @param message 输入问题内容
     * @return 响应结果内容
     */
    String chat(String message);
}
