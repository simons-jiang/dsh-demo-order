package com.example.demo.req;

import lombok.Data;

/**
 * 订单分页查询入参。
 */
@Data
public class OrderQueryReq {

    /** 页码，从 1 开始 */
    private Integer page = 1;

    /** 每页条数 */
    private Integer size = 10;

    /** 订单状态 */
    private Integer status;

    /** 客户主键 */
    private Long customerId;

    /** 订单号关键字 */
    private String keyword;

    /**
     * 跳过多少条。
     */
    public int offset() {
        int index = page == null || page < 1 ? 1 : page;
        int length = size == null || size < 1 ? 10 : size;
        return (index - 1) * length;
    }
}
