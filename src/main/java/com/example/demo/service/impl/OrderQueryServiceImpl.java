package com.example.demo.service.impl;

import com.example.demo.entity.OrderEntity;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.req.OrderQueryReq;
import com.example.demo.resp.OrderResp;
import com.example.demo.service.OrderQueryService;
import com.example.demo.support.OrderConverter;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 只读查询实现。
 */
@Service
@AllArgsConstructor
public class OrderQueryServiceImpl implements OrderQueryService {

    private final OrderMapper orderMapper;

    @Override
    public List<OrderResp> query(OrderQueryReq req) {
        List<OrderEntity> entities = orderMapper.selectPage(req.getStatus(), req.getCustomerId(), req.getKeyword(), req.offset(), req.getSize());
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        return OrderConverter.toRespList(entities);
    }
}
