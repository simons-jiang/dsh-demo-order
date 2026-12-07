package com.example.demo.service.impl;

import com.example.demo.entity.OrderEntity;
import com.example.demo.enums.OrderStatusEnum;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.req.OrderQueryReq;
import com.example.demo.resp.OrderResp;
import com.example.demo.service.OrderService;
import com.example.demo.support.OrderConverter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 订单服务实现。
 */
@Slf4j
@Service
@AllArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;

    @Override
    public List<OrderResp> page(OrderQueryReq req) {
        int offset = req.offset();
        int size = req.getSize() == null ? 10 : req.getSize();
        List<OrderEntity> entities = orderMapper.selectPage(req.getStatus(), req.getCustomerId(), req.getKeyword(), offset, size);
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        return OrderConverter.toRespList(entities);
    }

    @Override
    public OrderResp detail(Long id) {
        OrderEntity entity = orderMapper.selectById(id);
        log.info("查询订单详情 id={} found={}", id, entity != null);
        return OrderConverter.toResp(entity);
    }

    @Override
    public void cancel(Long id) {
        OrderEntity entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new IllegalArgumentException("订单不存在: " + id);
        }
        OrderStatusEnum status = OrderStatusEnum.getEnum(entity.getStatus())
            .orElseThrow(() -> new IllegalStateException("未知状态: " + entity.getStatus()));
        if (!status.cancellable()) {
            throw new IllegalStateException("当前状态不能取消: " + status.getDesc());
        }
        orderMapper.updateStatus(id, OrderStatusEnum.CANCELLED.getCode());
        log.info("订单已取消 id={} from={}", id, status.getCode());
    }

    @Override
    public int count(OrderQueryReq req) {
        return orderMapper.countPage(req.getStatus(), req.getCustomerId(), req.getKeyword());
    }
}
