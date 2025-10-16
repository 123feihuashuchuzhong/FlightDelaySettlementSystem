package com.airport.flightdelay.exception;

import com.airport.flightdelay.common.BaseResponse;
import com.airport.flightdelay.common.ResultUtils;
import com.airport.flightdelay.exception.BusinessException;
import com.airport.flightdelay.exception.ErrorCode;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Date;

/** * 全局异常处理器
 * 为了防止意料之外的异常，利用AOP 切面全局对业务异常和 RuntimeException 进行捕获：
 * */
@RestControllerAdvice
@Slf4j

public class GlobalExceptionHandler {
    @ExceptionHandler(com.airport.flightdelay.exception.BusinessException.class)
    public BaseResponse<?> businessException(BusinessException e){
        log.error("BusinessException",e);
        return ResultUtils.error(e.getCode(),e.getMessage());
    }
    @ExceptionHandler(RuntimeException.class)
    public BaseResponse<?> runtimeExceptionHandler(RuntimeException e) {
        log.error("RuntimeException", e);
        return ResultUtils.error(ErrorCode.SYSTEM_ERROR, "系统错误");
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public BaseResponse<?> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.error("请求参数解析异常", e);
        if (e.getCause() instanceof InvalidFormatException) {
            InvalidFormatException ife = (InvalidFormatException) e.getCause();
            if (ife.getTargetType() != null && Date.class.isAssignableFrom(ife.getTargetType())) {
                return ResultUtils.error(ErrorCode.PARAMS_ERROR, "日期格式错误，请使用 yyyy-MM-dd HH:mm:ss 格式");
            }
        }
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, "请求参数格式错误");
    }
}
