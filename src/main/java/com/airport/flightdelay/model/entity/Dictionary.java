package com.airport.flightdelay.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 字典表
 * @TableName dictionary
 */
@TableName(value ="dictionary")
@Data
public class Dictionary {
    /**
     * 字典ID
     */
    @TableId(type = IdType.AUTO)
    private Long dictionaryId;

    /**
     * 字典类型
     */
    private String dictType;

    /**
     * 字典编码
     */
    private String dictCode;

    /**
     * 字典值
     */
    private String dictValue;

    /**
     * 排序顺序
     */
    private Integer sortOrder;

    /**
     * 描述
     */
    private String description;

    /**
     * 是否启用
     */
    private Integer isEnabled;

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