package com.lab.reservation.common;

public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        //// 调用父类RuntimeException的构造器，将错误信息传递给父类
        super(message);
    }
}
