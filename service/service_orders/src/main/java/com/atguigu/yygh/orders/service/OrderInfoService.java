package com.atguigu.yygh.orders.service;

import com.atguigu.yygh.model.order.OrderInfo;
import com.atguigu.yygh.vo.order.OrderCountQueryVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 订单表 服务类
 */
public interface OrderInfoService extends IService<OrderInfo> {
    //提交预约的操作
    Long submitOrder(String scheduleId, Long patientId);
    //取消订单的操作
    boolean cancelOrder(Long orderId);

    //就诊提醒
    void patientTips(String dateString);
    //预约统计的操作
    Map<String, Object> getOrderCountMap(OrderCountQueryVo orderCountQueryVo);
}
