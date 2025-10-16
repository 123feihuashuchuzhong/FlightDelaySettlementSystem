package com.airport.flightdelay.model.enums;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Getter;

@Getter
public enum UserRoleEnum {
    USER("user", "普通用户"),
    ADMIN("admin", "系统管理员"),
    FINANCE("finance", "财务人员"),
    BUSINESS("business", "业务人员");

    private final String value;
    private final String text;

    UserRoleEnum(String value, String text) {
        this.value = value;
        this.text = text;
    }

    public static UserRoleEnum getEnumByValue(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        for (UserRoleEnum anEnum : UserRoleEnum.values()) {
            if (anEnum.value.equals(value)) {
                return anEnum;
            }
        }
        return null;
    }

    public static UserRoleEnum getEnumByText(String text) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        for (UserRoleEnum anEnum : UserRoleEnum.values()) {
            if (anEnum.text.equals(text)) {
                return anEnum;
            }
        }
        return null;
    }

    /**
     * 判断是否为管理员角色
     */
    public static boolean isAdmin(UserRoleEnum role) {
        return role != null && (ADMIN.equals(role) || FINANCE.equals(role) || BUSINESS.equals(role));
    }

    /**
     * 判断是否有权限管理延误数据
     */
    public static boolean canManageDelayData(UserRoleEnum role) {
        return role != null && (ADMIN.equals(role) || BUSINESS.equals(role));
    }

    /**
     * 判断是否有权限进行结算操作
     */
    public static boolean canManageSettlement(UserRoleEnum role) {
        return role != null && (ADMIN.equals(role) || FINANCE.equals(role));
    }
}