package com.airport.flightdelay.model.dto.DelayData;

import lombok.Data;

import java.math.BigDecimal;
/**
 * 延误数据更新请求DTO，用于接收前端更新延误数据的参数（仅支持待审核数据更新）
 */
@Data
public class DelayDataUpdateRequest {
    /**
     * 主键ID（必传，用于定位数据）
     */
    private Long id;
    
    /**
     * 人数（可选更新）
     */
    private Integer personCount;
    
    /**
     * 次数（可选更新）
     */
    private Integer times;
    
    /**
     * 房间数（可选更新）
     */
    private Integer roomCount;
    
    /**
     * 单价（可选更新）
     */
    private BigDecimal unitPrice;
    
    /**
     * 税率（可选更新）
     */
    private BigDecimal taxRate;
    
    /**
     * 成本ID（可选更新）
     */
    private String costId;
    
    /**
     * 审批编号（可选更新）
     */
    private String authNumber;
    
    /**
     * 备注（可选更新）
     */
    private String remarks;
}