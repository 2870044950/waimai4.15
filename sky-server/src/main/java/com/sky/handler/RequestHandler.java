package com.sky.handler;

import javax.servlet.http.HttpServletRequest;

public abstract class RequestHandler {
    // 指向下一个处理节点
    protected RequestHandler nextHandler;

    // 设置下一个节点
    public void setNext(RequestHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    // 处理请求的抽象方法，子类必须实现
    // 返回 true 表示当前校验通过，放行给下一个节点；抛出异常表示校验失败
    public abstract boolean handle(HttpServletRequest request);
}

