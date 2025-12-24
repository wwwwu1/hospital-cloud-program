package com.atguigu.java.ai.langchain4j.service;

import com.atguigu.java.ai.langchain4j.bean.Appointment;
import com.baomidou.mybatisplus.extension.service.IService;

public interface AppointmentService extends IService<Appointment> {

    /**
     * 查询预约。
     * 注意：预约不能重复。
     * @param appointment 查询条件
     * @return 查询预约实体对象
     */
    Appointment getOne(Appointment appointment);
}
