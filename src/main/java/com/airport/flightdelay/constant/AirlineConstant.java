package com.airport.flightdelay.constant;

import java.math.BigDecimal;

public class AirlineConstant {

    // 删除状态
    public static final Integer NOT_DELETED = 0;
    public static final Integer DELETED = 1;

    // 价格类型
    public static final String PRICE_TYPE_ECONOMY_MEAL = "ECONOMY_MEAL";
    public static final String PRICE_TYPE_FIRST_CLASS_MEAL = "FIRST_CLASS_MEAL";
    public static final String PRICE_TYPE_CREW_MEAL = "CREW_MEAL";
    public static final String PRICE_TYPE_ACCOMMODATION = "ACCOMMODATION";
    public static final String PRICE_TYPE_TRANSPORT = "TRANSPORT";

    // 默认价格
    public static final BigDecimal DEFAULT_ECONOMY_MEAL_PRICE = new BigDecimal("50.00");
    public static final BigDecimal DEFAULT_FIRST_CLASS_MEAL_PRICE = new BigDecimal("100.00");
    public static final BigDecimal DEFAULT_CREW_MEAL_PRICE = new BigDecimal("80.00");
    public static final BigDecimal DEFAULT_ACCOMMODATION_PRICE = new BigDecimal("300.00");
    public static final BigDecimal DEFAULT_TRANSPORT_PRICE = new BigDecimal("50.00");

    // 航空公司代码前缀
    public static final String[] COMMON_AIRLINE_CODES = {"CA", "MU", "CZ", "HU", "3U", "FM", "ZH", "SC", "BK", "9C"};

    // 金额精度
    public static final int PRICE_SCALE = 2;
}