package com.atguigu.java.ai.langchain4j.bean;

import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 定义一个封装存储的java bean对象
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@Document("chat_messages")
public class ChatBean {
    //唯一标识，映射到 MongoDB 文档的 _id 字段
    @Id
    private ObjectId messageId;
    @NonNull
    private Integer memoryId;
    @NonNull//用于聊天隔离。表示不同聊天窗口
    private String content; //存储当前聊天记录列表的json字符串
}
