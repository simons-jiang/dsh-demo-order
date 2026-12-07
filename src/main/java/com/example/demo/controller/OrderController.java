package com.example.demo.controller;

import com.example.demo.req.OrderQueryReq;
import com.example.demo.resp.OrderResp;
import com.example.demo.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 订单接口。
 */
@RestController
@RequestMapping("/api/orders")
@AllArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 分页查询。
     */
    @GetMapping("/page")
    public List<OrderResp> page(OrderQueryReq req) {
        return orderService.page(req);
    }

    /**
     * 订单详情。
     */
    @GetMapping("/{id}")
    public OrderResp detail(@PathVariable Long id) {
        return orderService.detail(id);
    }

    /**
     * 取消订单。
     */
    @PostMapping("/{id}/cancel")
    public void cancel(@PathVariable Long id) {
        orderService.cancel(id);
    }
}
