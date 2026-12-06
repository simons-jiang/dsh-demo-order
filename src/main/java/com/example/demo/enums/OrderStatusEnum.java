package com.example.demo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * 订单状态。
 */
@Getter
@AllArgsConstructor
public enum OrderStatusEnum {

    CREATED(10, "已创建"),
    PAID(20, "已支付"),
    SHIPPED(30, "已发货"),
    CANCELLED(40, "已取消"),
    ;

    /** 状态码 */
    private final Integer code;

    /** 状态描述 */
    private final String desc;

    /**
     * 按状态码查枚举。
     */
    public static Optional<OrderStatusEnum> getEnum(Integer code) {
        return Arrays.stream(values())
            .filter(item -> item.code.equals(code))
            .findFirst();
    }

    /**
     * 这个状态能不能取消。
     */
    public boolean cancellable() {
        return this == CREATED || this == PAID;
    }
}
