package com.sky.config;

import com.sky.handler.BlackListHandler;
import com.sky.handler.RateLimitHandler;
import com.sky.handler.RequestHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration
public class HandlerChainConfig {

    // 将刚才写好的 Handler 注入进来
    @Bean
    public RequestHandler securityHandlerChain(
            BlackListHandler blackListHandler,
            RateLimitHandler rateLimitHandler) {

        // 组装顺序：先查黑名单 -> 再做限流
        blackListHandler.setNext(rateLimitHandler);

        // 返回链表的头节点
        return blackListHandler;
    }
}