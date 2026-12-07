package com.example.demo.service;

import com.example.demo.req.OrderQueryReq;
import com.example.demo.resp.OrderResp;

import java.util.List;

/**
 * 订单服务。
 */
public interface OrderService {

    /**
     * 分页查询订单。
     */
    List<OrderResp> page(OrderQueryReq req);

    /**
     * 查询订单详情。
     */
    OrderResp detail(Long id);

    /**
     * 取消订单。
     */
    void cancel(Long id);

    /**
     * 分页总数。
     */
    int count(OrderQueryReq req);
}
