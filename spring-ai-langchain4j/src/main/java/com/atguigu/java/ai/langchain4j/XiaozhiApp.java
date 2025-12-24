package com.atguigu.java.ai.langchain4j;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScans;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.atguigu.java.ai.langchain4j.tools",
        // 确保包含工具类所在的包
        "com.atguigu.java.ai.langchain4j"  // 根据实际情况调整
})
public class XiaozhiApp {
    public static void main(String[] args) {
    	SpringApplication.run(XiaozhiApp.class, args);
    }
}