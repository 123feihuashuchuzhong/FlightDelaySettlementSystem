package com.airport.flightdelay.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import org.joda.time.LocalDateTime;

/**
 * 结算明细表
 * @TableName settlement_detail
 */
@TableName(value ="settlement_detail")
@Data
public class SettlementDetail {
    /**
     * 结算明细ID
     */
    @TableId(type = IdType.AUTO)
    private Long settlement_detailId;

    /**
     * 结算单号
     */
    private String settlementNumber;

    /**
     * 延误结算单号
     */
    private String delayNumber;

    /**
     * 航班号
     */
    private String flightNumber;

    /**
     * 航班日期
     */
    private Date flightDate;

    /**
     * 收费项目
     */
    private String serviceItem;

    /**
     * 人员类别
     */
    private String personType;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 次数
     */
    private Integer times;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 税费
     */
    private BigDecimal taxAmount;

    /**
     * 最终金额
     */
    private BigDecimal finalAmount;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否删除
     */
    private Integer isDelete;
    private String remark;


    public Object getSettlementAmount() {
        return finalAmount;
    }

    public String getSettlementStatus() {
        return settlementNumber;
    }

    public void setSettlementAmount(BigDecimal settlementAmount) {
        this.settlementNumber = settlementAmount.toString();
        this.finalAmount = settlementAmount;

    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public void setSettlementStatus(String pending) {
        this.settlementNumber = pending;
    }

    public String getFlightId() {
        return flightNumber;
    }

    public String getPersonId() {
        return personType;
    }

    public void setSettlementTime(LocalDateTime settlementTime) {

    }
}