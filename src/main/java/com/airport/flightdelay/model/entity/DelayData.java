package com.airport.flightdelay.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 延误数据表
 * @TableName delay_data
 */

@Data
@TableName("delay_data")
public class DelayData {
    @TableId(type = IdType.AUTO)
    private Long delay_dataId;

    private String delayNumber;
    private String flightNumber;
    private LocalDate flightDate;  // 使用LocalDate
    private String airline;
    private String delayReason;
    private String serviceReason;
    private String personType;
    private String cabinType;
    private String serviceItem;
    private Integer personCount;
    private Integer times;
    private Integer roomCount;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private BigDecimal finalAmount;
    private String costId;
    private String authNumber;
    private String department;
    private String hotel;
    private String status;
    private String settlementStatus;
    private LocalDateTime settlementTime;  // 使用LocalDateTime
    private String createdBy;
    private String reviewedBy;
    private String settledBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDelete;
}