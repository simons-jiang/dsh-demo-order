package com.example.demo.export;

import com.example.demo.entity.OrderEntity;
import com.example.demo.mapper.OrderMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订单导出（演示分支，未合回 main）。
 */
@Service
@AllArgsConstructor
public class OrderExportService {

    private final OrderMapper orderMapper;

    /**
     * 按状态导出订单号，一行一个。
     */
    public String exportOrderNos(Integer status) {
        List<OrderEntity> entities = orderMapper.selectByStatus(status);
        StringBuilder builder = new StringBuilder("order_no\n");
        for (OrderEntity entity : entities) {
            builder.append(entity.getOrderNo()).append('\n');
        }
        return builder.toString();
    }
}
