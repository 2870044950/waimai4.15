package com.sky.runner;

import com.sky.entity.Dish;
import com.sky.mapper.DishMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class StockPreheatRunner implements CommandLineRunner {

    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void run(String... args) throws Exception {
        log.info("系统启动，开始预热菜品库存到 Redis ---");
        // 1. 查询所有在售菜品的库存信息
        List<Dish> availableDishes = dishMapper.getAllAvailableDishes();

        // 2. 遍历写入 Redis
        for (Dish dish : availableDishes) {
            String key = "item_stock:" + dish.getId();
            stringRedisTemplate.opsForValue().set(key, String.valueOf(dish.getStock()));
        }

        stringRedisTemplate.opsForValue().set("SHOP_STATUS", String.valueOf(1));
    }
}
