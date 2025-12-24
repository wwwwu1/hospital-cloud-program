package com.atguigu.yygh.task.service;

import com.atguigu.yygh.rabbit.RabbitService;
import com.atguigu.yygh.rabbit.constant.MqConst;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时任务模块，可以让其定时的发送短信操作
 */
@Component
@EnableScheduling
public class ScheduleTask {

    @Autowired
    RabbitService rabbitService;
    //@Scheduled(cron = "0 0 20 * * ?")
    //每隔10秒种进行发送短信的提醒操作
    @Scheduled(cron = "0/10 * * * * ?")
    public void task(){
        String dateString = new DateTime().plusDays(1).toString("yyyy-MM-dd");
        System.out.println("dateString  = " + dateString);
        //调用消息队列进行定时消息发送的操作，传入交换器和消息队列，以及所获取到的数据，传入给order
        // ，当订单下单完成后，会定时的发送提醒的信息，模块进行异步操作的发送短信的操作
        rabbitService.sendMessage(MqConst.EXCHANGE_DIRECT_TASK,MqConst.ROUTING_TASK_8,dateString);
    }
}
