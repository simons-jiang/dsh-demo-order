package com.example.demo.service;

import com.example.demo.entity.OrderEntity;
import com.example.demo.enums.OrderStatusEnum;
import com.example.demo.support.OrderConverter;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 转换器与状态枚举的演示用例。
 */
class OrderConverterTest {

    @Test
    void toRespFillsStatusDesc() {
        OrderEntity entity = new OrderEntity();
        entity.setId(1L);
        entity.setOrderNo("SO20260001");
        entity.setStatus(OrderStatusEnum.PAID.getCode());
        entity.setAmount(new BigDecimal("128.00"));

        assertEquals("已支付", OrderConverter.toResp(entity).getStatusDesc());
    }
}
