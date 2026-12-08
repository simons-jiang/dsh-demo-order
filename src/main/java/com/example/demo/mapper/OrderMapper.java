package com.example.demo.mapper;

import com.example.demo.entity.OrderEntity;
import com.example.demo.req.OrderQueryReq;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单表访问。
 */
@Mapper
public interface OrderMapper {

    /**
     * 按条件分页查询。
     */
    List<OrderEntity> selectPage(@Param("status") Integer status,
                                 @Param("customerId") Long customerId,
                                 @Param("keyword") String keyword,
                                 @Param("offset") Integer offset,
                                 @Param("size") Integer size);

    /**
     * 分页总数。
     */
    int countPage(@Param("status") Integer status,
                  @Param("customerId") Long customerId,
                  @Param("keyword") String keyword);

    /**
     * 按主键查订单。
     */
    OrderEntity selectById(@Param("id") Long id);

    /**
     * 按状态查订单。
     */
    List<OrderEntity> selectByStatus(@Param("status") Integer status);

    /**
     * 按状态计数，报表用。
     */
    int countByStatus(@Param("status") Integer status);

    /**
     * 按客户查订单。
     */
    List<OrderEntity> selectByCustomer(@Param("customerId") Long customerId);

    /**
     * 改状态。
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
