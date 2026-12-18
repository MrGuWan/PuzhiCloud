-- 埔芝云 · 丰顺埔寨镇灵芝产业服务平台
-- 建库建表脚本（可重复执行）
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `puzhi_cloud`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `puzhi_cloud`;

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色主键ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_code` VARCHAR(30) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(200) NULL COMMENT '角色描述',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS `sys_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限主键ID',
  `perm_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
  `perm_code` VARCHAR(50) NOT NULL COMMENT '权限编码',
  `menu_url` VARCHAR(100) NULL COMMENT '菜单路由地址',
  `perm_type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1菜单 2按钮',
  `parent_id` BIGINT NULL DEFAULT 0 COMMENT '父级权限ID',
  KEY `idx_sys_permission_parent_id` (`parent_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '登录用户名',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号，用于登录与验证',
  `password_hash` VARCHAR(255) NOT NULL COMMENT '密码加密串',
  `real_name` VARCHAR(50) NULL COMMENT '真实姓名',
  `credit_score` DECIMAL(5,2) NULL DEFAULT 100.00 COMMENT '信用评分',
  `credit_level` VARCHAR(10) NULL DEFAULT 'A' COMMENT '信用等级',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：1正常 0禁用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 用户角色关联表（一个用户可拥有多个角色；当前生效角色由 JWT 的 activeRoleId 决定）
CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
  UNIQUE KEY `uk_sys_user_role_user_role` (`user_id`, `role_id`),
  KEY `idx_sys_user_role_user_id` (`user_id`),
  KEY `idx_sys_user_role_role_id` (`role_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  KEY `idx_sys_role_permission_role_id` (`role_id`),
  KEY `idx_sys_role_permission_permission_id` (`permission_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- 实名认证表
CREATE TABLE IF NOT EXISTS `user_certification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `cert_type` TINYINT NOT NULL DEFAULT 1 COMMENT '认证类型：1个人 2企业',
  `id_card` VARCHAR(18) NULL COMMENT '身份证号',
  `business_license` VARCHAR(255) NULL COMMENT '营业执照图片地址',
  `base_proof` VARCHAR(255) NULL COMMENT '基地证明材料地址',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待审 1通过 2驳回',
  `reviewer_id` BIGINT NULL COMMENT '审核人ID',
  `review_time` DATETIME NULL COMMENT '审核时间',
  `remark` VARCHAR(500) NULL COMMENT '审核备注',
  KEY `idx_user_certification_user_id` (`user_id`),
  KEY `idx_user_certification_reviewer_id` (`reviewer_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实名认证表';

-- 种植基地表
CREATE TABLE IF NOT EXISTS `plant_base` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '所属种植户ID',
  `base_name` VARCHAR(100) NOT NULL COMMENT '基地名称',
  `location` VARCHAR(200) NOT NULL COMMENT '基地位置',
  `area` DECIMAL(10,2) NOT NULL COMMENT '种植面积（亩）',
  `altitude` INT NULL COMMENT '海拔（米）',
  `soil_type` VARCHAR(50) NULL COMMENT '土壤类型',
  `longitude` DECIMAL(10,6) NULL COMMENT '经度',
  `latitude` DECIMAL(10,6) NULL COMMENT '纬度',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_plant_base_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='种植基地表';

-- 农事日志表
CREATE TABLE IF NOT EXISTS `farm_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `base_id` BIGINT NOT NULL COMMENT '基地ID',
  `user_id` BIGINT NOT NULL COMMENT '操作人ID',
  `log_type` VARCHAR(30) NOT NULL COMMENT '农事类型：播种/灌溉/施肥/用药',
  `content` VARCHAR(500) NOT NULL COMMENT '操作内容',
  `operate_time` DATETIME NOT NULL COMMENT '操作时间',
  `images` TEXT NULL COMMENT '现场图片地址(JSON)',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
  KEY `idx_farm_log_base_id` (`base_id`),
  KEY `idx_farm_log_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='农事日志表';

-- 环境监测表
CREATE TABLE IF NOT EXISTS `env_monitor` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `base_id` BIGINT NOT NULL COMMENT '基地ID',
  `temperature` DECIMAL(5,2) NULL COMMENT '温度（℃）',
  `humidity` DECIMAL(5,2) NULL COMMENT '空气湿度（%）',
  `soil_moisture` DECIMAL(5,2) NULL COMMENT '土壤墒情（%）',
  `light_intensity` DECIMAL(8,2) NULL COMMENT '光照强度',
  `warning_status` TINYINT NOT NULL DEFAULT 0 COMMENT '告警状态：0正常 1告警',
  `record_time` DATETIME NOT NULL COMMENT '采集时间',
  KEY `idx_env_monitor_base_id` (`base_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='环境监测表';

-- 病虫害诊断表
CREATE TABLE IF NOT EXISTS `pest_diagnosis` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '农户ID',
  `image_url` VARCHAR(255) NOT NULL COMMENT '上传的病叶/病菇图片',
  `pest_type` VARCHAR(100) NULL COMMENT '识别出的病虫害类型',
  `suggestion` TEXT NULL COMMENT '防治建议',
  `confidence` DECIMAL(5,2) NULL COMMENT '识别置信度',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '诊断时间',
  KEY `idx_pest_diagnosis_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='病虫害诊断表';

-- 农事任务表
CREATE TABLE IF NOT EXISTS `farm_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '农户ID',
  `base_id` BIGINT NOT NULL COMMENT '基地ID',
  `task_title` VARCHAR(100) NOT NULL COMMENT '任务标题',
  `task_type` VARCHAR(30) NOT NULL COMMENT '任务类型',
  `remind_date` DATE NOT NULL COMMENT '提醒日期',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待办 1完成',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_farm_task_user_id` (`user_id`),
  KEY `idx_farm_task_base_id` (`base_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='农事任务表';

-- 采收批次表
CREATE TABLE IF NOT EXISTS `harvest_batch` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_no` VARCHAR(50) NOT NULL COMMENT '批次编号',
  `base_id` BIGINT NOT NULL COMMENT '基地ID',
  `harvest_date` DATE NOT NULL COMMENT '采收日期',
  `quantity` DECIMAL(10,2) NOT NULL COMMENT '采收产量（kg）',
  `quality_grade` VARCHAR(20) NULL COMMENT '质量等级',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_harvest_batch_base_id` (`base_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采收批次表';

-- 产品分类表
CREATE TABLE IF NOT EXISTS `product_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `cate_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT NULL DEFAULT 0 COMMENT '父级分类ID',
  `sort` INT NULL DEFAULT 0 COMMENT '排序号',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  KEY `idx_product_category_parent_id` (`parent_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品分类表';

-- 规格模板表
CREATE TABLE IF NOT EXISTS `product_spec_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `spec_name` VARCHAR(50) NOT NULL COMMENT '规格名称',
  `spec_value` VARCHAR(100) NOT NULL COMMENT '规格可选值',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_product_spec_template_category_id` (`category_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='规格模板表';

-- 产品表
CREATE TABLE IF NOT EXISTS `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '发布者ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `product_name` VARCHAR(100) NOT NULL COMMENT '产品名称',
  `spec` VARCHAR(100) NULL COMMENT '规格',
  `price` DECIMAL(10,2) NOT NULL COMMENT '销售单价',
  `images` TEXT NULL COMMENT '产品图片地址(JSON)',
  `description` TEXT NULL COMMENT '图文详情',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0下架 1上架',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上架时间',
  KEY `idx_product_user_id` (`user_id`),
  KEY `idx_product_category_id` (`category_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品表';

-- 库存表
CREATE TABLE IF NOT EXISTS `inventory` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `quantity` INT NOT NULL DEFAULT 0 COMMENT '当前库存数量',
  `warning_line` INT NULL DEFAULT 10 COMMENT '库存预警线',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY `idx_inventory_product_id` (`product_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存表';

-- 出入库记录表
CREATE TABLE IF NOT EXISTS `inventory_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `change_type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1入库 2出库',
  `quantity` INT NOT NULL COMMENT '变动数量',
  `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  KEY `idx_inventory_record_product_id` (`product_id`),
  KEY `idx_inventory_record_operator_id` (`operator_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出入库记录表';

-- 质检报告表
CREATE TABLE IF NOT EXISTS `quality_report` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `batch_no` VARCHAR(50) NOT NULL COMMENT '批次编号',
  `report_no` VARCHAR(50) NOT NULL COMMENT '检测报告编号',
  `polysaccharide` DECIMAL(8,2) NULL COMMENT '多糖含量（%）',
  `triterpene` DECIMAL(8,2) NULL COMMENT '三萜含量（%）',
  `result` TINYINT NOT NULL DEFAULT 1 COMMENT '结果：1合格 2不合格',
  `report_file` VARCHAR(255) NULL COMMENT '报告文件地址',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '出具时间',
  KEY `idx_quality_report_product_id` (`product_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='质检报告表';

-- 加工记录表
CREATE TABLE IF NOT EXISTS `process_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_id` BIGINT NOT NULL COMMENT '批次ID',
  `process_type` VARCHAR(50) NOT NULL COMMENT '加工环节',
  `process_time` DATETIME NOT NULL COMMENT '加工时间',
  `equipment` VARCHAR(100) NULL COMMENT '使用设备',
  `operator` VARCHAR(50) NULL COMMENT '责任人',
  `remark` VARCHAR(500) NULL COMMENT '备注',
  KEY `idx_process_record_batch_id` (`batch_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='加工记录表';

-- 溯源码表
CREATE TABLE IF NOT EXISTS `trace_code` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_id` BIGINT NOT NULL COMMENT '批次ID',
  `trace_code` VARCHAR(64) NOT NULL COMMENT '唯一溯源编码',
  `qr_url` VARCHAR(255) NOT NULL COMMENT '二维码图片地址',
  `scan_count` INT NULL DEFAULT 0 COMMENT '扫码查询次数',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  KEY `idx_trace_code_batch_id` (`batch_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='溯源码表';

-- 询价表
CREATE TABLE IF NOT EXISTS `inquiry` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `buyer_id` BIGINT NOT NULL COMMENT '采购商ID',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `quantity` INT NOT NULL COMMENT '意向数量',
  `expected_price` DECIMAL(10,2) NULL COMMENT '期望价格',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0询价中 1已报价 2关闭',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发起时间',
  KEY `idx_inquiry_buyer_id` (`buyer_id`),
  KEY `idx_inquiry_product_id` (`product_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='询价表';

-- 报价表
CREATE TABLE IF NOT EXISTS `inquiry_quote` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `inquiry_id` BIGINT NOT NULL COMMENT '询价ID',
  `supplier_id` BIGINT NOT NULL COMMENT '供应方ID',
  `quote_price` DECIMAL(10,2) NOT NULL COMMENT '报价单价',
  `delivery_days` INT NULL COMMENT '交货周期（天）',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1有效 2被采纳 3失效',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报价时间',
  KEY `idx_inquiry_quote_inquiry_id` (`inquiry_id`),
  KEY `idx_inquiry_quote_supplier_id` (`supplier_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报价表';

-- 购物车表
CREATE TABLE IF NOT EXISTS `cart` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '买家ID',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `add_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  KEY `idx_cart_user_id` (`user_id`),
  KEY `idx_cart_product_id` (`product_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- 订单表
CREATE TABLE IF NOT EXISTS `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号',
  `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
  `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
  `total_amount` DECIMAL(12,2) NOT NULL COMMENT '订单总金额',
  `address` VARCHAR(255) NOT NULL COMMENT '收货地址',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待付款 1待发货 2运输中 3已完成 4已关闭',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `pay_time` DATETIME NULL COMMENT '支付时间',
  KEY `idx_orders_buyer_id` (`buyer_id`),
  KEY `idx_orders_seller_id` (`seller_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS `order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `quantity` INT NOT NULL COMMENT '购买数量',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '成交单价',
  `subtotal` DECIMAL(12,2) NOT NULL COMMENT '小计金额',
  KEY `idx_order_item_order_id` (`order_id`),
  KEY `idx_order_item_product_id` (`product_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- 支付表
CREATE TABLE IF NOT EXISTS `payment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `pay_no` VARCHAR(64) NOT NULL COMMENT '支付流水号',
  `pay_method` TINYINT NOT NULL DEFAULT 1 COMMENT '方式：1微信 2支付宝',
  `amount` DECIMAL(12,2) NOT NULL COMMENT '支付金额',
  `refund_amount` DECIMAL(12,2) NULL DEFAULT 0.00 COMMENT '退款金额',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待支付 1成功 2失败 3已退款',
  `pay_time` DATETIME NULL COMMENT '支付时间',
  KEY `idx_payment_order_id` (`order_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付表';

-- 物流表
CREATE TABLE IF NOT EXISTS `logistics` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `company` VARCHAR(50) NOT NULL COMMENT '物流公司',
  `tracking_no` VARCHAR(64) NOT NULL COMMENT '运单号',
  `status` VARCHAR(50) NULL COMMENT '物流状态',
  `ship_time` DATETIME NULL COMMENT '发货时间',
  `arrive_time` DATETIME NULL COMMENT '签收时间',
  KEY `idx_logistics_order_id` (`order_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物流表';

-- 售后表
CREATE TABLE IF NOT EXISTS `after_sale` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '申请人ID',
  `type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1退货 2换货 3退款',
  `reason` VARCHAR(500) NOT NULL COMMENT '申请原因',
  `evidence` TEXT NULL COMMENT '凭证图片(JSON)',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待审 1同意 2驳回 3完成',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  KEY `idx_after_sale_order_id` (`order_id`),
  KEY `idx_after_sale_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='售后表';

-- 发票表
CREATE TABLE IF NOT EXISTS `invoice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `invoice_title` VARCHAR(100) NOT NULL COMMENT '发票抬头',
  `tax_no` VARCHAR(50) NULL COMMENT '纳税人识别号',
  `amount` DECIMAL(12,2) NOT NULL COMMENT '开票金额',
  `file_url` VARCHAR(255) NULL COMMENT '电子发票文件地址',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待开 1已开 2失败',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  KEY `idx_invoice_order_id` (`order_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='发票表';

-- 市场价格表
CREATE TABLE IF NOT EXISTS `market_price` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `product_name` VARCHAR(100) NOT NULL COMMENT '品类/规格名称',
  `price` DECIMAL(10,2) NOT NULL COMMENT '市场价',
  `unit` VARCHAR(20) NOT NULL COMMENT '计价单位',
  `market` VARCHAR(50) NULL COMMENT '市场/产地',
  `collect_date` DATE NOT NULL COMMENT '采集日期',
  KEY `idx_market_price_category_id` (`category_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='市场价格表';

-- 价格预测表
CREATE TABLE IF NOT EXISTS `price_forecast` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `forecast_date` DATE NOT NULL COMMENT '预测日期',
  `forecast_price` DECIMAL(10,2) NOT NULL COMMENT '预测价格',
  `trend` VARCHAR(20) NULL COMMENT '趋势：上涨/持平/下跌',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  KEY `idx_price_forecast_category_id` (`category_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='价格预测表';

-- 供应信息表
CREATE TABLE IF NOT EXISTS `supply_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '供应方ID',
  `product_name` VARCHAR(100) NOT NULL COMMENT '供应品类',
  `quantity` DECIMAL(10,2) NOT NULL COMMENT '可供应数量',
  `price` DECIMAL(10,2) NULL COMMENT '期望单价',
  `region` VARCHAR(50) NULL COMMENT '所在区域',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1有效 0失效',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  KEY `idx_supply_info_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='供应信息表';

-- 需求信息表
CREATE TABLE IF NOT EXISTS `demand_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '采购方ID',
  `product_name` VARCHAR(100) NOT NULL COMMENT '需求品类',
  `quantity` DECIMAL(10,2) NOT NULL COMMENT '需求数量',
  `expected_price` DECIMAL(10,2) NULL COMMENT '期望价格',
  `region` VARCHAR(50) NULL COMMENT '需求区域',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1有效 0已匹配',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  KEY `idx_demand_info_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='需求信息表';

-- 地理标志证书表
CREATE TABLE IF NOT EXISTS `gi_certificate` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `cert_no` VARCHAR(50) NOT NULL COMMENT '地理标志证书编号',
  `gi_name` VARCHAR(100) NOT NULL COMMENT '地理标志名称（丰顺灵芝·埔寨）',
  `cert_type` VARCHAR(50) NULL COMMENT '标志类型：地理标志保护产品/证明商标',
  `authority` VARCHAR(100) NULL COMMENT '发证机关',
  `cert_scope` VARCHAR(255) NULL COMMENT '核定使用范围',
  `origin_region` VARCHAR(200) NULL COMMENT '产地范围（村/镇）',
  `origin_desc` TEXT NULL COMMENT '产地环境与品质特征档案',
  `issue_date` DATE NULL COMMENT '发证日期',
  `valid_until` DATE NULL COMMENT '有效期至',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1有效 0失效',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='地理标志证书表';

-- 品牌授权企业表
CREATE TABLE IF NOT EXISTS `gi_authorized_enterprise` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `cert_id` BIGINT NOT NULL COMMENT '地理标志ID',
  `enterprise_id` BIGINT NOT NULL COMMENT '获授权企业ID',
  `auth_no` VARCHAR(50) NOT NULL COMMENT '授权编号',
  `auth_scope` VARCHAR(255) NULL COMMENT '授权产品与范围',
  `auth_start` DATE NULL COMMENT '授权起始日',
  `auth_end` DATE NULL COMMENT '授权到期日',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1有效 2暂停 3到期',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登记时间',
  KEY `idx_gi_authorized_enterprise_cert_id` (`cert_id`),
  KEY `idx_gi_authorized_enterprise_enterprise_id` (`enterprise_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品牌授权企业表';

-- 营销活动表
CREATE TABLE IF NOT EXISTS `promotion` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_name` VARCHAR(100) NOT NULL COMMENT '活动名称',
  `type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1优惠券 2满减 3秒杀',
  `rule_json` TEXT NOT NULL COMMENT '活动规则(JSON)',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0未开始 1进行中 2结束',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='营销活动表';

-- 优惠券表
CREATE TABLE IF NOT EXISTS `coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `coupon_name` VARCHAR(100) NOT NULL COMMENT '券名称',
  `discount` DECIMAL(10,2) NOT NULL COMMENT '优惠金额',
  `threshold` DECIMAL(10,2) NULL COMMENT '使用门槛',
  `valid_days` INT NULL DEFAULT 7 COMMENT '有效天数',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  KEY `idx_coupon_activity_id` (`activity_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- 用户优惠券表
CREATE TABLE IF NOT EXISTS `user_coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
  `get_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` DATETIME NULL COMMENT '使用时间',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1未用 2已用 3过期',
  KEY `idx_user_coupon_user_id` (`user_id`),
  KEY `idx_user_coupon_coupon_id` (`coupon_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- 直播表
CREATE TABLE IF NOT EXISTS `live_stream` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(100) NOT NULL COMMENT '直播标题',
  `anchor_id` BIGINT NOT NULL COMMENT '主播ID',
  `stream_url` VARCHAR(255) NULL COMMENT '直播推流/播放地址',
  `product_ids` VARCHAR(255) NULL COMMENT '挂链商品ID列表',
  `start_time` DATETIME NOT NULL COMMENT '开播时间',
  `end_time` DATETIME NULL COMMENT '结束时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0预告 1直播中 2回放',
  KEY `idx_live_stream_anchor_id` (`anchor_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='直播表';

-- 会员积分表
CREATE TABLE IF NOT EXISTS `member_points` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `total_points` INT NOT NULL DEFAULT 0 COMMENT '当前积分',
  `level` VARCHAR(20) NULL DEFAULT '普通会员' COMMENT '会员等级',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY `idx_member_points_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员积分表';

-- 积分明细表
CREATE TABLE IF NOT EXISTS `points_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `change_type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1获取 2兑换 3抵扣',
  `points` INT NOT NULL COMMENT '变动积分',
  `description` VARCHAR(200) NULL COMMENT '说明',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  KEY `idx_points_record_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分明细表';

-- 知识库表
CREATE TABLE IF NOT EXISTS `knowledge_article` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(100) NOT NULL COMMENT '文章标题',
  `category` VARCHAR(50) NOT NULL COMMENT '分类',
  `content` TEXT NOT NULL COMMENT '正文内容',
  `video_url` VARCHAR(255) NULL COMMENT '视频地址',
  `view_count` INT NULL DEFAULT 0 COMMENT '浏览量',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库表';

-- 专家表
CREATE TABLE IF NOT EXISTS `expert` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '专家姓名',
  `title` VARCHAR(50) NULL COMMENT '职称',
  `specialty` VARCHAR(100) NULL COMMENT '擅长领域',
  `phone` VARCHAR(20) NULL COMMENT '联系电话',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1在线 0离线',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专家表';

-- 咨询表
CREATE TABLE IF NOT EXISTS `consultation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '提问用户ID',
  `expert_id` BIGINT NULL COMMENT '专家ID',
  `question` TEXT NOT NULL COMMENT '问题内容',
  `answer` TEXT NULL COMMENT '专家解答',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待答 1已答',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提问时间',
  KEY `idx_consultation_user_id` (`user_id`),
  KEY `idx_consultation_expert_id` (`expert_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='咨询表';

-- 培训课程表
CREATE TABLE IF NOT EXISTS `training_course` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(100) NOT NULL COMMENT '课程名称',
  `teacher` VARCHAR(50) NULL COMMENT '授课教师',
  `course_type` TINYINT NOT NULL DEFAULT 1 COMMENT '形式：1线上 2线下',
  `start_time` DATETIME NOT NULL COMMENT '开课时间',
  `location` VARCHAR(100) NULL COMMENT '上课地点',
  `quota` INT NULL COMMENT '招生名额',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1报名中 0截止',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='培训课程表';

-- 培训报名表
CREATE TABLE IF NOT EXISTS `training_enroll` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `course_id` BIGINT NOT NULL COMMENT '课程ID',
  `user_id` BIGINT NOT NULL COMMENT '报名用户ID',
  `enroll_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `sign_status` TINYINT NOT NULL DEFAULT 0 COMMENT '签到状态：0未签 1已签',
  KEY `idx_training_enroll_course_id` (`course_id`),
  KEY `idx_training_enroll_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='培训报名表';

-- 资讯政策表
CREATE TABLE IF NOT EXISTS `info_article` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(100) NOT NULL COMMENT '资讯/政策标题',
  `article_type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1产业资讯 2政策法规',
  `category` VARCHAR(50) NULL COMMENT '内容分类',
  `content` TEXT NULL COMMENT '正文内容',
  `image_url` VARCHAR(255) NULL COMMENT '封面图片地址',
  `file_url` VARCHAR(255) NULL COMMENT '附件下载地址（政策文件）',
  `publish_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1发布 0草稿',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资讯政策表';

-- 质量抽检表
CREATE TABLE IF NOT EXISTS `quality_check` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_id` BIGINT NOT NULL COMMENT '被抽检批次ID',
  `checker_id` BIGINT NOT NULL COMMENT '抽检人ID',
  `check_date` DATE NOT NULL COMMENT '抽检日期',
  `result` TINYINT NOT NULL DEFAULT 1 COMMENT '结果：1合格 2不合格',
  `report` TEXT NULL COMMENT '抽检报告说明',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1已处理 0待处理',
  KEY `idx_quality_check_batch_id` (`batch_id`),
  KEY `idx_quality_check_checker_id` (`checker_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='质量抽检表';

-- 评价表
CREATE TABLE IF NOT EXISTS `review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '评价用户ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `rating` TINYINT NOT NULL DEFAULT 5 COMMENT '评分1-5星',
  `content` VARCHAR(500) NULL COMMENT '评价内容',
  `images` TEXT NULL COMMENT '晒单图片(JSON)',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0待审 1显示 2隐藏',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  KEY `idx_review_user_id` (`user_id`),
  KEY `idx_review_order_id` (`order_id`),
  KEY `idx_review_product_id` (`product_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- 投诉表
CREATE TABLE IF NOT EXISTS `complaint` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '投诉人ID',
  `target_type` TINYINT NOT NULL DEFAULT 1 COMMENT '对象类型：1商品 2订单 3用户',
  `target_id` BIGINT NOT NULL COMMENT '被投诉对象ID',
  `content` TEXT NOT NULL COMMENT '投诉内容',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待处理 1处理中 2已办结',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '投诉时间',
  KEY `idx_complaint_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投诉表';

-- 消息表
CREATE TABLE IF NOT EXISTS `message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
  `title` VARCHAR(100) NOT NULL COMMENT '消息标题',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `msg_type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1订单 2审核 3提醒 4系统',
  `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0否 1是',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  KEY `idx_message_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

-- 系统日志表
CREATE TABLE IF NOT EXISTS `sys_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NULL COMMENT '操作人ID',
  `operation` VARCHAR(100) NOT NULL COMMENT '操作内容',
  `module` VARCHAR(50) NULL COMMENT '所属模块',
  `ip` VARCHAR(50) NULL COMMENT '操作IP',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  KEY `idx_sys_log_user_id` (`user_id`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统日志表';

-- 备份记录表
CREATE TABLE IF NOT EXISTS `sys_backup` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `backup_name` VARCHAR(100) NOT NULL COMMENT '备份名称',
  `backup_path` VARCHAR(255) NOT NULL COMMENT '备份文件存储路径',
  `backup_size` BIGINT NULL COMMENT '备份大小（字节）',
  `backup_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '备份时间',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1成功 0失败',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备份记录表';

SET FOREIGN_KEY_CHECKS = 1;
