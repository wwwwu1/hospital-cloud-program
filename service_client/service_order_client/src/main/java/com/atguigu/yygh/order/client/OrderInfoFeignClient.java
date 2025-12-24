package com.atguigu.yygh.order.client;

import com.atguigu.yygh.vo.order.OrderCountQueryVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "service-orders")
public interface OrderInfoFeignClient {
    //在使用·远程调用的时候要与远程调用的微服务的请求方式一直都为get请求
    @GetMapping("/api/order/orderInfo/inner/getOrderCountMap")
    public Map<String, Object> getOrderCountMap(@SpringQueryMap OrderCountQueryVo orderCountQueryVo);
}
