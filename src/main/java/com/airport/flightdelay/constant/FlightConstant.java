package com.airport.flightdelay.constant;

public class FlightConstant {

    // 航班状态
    public static final String STATUS_SCHEDULED = "SCHEDULED";
    public static final String STATUS_DELAYED = "DELAYED";
    public static final String STATUS_DEPARTED = "DEPARTED";
    public static final String STATUS_ARRIVED = "ARRIVED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    // 延误原因
    public static final String DELAY_WEATHER = "天气原因";
    public static final String DELAY_AIRCRAFT = "飞机故障";
    public static final String DELAY_TRAFFIC = "流量控制";
    public static final String DELAY_SECURITY = "安全检查";
    public static final String DELAY_CREW = "机组原因";
    public static final String DELAY_AIRPORT = "机场原因";

    // 航空公司代码
    public static final String AIRLINE_CA = "CA"; // 国航
    public static final String AIRLINE_MU = "MU"; // 东航
    public static final String AIRLINE_CZ = "CZ"; // 南航
    public static final String AIRLINE_HU = "HU"; // 海航
    public static final String AIRLINE_3U = "3U"; // 川航

    // 删除状态
    public static final Integer NOT_DELETED = 0;
    public static final Integer DELETED = 1;
}