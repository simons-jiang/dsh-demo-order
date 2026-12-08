package com.example.demo.service;

import com.example.demo.req.OrderQueryReq;
import com.example.demo.resp.OrderResp;

import java.util.List;

/**
 * 只读查询服务：给后台报表与导出复用。
 */
public interface OrderQueryService {

    /**
     * 按条件取一页订单，不分页元数据。
     */
    List<OrderResp> query(OrderQueryReq req);
}
