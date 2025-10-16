package com.airport.flightdelay.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 航空公司表
 * @TableName airline
 */
@TableName(value ="airline")
@Data
public class Airline {
    /**
     * 航空公司ID
     */
    @TableId(type = IdType.AUTO)
    private Long airlineid;

    /**
     * 航空公司代码
     */
    private String airlineCode;

    /**
     * 航空公司名称
     */
    private String airlineName;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 联系邮箱
     */
    private String contactEmail;

    /**
     * 经济舱餐食标准价格
     */
    private BigDecimal economyMealPrice;

    /**
     * 头等舱餐食标准价格
     */
    private BigDecimal firstClassMealPrice;

    /**
     * 机组餐食标准价格
     */
    private BigDecimal crewMealPrice;

    /**
     * 住宿标准价格
     */
    private BigDecimal accommodationPrice;

    /**
     * 交通标准价格
     */
    private BigDecimal transportPrice;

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