package com.airport.flightdelay.common;

import com.airport.flightdelay.exception.ErrorCode;
import lombok.Data;

import java.io.Serializable;
//全局响应封装
@Data
public class BaseResponse <T> implements Serializable {
    private int code;
    private String message;
    private T data;
    public BaseResponse(int code, T data, String message) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    public BaseResponse(int code, T data) {
        this(code, data, " ");
    }
public BaseResponse(ErrorCode errorCode){
        this(errorCode.getCode(),null,errorCode.getMessage());
    }


}

