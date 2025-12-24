package com.atguigu.java.ai.langchain4j.test;

import com.atguigu.java.ai.langchain4j.bean.ChatBean;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.QwenStreamingChatModel;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * @author admin
 */
@SpringBootTest
public class MongoCrudTest {
    @Autowired
    QwenStreamingChatModel qwenStreamingChatModel;
    @Autowired
    private MongoTemplate mongoTemplate;


    @Test
    public void testINSERT() throws Exception {
        ChatBean chatBean = new ChatBean();
        chatBean.setContent("聊天记录2");
        chatBean.setMemoryId(2);
        mongoTemplate.insert(chatBean);
    }

    //进行数据id的查询

}
