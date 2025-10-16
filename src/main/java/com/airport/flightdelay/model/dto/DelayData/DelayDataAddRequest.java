package com.airport.flightdelay.model.dto.DelayData;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
/**
 * 延误数据新增请求DTO，用于接收前端新增延误数据的参数
 */
@Data
public class DelayDataAddRequest {
    /**
     * 航班号
     */
    private String flightNumber;
    
    /**
     * 航班日期
     */

    private LocalDate flightDate;
    
    /**
     * 航空公司
     */
    private String airline;
    
    /**
     * 延误原因
     */
    private String delayReason;
    
    /**
     * 服务原因
     */
    private String serviceReason;
    
    /**
     * 人员类型
     */
    private String personType;
    
    /**
     * 舱位类型
     */
    private String cabinType;
    
    /**
     * 服务项目
     */
    private String serviceItem;
    
    /**
     * 人数
     */
    private Integer personCount;
    
    /**
     * 次数
     */
    private Integer times;
    
    /**
     * 房间数
     */
    private Integer roomCount;
    
    /**
     * 单价
     */
    private BigDecimal unitPrice;
    
    /**
     * 税率
     */
    private BigDecimal taxRate;
    
    /**
     * 成本ID
     */
    private String costId;
    
    /**
     * 审批编号
     */
    private String authNumber;
    
    /**
     * 负责部门
     */
    private String department;
    
    /**
     * 合作酒店
     */
    private String hotel;
}