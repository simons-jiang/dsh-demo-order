-- 演示库：所有数据都是编的，不要用于任何真实环境。
DROP DATABASE IF EXISTS `demo_order`;
CREATE DATABASE `demo_order` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `demo_order`;

CREATE TABLE `demo_customer` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `customer_no` VARCHAR(32)  NOT NULL COMMENT '客户编号',
  `name`        VARCHAR(64)  NOT NULL COMMENT '客户名称',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_no` (`customer_no`)
) ENGINE = InnoDB COMMENT = '演示客户表';

CREATE TABLE `demo_order` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no`    VARCHAR(32)   NOT NULL COMMENT '订单号',
  `customer_id` BIGINT        NOT NULL COMMENT '客户主键',
  `status`      TINYINT       NOT NULL DEFAULT 10 COMMENT '状态：10 已创建 20 已支付 30 已发货 40 已取消',
  `amount`      DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
  `remark`      VARCHAR(255)  DEFAULT NULL COMMENT '备注',
  `created_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_customer` (`customer_id`),
  KEY `idx_status` (`status`)
) ENGINE = InnoDB COMMENT = '演示订单表';

INSERT INTO `demo_customer` (`customer_no`, `name`, `phone`) VALUES
  ('C0001', '示例客户一', '13800000001'),
  ('C0002', '示例客户二', '13800000002'),
  ('C0003', '示例客户三', '13800000003');

INSERT INTO `demo_order` (`order_no`, `customer_id`, `status`, `amount`, `remark`) VALUES
  ('SO20260001', 1, 10, 128.00, '示例订单'),
  ('SO20260002', 2, 20, 356.50, '示例订单'),
  ('SO20260003', 3, 30, 980.00, '示例订单'),
  ('SO20260004', 1, 40, 42.00, '示例订单'),
  ('SO20260005', 2, 20, 1200.00, '示例订单');
