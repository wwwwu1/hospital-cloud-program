package com.atguigu.java.ai.langchain4j.test;

import com.atguigu.java.ai.langchain4j.bean.Appointment;
import com.atguigu.java.ai.langchain4j.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AppointmentServiceTest {

    @Autowired
    private AppointmentService appointmentService;

    //查询预约
    @Test
    void testGetOne() {
        Appointment appointment = new Appointment();
        appointment.setUsername("张三");
        appointment.setIdCard("123456789012345678");
        appointment.setDepartment("内科");
        appointment.setDate("2025-04-14");
        appointment.setTime("上午");
        //appointment.setDoctorName("张医生"); //可选项
        System.out.println(" ===================================== ");
        Appointment appointmentDB = appointmentService.getOne(appointment);
        System.out.println(appointmentDB);
    }

    //预约
    @Test
    void testSave() {
        Appointment appointment = new Appointment();
        appointment.setUsername("李四");
        appointment.setIdCard("123456789012345675");
        appointment.setDepartment("精神科");
        appointment.setDate("2025-04-14");
        appointment.setTime("0");
        appointment.setDoctorName("张医生");
        appointmentService.save(appointment);
    }

    //取消预约
    @Test
    void testRemoveById() {
    	appointmentService.removeById(2L);
    }

}
