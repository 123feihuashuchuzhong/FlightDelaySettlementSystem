package com.airport.flightdelay.model.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
// 延误数据VO
@Data
public class DelayDataVO {
    private Long id;
    private String delayNumber;
    private String flightNumber;
    private LocalDate flightDate;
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
    private LocalDateTime settlementTime;
    private String createdBy;
    private String reviewedBy;
    private String settledBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}