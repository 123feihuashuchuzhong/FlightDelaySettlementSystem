package com.airport.flightdelay.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 结算记录表
 * @TableName settlement
 */
@TableName(value ="settlement")
@Data
public class Settlement {
    /**
     * 结算ID
     */
    @TableId(type = IdType.AUTO)
    private Long settlementId;

    /**
     * 结算单号
     */
    private String settlementNumber;

    /**
     * 航空公司
     */
    private String airline;

    /**
     * 结算日期
     */
    private Date settlementDate;

    /**
     * 开始日期
     */
    private Date startDate;

    /**
     * 结束日期
     */
    private Date endDate;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 税费总额
     */
    private BigDecimal taxAmount;

    /**
     * 最终金额
     */
    private BigDecimal finalAmount;

    /**
     * 状态：PENDING/COMPLETED
     */
    private String status;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 完成人
     */
    private String completedBy;

    /**
     * 完成时间
     */
    private Date completeTime;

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
}