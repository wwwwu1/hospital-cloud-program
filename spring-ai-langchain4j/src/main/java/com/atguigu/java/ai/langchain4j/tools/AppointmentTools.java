package com.atguigu.java.ai.langchain4j.tools;

import com.alibaba.fastjson2.JSONObject;
import com.atguigu.java.ai.langchain4j.bean.Appointment;
import com.atguigu.java.ai.langchain4j.service.AppointmentService;
import com.atguigu.java.ai.langchain4j.utils.HttpUtils;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.apache.http.HttpEntity;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import org.apache.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
/**
 * @author admin
 */
@Component
public class AppointmentTools {
    @Autowired
    AppointmentService appointmentService;

    @Tool(name = "预约挂号",value = "用户回答是否可预约，并让用户确认所有预约信息，用户确认后再进行预约。如果用户没有提供具体的医生姓名，请从\n" +
            "向量存储中找到一位医生。")
    public String bookAppointment(Appointment appointment) { //往appointment表保存数据
        Appointment appointmentDB = appointmentService.getOne(appointment);
        if(appointmentDB == null){ //空表示可以预约
            appointment.setId(null); //防止大模型出现幻觉，所以设置null
            boolean flag = appointmentService.save(appointment);
            if(flag){
                return "预约挂号成功";
            }else{
                return "预约挂号失败";
            }
        }
        return "您在相同的科室和时间已有预约"; //预约过了
    }
    //取消预约
    @Tool(name = "取消预约挂号",value = "根据参数，查询预约是否存在，如果存在则删除预约记录并返回取消预约成功，否则返回取消预约失败")
    public String cancelAppointment(Appointment appointment) {
        Appointment appointmentDB = appointmentService.getOne(appointment);
        if(appointmentDB!=null){
            boolean flag = appointmentService.removeById(appointmentDB.getId());
            if(flag){
                return "取消预约挂号成功";
            }else{
                return "取消预约挂号失败";
            }
        }
        return "您没有预约记录，请核对预约科室和时间";
    }

    //查询是否可以预约(是否有号源)
    @Tool(name = "查询是否可以预约",value = "根据科室名称，日期，时间和医生查询是否有号源，并返回给用户")
    public boolean querySchedule(
            @P(value = "科室名称",required = true) String departmentName,
            @P(value = "日期",required = true) String date,
            @P(value = "时间:上午或下午",required = true) String time,
            @P(value = "医生名称",required = false) String doctorName) {
        System.out.println("科室 = " + departmentName);
        System.out.println("预约日期 = " + date);
        System.out.println("预约时间 = " + time);
        System.out.println("医生名称 = " + doctorName);


        //TODO 维护医生的排班信息：

        //如果没有指定医生名字，则根据其他条件查询是否有可以预约的医生（有返回true，否则返回false）；

        //如果指定了医生名字，则判断医生是否有排班（没有排版返回false）

        //如果有排班，则判断医生排班时间段是否已约满（约满返回false，有空闲时间返回true）

        //远程调用平台医院微服务，查询排班信息，看是否有号源。
        //采用短信服务远程调用接口方式：  http://localhost:8201/api/hosp/hospital/selectSchedule     method="post"


        String host = "http://localhost:8201";
        String path = "/api/hosp/hospital/selectSchedule";
        String method = "POST";

        Map<String, String> headers = new HashMap<String, String>();

        Map<String, String> querys = new HashMap<String, String>();
        querys.put("name", departmentName);
        querys.put("date", date);
        querys.put("time", time);
        querys.put("doctorName", doctorName);

        Map<String, String> bodys = new HashMap<String, String>();


        try {
            /**
             * 重要提示如下:
             * HttpUtils请从
             * https://github.com/aliyun/api-gateway-demo-sign-java/blob/master/src/main/java/com/aliyun/api/gateway/demo/util/HttpUtils.java
             * 下载
             *
             * 相应的依赖请参照
             * https://github.com/aliyun/api-gateway-demo-sign-java/blob/master/pom.xml
             */
            HttpResponse response = HttpUtils.doPost(host, path, method, headers, querys, bodys);
            System.out.println(response.toString());
            //获取response的body
            System.out.println(EntityUtils.toString(response.getEntity()));
            HttpEntity entity = response.getEntity();
            String result = EntityUtils.toString(entity,"UTF-8");
            JSONObject jsonObject = JSONObject.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if(code == 200){
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
