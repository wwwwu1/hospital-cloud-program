package com.atguigu.java.ai.langchain4j.test;


import com.atguigu.java.ai.langchain4j.assistant.Assistant;
import com.atguigu.java.ai.langchain4j.assistant.MemoryChatAssistant;
import com.atguigu.java.ai.langchain4j.assistant.SeparateChatAssistant;
import com.atguigu.java.ai.langchain4j.assistant.XiZhiChatAssistant;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.WanxImageModel;
import dev.langchain4j.data.image.Image;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.service.AiServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;

@SpringBootTest
public  class LLMTest {

//*
//     * AI大语言模型  调用的初体验


    @Test
    public void testDemoLLM() throws Exception{
        //Langchain4j调用各种大模型，都需要3个参数： url,apiKey,modelName
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .baseUrl("http://langchain4j.dev/demo/openai/v1")
                .apiKey("demo")
                .modelName("gpt-4o-mini")
                .build();

        String answer = chatModel.chat("你好,你是谁");
        System.out.println("answer = " + answer);
    }

//    @Autowired
//    private OllamaChatModel ollamaChatModel;

    @Autowired
    private QwenChatModel qwenChatModel;
    @Autowired
    Assistant assistant; //使用aiservice的助理操作
    @Autowired
    MemoryChatAssistant memoryChatAssistant; //使用aiservice的助理操作，带有记忆处理的配置的助理
    @Autowired
    private SeparateChatAssistant separateChatAssistant; // 带有分窗口隔离的会话的ai窗口操作
    @Autowired
    private XiZhiChatAssistant xiZhiChatAssistant;
    //    @Test
//    public void testDemoLLM() throws Exception{
//        String answer = chatModel.chat("你好,你是谁");
//        System.out.println("answer = " + answer);
//    }
//
//
//    @Test
//    public void testOllama() {
//        //向模型提问
//        String answer = ollamaChatModel.chat("你好，你是谁");
//        //输出结果
//        System.out.println(answer);
//    }
    @Test
    public void testQwquestion() throws Exception {
        String answer = qwenChatModel.chat("你是谁");
        System.out.println("answer = " + answer);
    }

//*
//     * 测试文字生成图片的操作，通过调用通义万象的操作
//     *
//     * @throws Exception


    @Test
    public void testDashScopeWanx() throws Exception {
        String apiKey = System.getenv("QianWen_Key");
        WanxImageModel wanxImageModel = WanxImageModel.builder()
                .modelName("wanx2.1-t2i-plus")
                .apiKey(apiKey)
                .build();
        //拿到通义万象的会话模型，在其模型下输入你的提示词，进行生成图片, 传入prompt的提示词来操作生成
        Response<Image> response = wanxImageModel.generate("奇幻森林精灵：在一片弥漫着轻柔薄雾的\n" +
                "    古老森林深处，阳光透过茂密枝叶洒下金色光斑。一位身材娇小、长着透明薄翼的精灵少女站在一朵硕大的蘑菇上。她\n" +
                "    有着海藻般的绿色长发，发间点缀着蓝色的小花，皮肤泛着珍珠般的微光。身上穿着由翠绿树叶和白色藤蔓编织而成的\n" +
                "    连衣裙，手中捧着一颗散发着柔和光芒的水晶球，周围环绕着五彩斑斓的蝴蝶，脚下是铺满苔藓的地面，蘑菇和蕨类植\n" +
                "    物丛生，营造出神秘而梦幻的氛围。");
        //response响应的数据操作，响应的数据来拿到content，的图片的地址，在浏览器中下载i
        URI url = response.content().url();
        System.out.println("url = " + url);
    }

    //通过指定aiservice来指定一个助理，这个助理可以在其中配置你的聊天模型，以及聊天记忆，和聊天信息的持久化的操作
    //这些都是langchain4j的高级设置
    @Test
    public void testAiService() throws Exception {
        String chat = assistant.chat("你好，你是谁");
        System.out.println("chat = " + chat);
    }

/**
     * 测试ai大模型有没有记忆的操作
     *
     * @throws Exception
     */

    @Test
    public void testNoMemory() throws Exception {
        String answer1 = assistant.chat("我是小李子");
        System.out.println(answer1);
        String answer2 = assistant.chat("我是谁");
        System.out.println(answer2);
    }

/**
     * 采用简单的聊天记忆存储的操作
     * 这样写的代码比较冗余，不建议使用，使用ChatMemory来进行操作
     *
     * @throws Exception
     */

    @Test
    public void testMemory() throws Exception {
        //第一轮的通话
        UserMessage userMessage = UserMessage.userMessage("你好，我是小李子");
        //将获取到的usermessage的信息，传入到qw大模型中的聊天窗口中
        ChatResponse chatResponse = qwenChatModel.chat(userMessage);
        AiMessage aiMessage = chatResponse.aiMessage();
        //输出大语言模型的回复
        System.out.println("aiMessage.text() = " + aiMessage.text());
        UserMessage userMessage1 = UserMessage.userMessage("我是谁");
        //将之前的第一个项目的问题和答案放入到第2个聊天中
        ChatResponse chatResponse1 = qwenChatModel.chat(userMessage, aiMessage, userMessage1);
        System.out.println("chatResponse1 = " + chatResponse1);
    }

/*
*
     * 使用chatmemory来进行记忆操作
     *
     * @throws Exception

*/

    @Test
    public void testChatMemory() throws Exception {
        //设置记忆在window中能够记忆10条数据，10条=用户的问题+ai的回答
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);
        //创建aiservice的助理来进行操作
        Assistant assistant1 = AiServices.builder(Assistant.class)
                .chatModel(qwenChatModel)
                .chatMemory(chatMemory)
                .build();
        //调用service的接口
        String answer1 = assistant1.chat("我是小李子");
        System.out.println(answer1);
        String answer2 = assistant1.chat("我是谁");
        System.out.println(answer2);
        String chat = assistant1.chat("请把我的名字设置为英文");
        System.out.println("chat = " + chat);
    }

/*
*
     * 使用配置一个chatMemory的文件来进行操作，在配置一个aiservice的助理来进行操作

*/

    @Test
    public void testChatMemoryConfig() throws Exception {
        String answer1 = memoryChatAssistant.chat("我是小李子");
        System.out.println("answer1 = " + answer1);
        String answer2 = memoryChatAssistant.chat("我是谁");
        System.out.println("answer2 = " + answer2);
    }

    /*
     *
     * 使用隔离会话窗口的操作，来进行隔离记忆的操作
     *
     * @throws Exception
     */


    @Test
    public void testSepChatMemory() throws Exception {
        String answer1 = separateChatAssistant.chat(1, "我是小李子");
        System.out.println("answore = " + answer1);
        String answer2 = separateChatAssistant.chat(1, "我是谁");
        System.out.println("answore2 = " + answer2);
        String answer3 = separateChatAssistant.chat(2, "我是谁");
        System.out.println("answore3 = " + answer3);
    }

    @Test
    public void testDurable() throws Exception {
        String answer1 = separateChatAssistant.chat(3, "你好");
        String answer2 = separateChatAssistant.chat(4, "你好，我是李华");
        System.out.println("answer2 = " + answer2);
        String answer3 = separateChatAssistant.chat(4, "我是谁");
        System.out.println("answer3 = " + answer3);

    }

    @Test
    public void testSystemMessage() throws Exception {
        String answer5 = separateChatAssistant.chat(7, "我骨折了，并说明今天的日期");
        System.out.println("answer5 = " + answer5);
    }

    @Test
    public void testSystemMessage2() throws Exception {
        String answer5 = separateChatAssistant.chat(15, "求1+1等于几，以及8908009的平方根");
        System.out.println("answer5 = " + answer5);
    }

/**
     * 测试小智医疗的助理的操作
     * @throws
     */
    @Test
    public void testFunctionCalling() throws Exception{
        String answer = separateChatAssistant.chat2(20,"898980的平方根是多少");
        System.out.println("answer = " + answer);
    }
}
