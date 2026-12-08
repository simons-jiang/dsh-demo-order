package com.example.demo.service;

import com.example.demo.req.OrderQueryReq;
import com.example.demo.resp.OrderResp;
import com.example.demo.service.impl.OrderQueryServiceImpl;
import com.example.demo.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * 两个查询入口走的是同一条 Mapper 语句，方便在代码工作区里看引用。
 */
class OrderQueryServiceTest {

    @Test
    void bothServicesUseTheSameMapper() {
        com.example.demo.mapper.OrderMapper mapper = Mockito.mock(com.example.demo.mapper.OrderMapper.class);
        Mockito.when(mapper.selectPage(anyInt(), anyLong(), anyString(), anyInt(), anyInt()))
            .thenReturn(Arrays.asList(new com.example.demo.entity.OrderEntity()));

        OrderServiceImpl service = new OrderServiceImpl(mapper);
        OrderQueryServiceImpl queryService = new OrderQueryServiceImpl(mapper);

        assertEquals(1, service.page(new OrderQueryReq()).size());
        assertEquals(1, queryService.query(new OrderQueryReq()).size());
        Mockito.verify(mapper, Mockito.times(2)).selectPage(any(), any(), any(), any(), any());
    }
}
