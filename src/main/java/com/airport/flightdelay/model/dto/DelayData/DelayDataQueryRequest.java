package com.airport.flightdelay.model.dto.DelayData;

import lombok.Data;

import java.time.LocalDate;
/**
 * 延误数据查询请求DTO，用于接收前端查询延误数据的参数（支持分页、条件筛选、排序）
 */
@Data
public class DelayDataQueryRequest {
    /**
     * 主键ID（精确查询）
     */
    private Long id;
    
    /**
     * 延误编号（模糊查询）
     */
    private String delayNumber;
    
    /**
     * 航班号（模糊查询）
     */
    private String flightNumber;
    
    /**
     * 航班日期起始（范围查询）
     */
    private LocalDate flightDateStart;
    
    /**
     * 航班日期结束（范围查询）
     */
    private LocalDate flightDateEnd;
    
    /**
     * 航空公司（精确查询）
     */
    private String airline;
    
    /**
     * 人员类型（精确查询）
     */
    private String personType;
    
    /**
     * 服务项目（精确查询）
     */
    private String serviceItem;
    
    /**
     * 负责部门（精确查询）
     */
    private String department;
    
    /**
     * 审核状态（精确查询）
     */
    private String status;
    
    /**
     * 结算状态（精确查询）
     */
    private String settlementStatus;
    
    /**
     * 排序字段（如create_time、flight_date）
     */
    private String sortField;
    
    /**
     * 排序方向（ascend-升序、descend-降序）
     */
    private String sortOrder;
    
    /**
     * 当前页码（默认1）
     */
    private long current = 1;
    
    /**
     * 每页条数（默认10）
     */
    private long pageSize = 10;
}