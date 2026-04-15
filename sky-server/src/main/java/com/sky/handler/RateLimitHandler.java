package com.sky.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import java.util.Collections;

@Slf4j
@Component
public class RateLimitHandler extends RequestHandler {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // 定义 Lua 脚本：原子性地判断并增加访问次数
    private static final String LUA_SCRIPT =
            "local current = redis.call('incr', KEYS[1]) " +
                    "if tonumber(current) == 1 then " +
                    "   redis.call('expire', KEYS[1], ARGV[1]) " +
                    "end " +
                    "if tonumber(current) > tonumber(ARGV[2]) then " +
                    "   return 0 " + // 超过限流阈值
                    "end " +
                    "return 1";      // 放行

    @Override
    public boolean handle(HttpServletRequest request) {
        // 以用户的 IP 或者 Token 中的 userId 作为限流的 Key
        String limitKey = "rate_limit:ip:" + request.getRemoteAddr();

        // 限流规则：每 10 秒钟最多允许访问 5 次
        String expireTime = "10";
        String maxRequests = "5";

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(LUA_SCRIPT, Long.class);

        // 执行 Lua 脚本
        Long result = stringRedisTemplate.execute(
                redisScript,
                Collections.singletonList(limitKey),
                expireTime,
                maxRequests
        );

        if (result != null && result == 0L) {
            log.warn("触发限流，Key: {}", limitKey);
            // 抛出自定义业务异常（会被全局异常处理器捕获，返回给前端友好的提示）
            throw new RuntimeException("访问过于频繁，请稍后再试！");
        }

        log.info("限流校验通过...");
        if (nextHandler != null) {
            return nextHandler.handle(request);
        }
        return true;
    }
}