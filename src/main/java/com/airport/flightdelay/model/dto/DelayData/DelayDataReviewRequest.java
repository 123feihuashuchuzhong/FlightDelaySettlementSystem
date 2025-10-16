package com.airport.flightdelay.model.dto.DelayData;
import lombok.Data;
/**
 * 延误数据审核请求DTO，用于接收前端审核延误数据的参数（通过/驳回）
 */
@Data
public class DelayDataReviewRequest {
    /**
     * 主键ID（必传，用于定位数据）
     */
    private Long id;
    
    /**
     * 审核操作（APPROVE-通过、REJECT-驳回）
     */
    private String action;
    
    /**
     * 审核备注（可选，如驳回原因）
     */
    private String reviewComments;
}