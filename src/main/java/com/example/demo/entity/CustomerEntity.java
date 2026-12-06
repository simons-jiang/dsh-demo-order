package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 演示客户表。
 */
@Data
@TableName("demo_customer")
public class CustomerEntity {

    /** 主键 */
    private Long id;

    /** 客户编号 */
    private String customerNo;

    /** 客户名称 */
    private String name;

    /** 联系电话 */
    private String phone;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
