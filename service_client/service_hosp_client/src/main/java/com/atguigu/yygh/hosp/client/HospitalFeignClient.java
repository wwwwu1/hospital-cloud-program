package com.atguigu.yygh.hosp.client;

import com.atguigu.yygh.model.user.Patient;
import com.atguigu.yygh.vo.hosp.ScheduleOrderVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "service-hosp")
@Repository
public interface HospitalFeignClient {
    //根据排班的id获取医院，科室及排班的信息
    @GetMapping("/api/hosp/hospital/inner/getScheduleVoById/{scheduleId}")
    public ScheduleOrderVo getScheduleVoById(@PathVariable("scheduleId")String scheduleId);
}
