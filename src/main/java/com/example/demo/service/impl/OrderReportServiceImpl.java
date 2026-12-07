package com.example.demo.service.impl;

import com.example.demo.enums.OrderStatusEnum;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.service.OrderReportService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 订单报表服务实现。
 */
@Slf4j
@Service
@AllArgsConstructor
public class OrderReportServiceImpl implements OrderReportService {

    private final OrderMapper orderMapper;

    @Override
    public Map<String, Integer> countByStatus() {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (OrderStatusEnum status : OrderStatusEnum.values()) {
            int count = orderMapper.countByStatus(status.getCode());
            result.put(status.getDesc(), count);
        }
        log.info("订单状态统计 {}", result);
        return result;
    }
}
