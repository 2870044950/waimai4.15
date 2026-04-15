package com.sky.listener;

import com.alibaba.fastjson.JSON;
import com.rabbitmq.client.Channel;
import com.sky.config.RabbitMqConfig;
import com.sky.dto.OrderMessageDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class OrderMessageListener {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @RabbitListener(queues = RabbitMqConfig.ORDER_QUEUE)
    @Transactional // 核心关键：数据库事务转移到了消费者这里！
    public void processOrderMessage(String msg, Channel channel, Message message) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            OrderMessageDTO dto = JSON.parseObject(msg, OrderMessageDTO.class);
            String orderNumber = dto.getOrderNumber();

            // 1. 幂等性校验：防止网络抖动导致的重复消费入库
            Boolean isFirst = stringRedisTemplate.opsForValue()
                    .setIfAbsent("order_consume_lock:" + orderNumber, "1", 10, TimeUnit.MINUTES);
            if (Boolean.FALSE.equals(isFirst)) {
                log.warn("订单 {} 已被消费，丢弃重复消息", orderNumber);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // --- 下面全是你原来的代码，直接搬过来 ---
            // 1. 构造订单实体
            Orders order = new Orders();
            BeanUtils.copyProperties(dto.getOrdersSubmitDTO(), order);

            // 🌟 核心：强制使用传递过来的雪花 ID，取代数据库自增
            order.setId(dto.getOrderId());
            order.setNumber(dto.getOrderNumber());
            order.setUserId(dto.getUserId());
            order.setPhone(dto.getAddressBook().getPhone());
            order.setAddress(dto.getAddressBook().getDetail());
            order.setConsignee(dto.getAddressBook().getConsignee());
            order.setStatus(Orders.PENDING_PAYMENT);
            order.setPayStatus(Orders.UN_PAID);
            order.setOrderTime(LocalDateTime.now());

            // 插入订单表
            orderMapper.insert(order);

            // 2. 构造并插入明细表
            List<OrderDetail> orderDetailList = new ArrayList<>();
            for (ShoppingCart cart : dto.getShoppingCartList()) {
                OrderDetail orderDetail = new OrderDetail();
                BeanUtils.copyProperties(cart, orderDetail);
                orderDetail.setOrderId(dto.getOrderId()); // 关联雪花 ID
                orderDetailList.add(orderDetail);
            }
            orderDetailMapper.insertBatch(orderDetailList);

            // 3. 清空购物车
//            shoppingCartMapper.deleteByUserId(dto.getUserId());
            // ----------------------------------------

            // 5. 消费成功，手动 ACK
            channel.basicAck(deliveryTag, false);
            log.info("异步生成订单成功，订单号：{}", orderNumber);

        } catch (Exception e) {
            log.error("消费订单消息异常", e);
            try {
                // 异常重回队列（或者可以设定重试次数放进死信队列）
                channel.basicNack(deliveryTag, false, true);
            } catch (Exception ex) {
                log.error("消息Nack失败", ex);
            }
        }
    }
}