package com.atguigu.yygh.order.client.fallback;

import com.atguigu.yygh.common.exception.YyghException;
import com.atguigu.yygh.model.user.Patient;
import com.atguigu.yygh.order.client.OrderInfoFeignClient;
import com.atguigu.yygh.vo.order.OrderCountQueryVo;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class OrderInfoDegradeFeignClient implements OrderInfoFeignClient {
    //熔断类，当之前的业务宕机时，进行降级处理，降级到这个方法操作
    @Override
    public Map<String, Object> getOrderCountMap(OrderCountQueryVo orderCountQueryVo) {
        throw new YyghException(20001,"远程调用-获取统计数据失败");
    }

}
