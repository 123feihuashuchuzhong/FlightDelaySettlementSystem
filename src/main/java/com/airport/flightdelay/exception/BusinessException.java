package com.airport.flightdelay.exception;

import com.airport.flightdelay.exception.ErrorCode;
import lombok.Getter;

/**
 * 自定义业务异常类
 * 继承自RuntimeException，用于包装业务逻辑中的异常情况
 * 包含错误码和错误信息，方便在系统中传递和处理异常
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 错误码
     * 用于标识具体的错误类型，对应ErrorCode枚举中的code值
     */
    private final int code;

    /**
     * 构造方法：使用错误码和错误消息创建异常
     * @param code 错误码
     * @param message 错误消息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造方法：使用ErrorCode枚举创建异常
     * @param errorCode 错误码枚举对象
     */
    public BusinessException(com.airport.flightdelay.exception.ErrorCode errorCode){
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    /**
     * 构造方法：使用ErrorCode枚举和自定义消息创建异常
     * 允许覆盖ErrorCode中定义的默认消息
     * @param errorCode 错误码枚举对象
     * @param message 自定义错误消息
     */
    public BusinessException(ErrorCode errorCode, String message){
        super(message);
        this.code = errorCode.getCode();
    }

}
