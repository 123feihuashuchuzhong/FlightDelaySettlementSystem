package com.airport.flightdelay.constant;

public class SettlementConstant {

    // 结算状态
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_COMPLETED = "COMPLETED";

    // 删除状态
    public static final Integer NOT_DELETED = 0;
    public static final Integer DELETED = 1;

    // 金额精度
    public static final int AMOUNT_SCALE = 2;
    public static final int TAX_RATE_SCALE = 4;

    // 默认备注
    public static final String DEFAULT_REMARKS = "系统生成结算单";

    // 结算单号前缀
    public static final String SETTLEMENT_NUMBER_PREFIX = "SETTLE";

    // 结算周期类型
    public static final String CYCLE_DAILY = "DAILY";
    public static final String CYCLE_WEEKLY = "WEEKLY";
    public static final String CYCLE_MONTHLY = "MONTHLY";
    public static final String CYCLE_QUARTERLY = "QUARTERLY";
    public static final String CYCLE_YEARLY = "YEARLY";
}