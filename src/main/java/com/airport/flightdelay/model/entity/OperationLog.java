package com.airport.flightdelay.model.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;
/**
 * 操作日志表
 * @TableName operation_log
 */
@TableName(value ="operation_log")
@Data
public class OperationLog {
    /**
     * 日志ID
     */
    @TableId(type = IdType.AUTO)
    private Long operation_logId;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 用户账号
     */
    private String userAccount;
    /**
     * 用户姓名
     */
    private String userName;
    /**
     * 操作模块
     */
    private String module;
    /**
     * 操作类型
     */
    private String operation;
    /**
     * 方法名称
     */
    private String method;
    /**
     * 请求URL
     */
    private String requestUrl;
    /**
     * 请求参数
     */
    private String requestParams;
    /**
     * IP地址
     */
    private String ipAddress;
    /**
     * 操作状态：0-失败，1-成功
     */
    private Integer status;
    /**
     * 错误信息
     */
    private String errorMsg;
    /**
     * 执行时间(毫秒)
     */
    private Long executeTime;
    /**
     * 创建时间
     */
    private Date createTime;
}