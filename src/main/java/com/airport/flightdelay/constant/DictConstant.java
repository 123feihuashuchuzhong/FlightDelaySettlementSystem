package com.airport.flightdelay.constant;

public class DictConstant {

    // 延误原因类型
    public static final String DELAY_REASON = "delay_reason";
    
    // 服务项目类型
    public static final String SERVICE_ITEM = "service_item";
    
    // 人员类型
    public static final String PERSON_TYPE = "person_type";
    
    // 舱位类型
    public static final String CABIN_TYPE = "cabin_type";
    
    // 审核状态
    public static final String REVIEW_STATUS = "review_status";
    
    // 结算状态
    public static final String SETTLEMENT_STATUS = "settlement_status";
    
    // 部门类型
    public static final String DEPARTMENT = "department";
    
    // 合作酒店
    public static final String HOTEL = "hotel";

    // 延误原因编码
    public static final class DelayReason {
        public static final String WEATHER = "WEATHER";
        public static final String AIRCRAFT = "AIRCRAFT";
        public static final String TRAFFIC = "TRAFFIC";
        public static final String SECURITY = "SECURITY";
        public static final String CREW = "CREW";
    }

    // 服务项目编码
    public static final class ServiceItem {
        public static final String MEAL = "MEAL";
        public static final String ACCOMMODATION = "ACCOMMODATION";
        public static final String TRANSPORT = "TRANSPORT";
    }

    // 人员类型编码
    public static final class PersonType {
        public static final String PASSENGER = "PASSENGER";
        public static final String CREW = "CREW";
    }
}