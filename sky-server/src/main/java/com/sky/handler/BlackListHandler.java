package com.sky.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@Component
public class BlackListHandler extends RequestHandler {

    @Override
    public boolean handle(HttpServletRequest request) {
        String clientIp = request.getRemoteAddr();
        // 模拟黑名单校验逻辑
        if ("127.0.0.1".equals(clientIp)) {
            log.warn("拦截到黑名单 IP: {}", clientIp);
            throw new RuntimeException("您的网络环境异常，拒绝访问");
        }

        log.info("黑名单校验通过...");
        // 传递给下一个节点
        if (nextHandler != null) {
            return nextHandler.handle(request);
        }
        return true;
    }
}