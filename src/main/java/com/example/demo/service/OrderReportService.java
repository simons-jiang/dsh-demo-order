package com.example.demo.service;

import java.util.Map;

/**
 * 订单报表服务。
 */
public interface OrderReportService {

    /**
     * 各状态订单数量。
     */
    Map<String, Integer> countByStatus();
}
