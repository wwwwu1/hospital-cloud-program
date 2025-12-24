package com.atguigu.java.ai.langchain4j.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import org.springframework.stereotype.Component;

/**
 * @author admin
 */
@Component
public class CalculatorTools {
    //求两个数的和
    @Tool(name = "加法",value = "返回两个参数相加之和")
    public int sum(
            @ToolMemoryId long memoryId, // LLM在调用函数时，需要将memoryId传递回来。
            @P(value="加数1", required = true) int a,
            @P(value="加数2", required = true) int b) {
        System.out.println("sum calling ..."+memoryId);
        return a + b;
    }

    //求平方根
    @Tool(name = "平方根",value = "返回指定参数的平方根")
    public double squareRoot(@ToolMemoryId long memoryId, // LLM在调用函数时，需要将memoryId传递回来
                             @P(value="参数", required = true) double a) {
        System.out.println("squareRoot calling ..."+memoryId);
        return Math.sqrt(a);
    }

}
