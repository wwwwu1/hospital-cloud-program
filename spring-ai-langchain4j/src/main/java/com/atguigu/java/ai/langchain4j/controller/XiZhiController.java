package com.atguigu.java.ai.langchain4j.controller;

import com.atguigu.java.ai.langchain4j.assistant.XiZhiChatAssistant;
import com.atguigu.java.ai.langchain4j.bean.ChatForm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * @author admin
 */
@RestController
@Tag(name = "小智考试测试",description = "进行一个小智考试管理平台的ai接入测试")
@RequestMapping("/xiaozhi")
public class XiZhiController {
    @Autowired
    private XiZhiChatAssistant xiZhiChatAssistant;
    @PostMapping("/chat")
    @Operation(summary = "聊天窗口")
    public Flux<String> xiaoZhiMessage(@RequestBody ChatForm chatForm){
        return xiZhiChatAssistant.chat(chatForm.getMemoryId(), chatForm.getMessage());
    }

}
