package com.atguigu.java.ai.langchain4j.config;

import com.atguigu.java.ai.langchain4j.store.MongoChatMemoryStore;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author admin
 */
@Configuration
public class SeparateChatAssistantConfig {
    //注入持久化对象
    @Autowired
    private MongoChatMemoryStore mongoChatMemoryStore;
    //类：静态内部类，成员内部类，局部内部类，匿名内部类
    //进行分割记忆的操作，开启新窗口
//    @Bean
//    public ChatMemoryProvider chatMemoryProvider(){
    //使用的匿名内部类来重写接口的操作,接口要重写方法来进行new
//        ChatMemoryProvider chatMemoryProvider = new ChatMemoryProvider(){
//            @Override
//            public ChatMemory get(Object memoryId) {
//                ChatMemory chatMemory = MessageWindowChatMemory.builder()
//                        .id(memoryId)
//                        .maxMessages(10)
//                        .build();
//                return chatMemory;
//            }
//        };
//        return chatMemoryProvider;
//}
    @Bean
    public ChatMemoryProvider chatMemoryProvider(){
        // Lambada表达式：  复制小括号  写死右箭头  落地大括号
        return (memoryId)-> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(10)//问和答 一共存储十条。
                .chatMemoryStore(mongoChatMemoryStore)//配置持久化对象
                .build();
    }
}
