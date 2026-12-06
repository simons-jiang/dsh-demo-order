package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 演示订单表。
 */
@Data
@TableName("demo_order")
public class OrderEntity {

    /** 主键 */
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 客户主键 */
    private Long customerId;

    /** 状态：10 已创建 20 已支付 30 已发货 40 已取消 */
    private Integer status;

    /** 订单金额 */
    private BigDecimal amount;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
