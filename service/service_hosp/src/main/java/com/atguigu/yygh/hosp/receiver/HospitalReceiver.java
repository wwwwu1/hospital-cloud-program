package com.atguigu.yygh.hosp.receiver;

import com.atguigu.yygh.hosp.service.ScheduleService;
import com.atguigu.yygh.model.hosp.Schedule;
import com.atguigu.yygh.rabbit.RabbitService;
import com.atguigu.yygh.rabbit.constant.MqConst;
import com.atguigu.yygh.vo.msm.MsmVo;
import com.atguigu.yygh.vo.order.OrderMqVo;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class HospitalReceiver {
    @Autowired
    ScheduleService scheduleService;

    @Autowired
    RabbitService rabbitService;
    //  预约 和 取消预约  共用一个队列，一个消费者
    //更新预约号源数量， -1
    @RabbitListener(
            bindings = @QueueBinding(value = @Queue(value = MqConst.QUEUE_ORDER, durable = "true"),
                    exchange = @Exchange(value = MqConst.EXCHANGE_DIRECT_ORDER),
                    key = {MqConst.ROUTING_ORDER}
            ))
    public void receiver(OrderMqVo orderMqVo, Message message, Channel channel) throws Exception{
        scheduleService.updateByScheduleId(orderMqVo);
        //channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);

        MsmVo msmVo = orderMqVo.getMsmVo();
        if(msmVo != null){
            rabbitService.sendMessage(MqConst.EXCHANGE_DIRECT_MSM,MqConst.ROUTING_MSM_ITEM,msmVo);
        }
    }

}
