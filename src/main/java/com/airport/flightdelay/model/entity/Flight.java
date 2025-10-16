package com.airport.flightdelay.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 航班信息表
 * @TableName flight
 */
@TableName(value ="flight")
@Data
public class Flight {
    /**
     * 航班ID
     */
    @TableId(type = IdType.AUTO)
    private Long flightId;

    /**
     * 航班号
     */
    private String flightNumber;

    /**
     * 航空公司
     */
    private String airline;

    /**
     * 机号
     */
    private String aircraftNumber;

    /**
     * 机型
     */
    private String aircraftType;

    /**
     * 航线
     */
    private String route;

    /**
     * 航段
     */
    private String segment;

    /**
     * 发生机场
     */
    private String airport;

    /**
     * 计划时间
     */
    private Date scheduledTime;

    /**
     * 实际时间
     */
    private Date actualTime;

    /**
     * 延误分钟数
     */
    private Integer delayMinutes;

    /**
     * 延误原因
     */
    private String delayReason;

    /**
     * 航班状态
     */
    private String status;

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