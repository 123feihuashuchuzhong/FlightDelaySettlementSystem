package com.airport.flightdelay.model.dto.DelayData;
import lombok.Data;
/**
 * 延误数据结算请求DTO，用于接收前端结算延误数据的参数（仅支持已审核数据结算）
 */
@Data
public class DelayDataSettleRequest {
    /**
     * 主键ID（必传，用于定位数据）
     */
    private Long id;
    
    /**
     * 结算编号（系统或手动生成，可选）
     */
    private String settlementNumber;
    
    /**
     * 结算备注（可选，如结算方式）
     */
    private String settlementComments;
}