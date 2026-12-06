package com.example.demo.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单展示对象。
 */
@Data
public class OrderResp {

    /** 主键 */
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 客户名称 */
    private String customerName;

    /** 状态中文名 */
    private String statusDesc;

    /** 订单金额 */
    private BigDecimal amount;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
