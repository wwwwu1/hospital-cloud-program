package com.atguigu.yygh.orders.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.yygh.common.exception.YyghException;
import com.atguigu.yygh.common.result.ResultCodeEnum;
import com.atguigu.yygh.enums.OrderStatusEnum;
import com.atguigu.yygh.hosp.client.HospitalFeignClient;
import com.atguigu.yygh.model.order.OrderInfo;
import com.atguigu.yygh.model.user.Patient;
import com.atguigu.yygh.orders.mapper.OrderInfoMapper;
import com.atguigu.yygh.orders.service.OrderInfoService;
import com.atguigu.yygh.orders.utils.HttpRequestHelper;
import com.atguigu.yygh.rabbit.RabbitService;
import com.atguigu.yygh.rabbit.constant.MqConst;
import com.atguigu.yygh.user.client.PatientFeignClient;
import com.atguigu.yygh.vo.hosp.ScheduleOrderVo;
import com.atguigu.yygh.vo.msm.MsmVo;
import com.atguigu.yygh.vo.order.OrderCountQueryVo;
import com.atguigu.yygh.vo.order.OrderCountVo;
import com.atguigu.yygh.vo.order.OrderMqVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 订单表 服务实现类
 */
@Service
public class OrderInfoServiceImpl extends ServiceImpl<OrderInfoMapper, OrderInfo> implements OrderInfoService {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Autowired
    private HospitalFeignClient hospitalFeignClient;
    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    /**
     * 进行预约统计的操作，用map进行封装数据的横纵坐标
     * @param orderCountQueryVo
     * @return
     */
    @Override
    public Map<String, Object> getOrderCountMap(OrderCountQueryVo orderCountQueryVo) {
        List<OrderCountVo> orderCountVoList = orderInfoMapper.getOrderCountMap(orderCountQueryVo);
        List<String> reserveDateList = orderCountVoList.stream().map(OrderCountVo::getReserveDate).toList();
        List<Integer> countList =orderCountVoList.stream().map(OrderCountVo::getCount).toList();

        Map<String, Object> map = new HashMap<>();
        map.put("dateList", reserveDateList);
        map.put("countList", countList);
        return map;
    }

    /**
     * 进行订单完成，定时提醒的操作
     *
     * @param dateString
     */
    @Override
    public void patientTips(String dateString) {
        //查询预约时间
        LambdaQueryWrapper<OrderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderInfo::getReserveDate, dateString);
        //预约的状态不能为-1，取消预约的操作
        queryWrapper.ne(OrderInfo::getOrderStatus, -1);
        List<OrderInfo> orderInfos = orderInfoMapper.selectList(queryWrapper);
        if (!CollectionUtils.isEmpty(orderInfos)) {
            //如果订单信息不为空，则进行发送短信的操作
            for (OrderInfo orderInfo : orderInfos) {
                String patientPhone = orderInfo.getPatientPhone();
                MsmVo msmVo = new MsmVo();
                msmVo.setPhone(patientPhone);
                msmVo.setTemplateCode("");
                //msmVo.setParam(map);
                rabbitService.sendMessage(MqConst.EXCHANGE_DIRECT_MSM, MqConst.ROUTING_MSM_ITEM, msmVo);
            }
        }
    }

    /**
     * 进行取消预约的操作
     *
     * @param orderId
     * @return
     */
    @Override
    public boolean cancelOrder(Long orderId) {
        //1，进行校验，取消预约的时间是否大于预约的时间
        OrderInfo orderInfo = orderInfoMapper.selectById(orderId);
        //判断现在取消预约的时间是否在预约时间之前
        if (new DateTime(orderInfo.getReserveDate()).isBeforeNow()) {
            throw new YyghException(ResultCodeEnum.CANCEL_ORDER_NO.getCode(), ResultCodeEnum.CANCEL_ORDER_NO.getMessage());
        }
        //2.调用第三方协和医院系统
        //2.1将封装后的参数传递给第3方系统的医院管理
        Map map = new HashMap();
        map.put("hoscode", orderInfo.getHoscode());
        map.put("hosRecordId", orderInfo.getHosRecordId());
        map.put("timestamp", HttpRequestHelper.getTimestamp());
        map.put("sign", "");
        JSONObject hospResult = HttpRequestHelper.sendRequest(map, "http://localhost:9998/order/updateCancelStatus");

        if (hospResult.getInteger("code") == 200) {
            //3.修改订单状态
            orderInfo.setOrderStatus(OrderStatusEnum.CANCLE.getStatus());
            //对其订单状态的修改完毕后，传入到数据库中
            this.updateById(orderInfo);
            //4.修改号源 +1       MQ  异步
            //5.发送取消预约短信    MQ  异步
            OrderMqVo orderMqVo = new OrderMqVo();
            orderMqVo.setScheduleId(orderInfo.getScheduleId());
            MsmVo msmVo = new MsmVo();
            msmVo.setPhone(orderInfo.getPatientPhone());
            msmVo.setTemplateCode("");
            Map paramMap = new HashMap();
            String reserveDate =
                    new DateTime(orderInfo.getReserveDate()).toString("yyyy-MM-dd")
                            + (orderInfo.getReserveTime() == 0 ? "上午" : "下午");

            paramMap.put("title", orderInfo.getHosname() + "|" + orderInfo.getDepname() + "|" + orderInfo.getTitle());
            paramMap.put("amount", orderInfo.getAmount());
            paramMap.put("reserveDate", reserveDate);
            paramMap.put("name", orderInfo.getPatientName());
            paramMap.put("quitTime", new DateTime(orderInfo.getQuitTime()).toString("yyyy-MM-dd HH:mm"));
            msmVo.setParam(paramMap);
            orderMqVo.setMsmVo(msmVo);
            //mq队列共用： 预约mq消息   取消预约mq消息
            rabbitService.sendMessage(MqConst.EXCHANGE_DIRECT_ORDER, MqConst.ROUTING_ORDER, orderMqVo);
            return true;
        } else {
            throw new YyghException(ResultCodeEnum.CANCEL_ORDER_NO.getCode(), ResultCodeEnum.CANCEL_ORDER_NO.getMessage());

        }
    }

    /**
     * 进行提交预约订单的操作
     * @param scheduleId
     * @param patientId
     * @return
     */
    @Override
    public Long submitOrder(String scheduleId, Long patientId) {
        //1，根据调取openfeign进行微服务内部的远程调用操作来获取该排班id下的信息
        ScheduleOrderVo scheduleOrderVo = hospitalFeignClient.getScheduleVoById(scheduleId);
        //2,根据id来获取病人信息
        Patient patient = patientFeignClient.getPatientById(patientId);
        //3 平台里面 ==> 调用医院订单确认接口，
        //3.1 封装对第三方服务发送的请求参数  Map
        HashMap<String, Object> paramMap = new HashMap<>();
        //将获取到的数据封装到map容器中进行传参
        paramMap.put("hoscode", scheduleOrderVo.getHoscode());
        paramMap.put("depcode", scheduleOrderVo.getDepcode());
        paramMap.put("hosScheduleId", scheduleOrderVo.getHosScheduleId());
        paramMap.put("reserveDate", new DateTime(scheduleOrderVo.getReserveDate()).toString("yyyy-MM-dd"));
        paramMap.put("reserveTime", scheduleOrderVo.getReserveTime());
        paramMap.put("amount", scheduleOrderVo.getAmount()); //挂号费用
        paramMap.put("name", patient.getName());
        paramMap.put("certificatesType", patient.getCertificatesType());
        paramMap.put("certificatesNo", patient.getCertificatesNo());
        paramMap.put("sex", patient.getSex());
        paramMap.put("birthdate", patient.getBirthdate());
        paramMap.put("phone", patient.getPhone());
        paramMap.put("isMarry", patient.getIsMarry());
        paramMap.put("provinceCode", patient.getProvinceCode());
        paramMap.put("cityCode", patient.getCityCode());
        paramMap.put("districtCode", patient.getDistrictCode());
        paramMap.put("address", patient.getAddress());
        //联系人
        paramMap.put("contactsName", patient.getContactsName());
        paramMap.put("contactsCertificatesType", patient.getContactsCertificatesType());
        paramMap.put("timestamp", HttpRequestHelper.getTimestamp());
        paramMap.put("contactsCertificatesNo", patient.getContactsCertificatesNo());
        //调用第三方服务获取，医院内部服务的信息，HttpRequestHelper.sendRequest进行第三方调用
        JSONObject result = HttpRequestHelper.sendRequest(paramMap, "http://localhost:9998/order/submitOrder");
        // {code:20000,message:'成功',data:{}}
        if (result.getInteger("code") == 200) {
            //4.保存订单到我们平台订单数据库表中
            //Map resultDataMap = jsonObject.getObject("data", Map.class);
            // 3.2 如果返回成功，得到返回其他数据
            JSONObject jsonObject = result.getJSONObject("data");
            //预约记录唯一标识（医院预约记录主键）
            String hosRecordId = jsonObject.getString("hosRecordId");
            //预约序号
            Integer number = jsonObject.getInteger("number");
            //取号时间
            String fetchTime = jsonObject.getString("fetchTime");
            //取号地址
            String fetchAddress = jsonObject.getString("fetchAddress");
            //将获取到的信息封装到orderInfo的javabean对象中
            OrderInfo orderInfo = new OrderInfo();
            //设置添加封装的信息,将排班中相同的数据都封装给订单中的信息
            BeanUtils.copyProperties(scheduleOrderVo, orderInfo);
            //设置添加数据--就诊人数据
            //订单号= 当前创建的时间+随机生成的100个数字
            String outTr = System.currentTimeMillis() + "" + new Random().nextInt(100);

            orderInfo.setOutTradeNo(outTr);//订单号
            orderInfo.setScheduleId(scheduleId); //mongodb 主键
            //将获取到的病人信息封装进到订单信息中
            orderInfo.setUserId(patient.getUserId());
            orderInfo.setPatientId(patientId);
            orderInfo.setPatientName(patient.getName());
            orderInfo.setPatientPhone(patient.getPhone());
            //将第3方医院内部获取到的信息封装到订单信息中
            orderInfo.setHosRecordId(hosRecordId); //协和医院订单主键
            orderInfo.setNumber(number); //预约号源序号
            orderInfo.setFetchTime(fetchTime);
            orderInfo.setFetchAddress(fetchAddress);
            //将自定义的枚举类封装到当前订单状态的信息中
            orderInfo.setOrderStatus(OrderStatusEnum.UNPAID.getStatus());
            //将封装好的数据传递给持久层，进行添加到数据库当中
            orderInfoMapper.insert(orderInfo);
            //扩展业务：
            //1，修改排班号源信息 -1,将从第三方获取到的信息号源进行减除
            //2，发送预约成功短信提醒
            //1.1，修改排班号源信息 -1,将从第三方获取到的信息号源进行减除
            Integer reservedNumber = jsonObject.getInteger("reservedNumber");
            Integer availableNumber = jsonObject.getInteger("availableNumber");
            //将获取到的数据封装为bean对象，进行消息队列的传递
            OrderMqVo orderMqVo = new OrderMqVo();
            orderMqVo.setAvailableNumber(availableNumber);
            orderMqVo.setReservedNumber(reservedNumber);
            orderMqVo.setScheduleId(scheduleId);
            //对发送短信的接受参数的封装
            MsmVo msmVo = new MsmVo();
            msmVo.setPhone(patient.getPhone());

            String reserveDate =
                    new DateTime(orderInfo.getReserveDate()).toString("yyyy-MM-dd")
                            + (orderInfo.getReserveTime() == 0 ? "上午" : "下午");
            Map<String, Object> param = new HashMap<String, Object>() { //匿名内部类   动态初始化块
                {
                    put("title", orderInfo.getHosname() + "|" + orderInfo.getDepname() + "|" + orderInfo.getTitle());
                    put("amount", orderInfo.getAmount());
                    put("reserveDate", reserveDate);
                    put("name", orderInfo.getPatientName());
                    put("quitTime", new DateTime(orderInfo.getQuitTime()).toString("yyyy-MM-dd HH:mm"));
                }
            };
            msmVo.setParam(param);
            orderMqVo.setMsmVo(msmVo);
            rabbitService.sendMessage(MqConst.EXCHANGE_DIRECT_ORDER, MqConst.ROUTING_ORDER, orderMqVo);
            return orderInfo.getId();
        } else {
            throw new YyghException(ResultCodeEnum.FAIL.getCode(), ResultCodeEnum.FAIL.getMessage());
        }
    }
}
