package com.sky.interceptor;

import com.sky.handler.RequestHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class SecurityInterceptor implements HandlerInterceptor {

    // 注入我们组装好的责任链头节点
    @Autowired
    private RequestHandler securityHandlerChain;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只需要这一行代码！极其优雅！
        // 请求进来，丢给责任链去处理。如果内部抛出异常，这里会被打断。
        return securityHandlerChain.handle(request);
    }
}