package com.sky.dto;

import com.sky.entity.AddressBook;
import com.sky.entity.ShoppingCart;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class OrderMessageDTO implements Serializable {
    private Long orderId; // 由主线程提前生成的雪花 ID
    private String orderNumber;
    private Long userId;
    private OrdersSubmitDTO ordersSubmitDTO;
    private List<ShoppingCart> shoppingCartList;
    private AddressBook addressBook;
}