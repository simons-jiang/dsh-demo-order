package com.example.demo.support;

import com.example.demo.entity.OrderEntity;
import com.example.demo.enums.OrderStatusEnum;
import com.example.demo.resp.OrderResp;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 实体到展示对象的转换。
 */
public final class OrderConverter {

    private OrderConverter() {
    }

    /**
     * 单个订单转展示对象。
     */
    public static OrderResp toResp(OrderEntity entity) {
        if (entity == null) {
            return null;
        }
        OrderResp resp = new OrderResp();
        resp.setId(entity.getId());
        resp.setOrderNo(entity.getOrderNo());
        resp.setAmount(entity.getAmount());
        resp.setCreatedAt(entity.getCreatedAt());
        resp.setStatusDesc(OrderStatusEnum.getEnum(entity.getStatus())
            .map(OrderStatusEnum::getDesc)
            .orElse("未知"));
        return resp;
    }

    /**
     * 批量转换。
     */
    public static List<OrderResp> toRespList(List<OrderEntity> entities) {
        return entities.stream()
            .map(OrderConverter::toResp)
            .collect(Collectors.toList());
    }
}
