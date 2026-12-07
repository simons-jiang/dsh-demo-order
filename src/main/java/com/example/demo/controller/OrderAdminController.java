package com.example.demo.controller;

import com.example.demo.req.OrderQueryReq;
import com.example.demo.resp.OrderResp;
import com.example.demo.service.OrderReportService;
import com.example.demo.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 运营后台接口：列表与报表。
 */
@RestController
@RequestMapping("/api/admin/orders")
@AllArgsConstructor
public class OrderAdminController {

    private final OrderService orderService;

    private final OrderReportService orderReportService;

    /**
     * 后台列表，和前台同一套分页。
     */
    @GetMapping("/list")
    public List<OrderResp> list(OrderQueryReq req) {
        return orderService.page(req);
    }

    /**
     * 状态分布。
     */
    @GetMapping("/report")
    public Map<String, Integer> report() {
        return orderReportService.countByStatus();
    }
}
