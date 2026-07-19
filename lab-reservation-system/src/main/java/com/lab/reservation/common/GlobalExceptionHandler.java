package com.lab.reservation.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 统一拦截并处理项目中所有Controller层抛出的异常，返回标准化的JSON响应
 * @RestControllerAdvice：全局异常拦截 + 响应体JSON格式化
 */

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ServiceException.class)
    public Result<Void> handleServiceException(ServiceException e) {
        return Result.error(e.getMessage());
    }//捕获到的业务异常
    //返回统一错误结果

    @ExceptionHandler(Exception.class)//捕获 所有未被处理的异常
    public Result<Void> handleException(Exception e) {
        e.printStackTrace();// 打印异常堆栈到控制台，便于开发/调试阶段排查问题
        return Result.error("Internal Server Error: " + e.getMessage());
    }
}
