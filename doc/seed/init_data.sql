-- 埔芝云初始化数据
-- 依赖：先执行 doc/init.sql
-- 默认密码均为：123456（BCrypt）
-- 可重复执行（INSERT IGNORE / 固定主键）

SET NAMES utf8mb4;
USE `puzhi_cloud`;

SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 角色
-- ----------------------------
INSERT IGNORE INTO `sys_role` (`id`, `role_name`, `role_code`, `description`, `create_time`) VALUES
(1, '系统管理员', 'ADMIN', '平台后台管理', NOW()),
(2, '种植户', 'FARMER', '灵芝种植户', NOW()),
(3, '企业', 'ENTERPRISE', '加工/销售企业', NOW()),
(4, '采购商', 'BUYER', '批量采购商', NOW()),
(5, '消费者', 'CONSUMER', '普通消费者', NOW()),
(6, '农技专家', 'EXPERT', '农技咨询专家', NOW()),
(7, '政府监管', 'REGULATOR', '质量与产业监管', NOW());

-- ----------------------------
-- 权限（菜单示例）
-- ----------------------------
INSERT IGNORE INTO `sys_permission` (`id`, `perm_name`, `perm_code`, `menu_url`, `perm_type`, `parent_id`) VALUES
(1, '系统管理', 'system', '/system', 1, 0),
(2, '用户管理', 'system:user', '/system/user', 1, 1),
(3, '角色权限', 'system:role', '/system/role', 1, 1),
(4, '种植管理', 'plant', '/plant', 1, 0),
(5, '基地档案', 'plant:base', '/plant/base', 1, 4),
(6, '产品供应链', 'product', '/product', 1, 0),
(7, '产品管理', 'product:list', '/product/list', 1, 6),
(8, '交易中心', 'trade', '/trade', 1, 0),
(9, '订单管理', 'trade:order', '/trade/order', 1, 8),
(10, '农技服务', 'agri', '/agri', 1, 0),
(11, '知识库', 'agri:knowledge', '/agri/knowledge', 1, 10),
(12, '资讯内容', 'info', '/info', 1, 0),
(13, '监管驾驶舱', 'monitor', '/monitor', 1, 0);

-- 管理员拥有全部权限；种植户/企业/采购商/消费者/专家给基础权限
INSERT IGNORE INTO `sys_role_permission` (`id`, `role_id`, `permission_id`) VALUES
(1, 1, 1), (2, 1, 2), (3, 1, 3), (4, 1, 4), (5, 1, 5),
(6, 1, 6), (7, 1, 7), (8, 1, 8), (9, 1, 9), (10, 1, 10),
(11, 1, 11), (12, 1, 12), (13, 1, 13),
(14, 2, 4), (15, 2, 5), (16, 2, 10), (17, 2, 11), (18, 2, 12),
(19, 3, 6), (20, 3, 7), (21, 3, 8), (22, 3, 9), (23, 3, 12),
(24, 4, 8), (25, 4, 9), (26, 4, 12),
(27, 5, 8), (28, 5, 12),
(29, 6, 10), (30, 6, 11), (31, 6, 12),
(32, 7, 13), (33, 7, 12);

-- ----------------------------
-- 用户（密码：123456）
-- hash = $2b$10$hsVs.0Kcqme3ZRMY32f4IuFsHJ9nLVBoGJkvPMgPMagXanvwn6G/y
-- ----------------------------
INSERT IGNORE INTO `sys_user`
(`id`, `username`, `phone`, `password_hash`, `real_name`, `credit_score`, `credit_level`, `status`, `create_time`) VALUES
(1, 'admin', '13800000001', '$2b$10$hsVs.0Kcqme3ZRMY32f4IuFsHJ9nLVBoGJkvPMgPMagXanvwn6G/y', '系统管理员', 100.00, 'A', 1, NOW()),
(2, 'farmer01', '13800000002', '$2b$10$hsVs.0Kcqme3ZRMY32f4IuFsHJ9nLVBoGJkvPMgPMagXanvwn6G/y', '张种植', 98.50, 'A', 1, NOW()),
(3, 'enterprise01', '13800000003', '$2b$10$hsVs.0Kcqme3ZRMY32f4IuFsHJ9nLVBoGJkvPMgPMagXanvwn6G/y', '埔芝企业', 97.00, 'A', 1, NOW()),
(4, 'buyer01', '13800000004', '$2b$10$hsVs.0Kcqme3ZRMY32f4IuFsHJ9nLVBoGJkvPMgPMagXanvwn6G/y', '李采购', 96.00, 'A', 1, NOW()),
(5, 'consumer01', '13800000005', '$2b$10$hsVs.0Kcqme3ZRMY32f4IuFsHJ9nLVBoGJkvPMgPMagXanvwn6G/y', '王消费者', 95.00, 'A', 1, NOW()),
(6, 'expert01', '13800000006', '$2b$10$hsVs.0Kcqme3ZRMY32f4IuFsHJ9nLVBoGJkvPMgPMagXanvwn6G/y', '陈专家', 99.00, 'A', 1, NOW()),
(7, 'regulator01', '13800000007', '$2b$10$hsVs.0Kcqme3ZRMY32f4IuFsHJ9nLVBoGJkvPMgPMagXanvwn6G/y', '赵监管', 100.00, 'A', 1, NOW());

-- 用户角色关联：默认每个种子账号一个角色；farmer01 额外演示"一人多角色"（同时是采购商）
INSERT IGNORE INTO `sys_user_role` (`id`, `user_id`, `role_id`, `create_time`) VALUES
(1, 1, 1, NOW()),
(2, 2, 2, NOW()),
(3, 2, 4, NOW()),
(4, 3, 3, NOW()),
(5, 4, 4, NOW()),
(6, 5, 5, NOW()),
(7, 6, 6, NOW()),
(8, 7, 7, NOW());

-- ----------------------------
-- 实名认证
-- ----------------------------
INSERT IGNORE INTO `user_certification`
(`id`, `user_id`, `cert_type`, `id_card`, `business_license`, `base_proof`, `status`, `reviewer_id`, `review_time`, `remark`) VALUES
(1, 2, 1, '441423199001011234', NULL, '/files/base-proof-farmer01.jpg', 1, 1, NOW(), '种植户认证通过'),
(2, 3, 2, NULL, '/files/license-enterprise01.jpg', NULL, 1, 1, NOW(), '企业认证通过');

-- ----------------------------
-- 种植与产业主链样例
-- ----------------------------
INSERT IGNORE INTO `plant_base`
(`id`, `user_id`, `base_name`, `location`, `area`, `altitude`, `soil_type`, `longitude`, `latitude`, `create_time`) VALUES
(1, 2, '埔寨赤芝一号基地', '梅州市丰顺县埔寨镇', 12.50, 320, '砂壤土', 116.181000, 23.740000, NOW()),
(2, 2, '埔寨紫芝示范棚', '梅州市丰顺县埔寨镇示范园', 6.80, 280, '黄壤', 116.185000, 23.745000, NOW());

INSERT IGNORE INTO `farm_log`
(`id`, `base_id`, `user_id`, `log_type`, `content`, `operate_time`, `images`, `create_time`) VALUES
(1, 1, 2, '播种', '完成赤芝菌棒接种，共 2000 棒', DATE_SUB(NOW(), INTERVAL 40 DAY), NULL, NOW()),
(2, 1, 2, '灌溉', '滴灌补水 30 分钟，棚内湿度维持 80%', DATE_SUB(NOW(), INTERVAL 3 DAY), NULL, NOW()),
(3, 1, 2, '施肥', '施用有机肥 50kg', DATE_SUB(NOW(), INTERVAL 1 DAY), NULL, NOW());

INSERT IGNORE INTO `env_monitor`
(`id`, `base_id`, `temperature`, `humidity`, `soil_moisture`, `light_intensity`, `warning_status`, `record_time`) VALUES
(1, 1, 26.50, 82.00, 45.00, 1200.00, 0, NOW()),
(2, 1, 31.20, 88.00, 40.00, 1500.00, 1, DATE_SUB(NOW(), INTERVAL 2 HOUR));

INSERT IGNORE INTO `farm_task`
(`id`, `user_id`, `base_id`, `task_title`, `task_type`, `remind_date`, `status`, `create_time`) VALUES
(1, 2, 1, '通风降温', '通风', CURDATE(), 0, NOW()),
(2, 2, 1, '采收前巡检', '巡检', DATE_ADD(CURDATE(), INTERVAL 2 DAY), 0, NOW());

INSERT IGNORE INTO `harvest_batch`
(`id`, `batch_no`, `base_id`, `harvest_date`, `quantity`, `quality_grade`, `create_time`) VALUES
(1, 'HB20261218001', 1, CURDATE(), 320.50, '一级', NOW()),
(2, 'HB20261218002', 2, DATE_SUB(CURDATE(), INTERVAL 7 DAY), 180.00, '二级', NOW());

INSERT IGNORE INTO `product_category` (`id`, `cate_name`, `parent_id`, `sort`, `status`) VALUES
(1, '灵芝整菇', 0, 1, 1),
(2, '赤芝', 1, 1, 1),
(3, '紫芝', 1, 2, 1),
(4, '孢子粉', 0, 2, 1),
(5, '破壁孢子粉', 4, 1, 1);

INSERT IGNORE INTO `product_spec_template` (`id`, `category_id`, `spec_name`, `spec_value`, `create_time`) VALUES
(1, 2, '等级', '特级,一级,二级', NOW()),
(2, 2, '包装', '250g,500g,1kg', NOW()),
(3, 5, '规格', '100g,250g,500g', NOW());

INSERT IGNORE INTO `product`
(`id`, `user_id`, `category_id`, `product_name`, `spec`, `price`, `images`, `description`, `status`, `create_time`) VALUES
(1, 3, 2, '埔寨赤芝整菇', '一级/500g', 128.00, '["/img/product/chizhi.jpg"]', '丰顺埔寨赤芝，多糖含量稳定', 1, NOW()),
(2, 3, 5, '埔芝破壁孢子粉', '250g/罐', 198.00, '["/img/product/spore.jpg"]', '破壁工艺，便于吸收', 1, NOW()),
(3, 2, 3, '紫芝鲜品', '一级/1kg', 96.00, '["/img/product/zizhi.jpg"]', '基地直供紫芝鲜品', 1, NOW());

INSERT IGNORE INTO `inventory` (`id`, `product_id`, `quantity`, `warning_line`, `update_time`) VALUES
(1, 1, 500, 50, NOW()),
(2, 2, 300, 30, NOW()),
(3, 3, 80, 20, NOW());

INSERT IGNORE INTO `inventory_record`
(`id`, `product_id`, `change_type`, `quantity`, `operator_id`, `create_time`) VALUES
(1, 1, 1, 500, 3, NOW()),
(2, 2, 1, 300, 3, NOW()),
(3, 3, 1, 80, 2, NOW());

INSERT IGNORE INTO `quality_report`
(`id`, `product_id`, `batch_no`, `report_no`, `polysaccharide`, `triterpene`, `result`, `report_file`, `create_time`) VALUES
(1, 1, 'HB20261218001', 'QR-2026-001', 1.85, 0.62, 1, '/files/qr-2026-001.pdf', NOW()),
(2, 2, 'HB20261218002', 'QR-2026-002', 2.10, 0.71, 1, '/files/qr-2026-002.pdf', NOW());

INSERT IGNORE INTO `process_record`
(`id`, `batch_id`, `process_type`, `process_time`, `equipment`, `operator`, `remark`) VALUES
(1, 1, '烘干', DATE_SUB(NOW(), INTERVAL 1 DAY), '热风干燥机-01', '阿林', '温度 55℃'),
(2, 1, '切片', NOW(), '切片机-02', '阿强', NULL);

INSERT IGNORE INTO `trace_code`
(`id`, `batch_id`, `trace_code`, `qr_url`, `scan_count`, `create_time`) VALUES
(1, 1, 'PZTRACE20261218001', '/qr/PZTRACE20261218001.png', 12, NOW()),
(2, 2, 'PZTRACE20261218002', '/qr/PZTRACE20261218002.png', 5, NOW());

INSERT IGNORE INTO `market_price`
(`id`, `category_id`, `product_name`, `price`, `unit`, `market`, `collect_date`) VALUES
(1, 2, '赤芝一级', 118.00, '元/斤', '埔寨产地', CURDATE()),
(2, 5, '破壁孢子粉', 180.00, '元/斤', '梅州批发', CURDATE());

INSERT IGNORE INTO `price_forecast`
(`id`, `category_id`, `forecast_date`, `forecast_price`, `trend`, `create_time`) VALUES
(1, 2, DATE_ADD(CURDATE(), INTERVAL 7 DAY), 120.00, '上涨', NOW()),
(2, 5, DATE_ADD(CURDATE(), INTERVAL 7 DAY), 178.00, '持平', NOW());

INSERT IGNORE INTO `supply_info`
(`id`, `user_id`, `product_name`, `quantity`, `price`, `region`, `status`, `create_time`) VALUES
(1, 2, '赤芝一级', 500.00, 110.00, '丰顺埔寨', 1, NOW()),
(2, 3, '破壁孢子粉', 200.00, 170.00, '丰顺埔寨', 1, NOW());

INSERT IGNORE INTO `demand_info`
(`id`, `user_id`, `product_name`, `quantity`, `expected_price`, `region`, `status`, `create_time`) VALUES
(1, 4, '赤芝一级', 300.00, 115.00, '广州', 1, NOW()),
(2, 5, '破壁孢子粉', 20.00, 190.00, '深圳', 1, NOW());

INSERT IGNORE INTO `quality_check`
(`id`, `batch_id`, `checker_id`, `check_date`, `result`, `report`, `status`) VALUES
(1, 1, 7, CURDATE(), 1, '抽检合格，农残未超标', 1);

-- ----------------------------
-- 交易与营销样例
-- ----------------------------
INSERT IGNORE INTO `inquiry`
(`id`, `buyer_id`, `product_id`, `quantity`, `expected_price`, `status`, `create_time`) VALUES
(1, 4, 1, 200, 115.00, 1, NOW());

INSERT IGNORE INTO `inquiry_quote`
(`id`, `inquiry_id`, `supplier_id`, `quote_price`, `delivery_days`, `status`, `create_time`) VALUES
(1, 1, 3, 118.00, 7, 1, NOW()),
(2, 1, 2, 116.00, 10, 1, NOW());

INSERT IGNORE INTO `cart` (`id`, `user_id`, `product_id`, `quantity`, `add_time`) VALUES
(1, 5, 2, 2, NOW()),
(2, 5, 1, 1, NOW());

INSERT IGNORE INTO `orders`
(`id`, `order_no`, `buyer_id`, `seller_id`, `total_amount`, `address`, `status`, `create_time`, `pay_time`) VALUES
(1, 'PO202612180001', 5, 3, 396.00, '广东省深圳市南山区科技园路 1 号', 1, NOW(), NOW()),
(2, 'PO202612180002', 4, 3, 1280.00, '广东省广州市天河区体育西路 100 号', 0, NOW(), NULL);

INSERT IGNORE INTO `order_item`
(`id`, `order_id`, `product_id`, `quantity`, `unit_price`, `subtotal`) VALUES
(1, 1, 2, 2, 198.00, 396.00),
(2, 2, 1, 10, 128.00, 1280.00);

INSERT IGNORE INTO `payment`
(`id`, `order_id`, `pay_no`, `pay_method`, `amount`, `refund_amount`, `status`, `pay_time`) VALUES
(1, 1, 'PAY202612180001', 1, 396.00, 0.00, 1, NOW());

INSERT IGNORE INTO `logistics`
(`id`, `order_id`, `company`, `tracking_no`, `status`, `ship_time`, `arrive_time`) VALUES
(1, 1, '顺丰速运', 'SF1234567890', '运输中', NOW(), NULL);

INSERT IGNORE INTO `gi_certificate`
(`id`, `cert_no`, `gi_name`, `cert_type`, `authority`, `cert_scope`, `origin_region`, `origin_desc`, `issue_date`, `valid_until`, `status`, `create_time`) VALUES
(1, 'GI-FS-PZ-001', '丰顺灵芝·埔寨', '地理标志保护产品', '国家知识产权局', '赤芝、孢子粉', '丰顺县埔寨镇', '亚热带山地气候，昼夜温差大，适宜灵芝生长', '2024-06-01', '2029-06-01', 1, NOW());

INSERT IGNORE INTO `gi_authorized_enterprise`
(`id`, `cert_id`, `enterprise_id`, `auth_no`, `auth_scope`, `auth_start`, `auth_end`, `status`, `create_time`) VALUES
(1, 1, 3, 'AUTH-2026-001', '埔芝破壁孢子粉', DATE_SUB(CURDATE(), INTERVAL 180 DAY), DATE_ADD(CURDATE(), INTERVAL 730 DAY), 1, NOW());

INSERT IGNORE INTO `promotion`
(`id`, `activity_name`, `type`, `rule_json`, `start_time`, `end_time`, `status`) VALUES
(1, '新客满减', 2, '{"threshold":200,"discount":20}', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
(2, '孢子粉优惠券', 1, '{"couponIds":[1]}', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY), 1);

INSERT IGNORE INTO `coupon`
(`id`, `activity_id`, `coupon_name`, `discount`, `threshold`, `valid_days`, `status`) VALUES
(1, 2, '满150减20', 20.00, 150.00, 15, 1);

INSERT IGNORE INTO `user_coupon`
(`id`, `user_id`, `coupon_id`, `get_time`, `use_time`, `status`) VALUES
(1, 5, 1, NOW(), NULL, 1);

INSERT IGNORE INTO `live_stream`
(`id`, `title`, `anchor_id`, `stream_url`, `product_ids`, `start_time`, `end_time`, `status`) VALUES
(1, '埔芝孢子粉专场', 3, 'https://live.example.com/room/1', '1,2', DATE_ADD(NOW(), INTERVAL 1 DAY), NULL, 0);

INSERT IGNORE INTO `member_points` (`id`, `user_id`, `total_points`, `level`, `update_time`) VALUES
(1, 5, 260, '银卡会员', NOW());

INSERT IGNORE INTO `points_record`
(`id`, `user_id`, `change_type`, `points`, `description`, `create_time`) VALUES
(1, 5, 1, 260, '下单消费赠送', NOW());

-- ----------------------------
-- 社区与内容样例
-- ----------------------------
INSERT IGNORE INTO `knowledge_article`
(`id`, `title`, `category`, `content`, `video_url`, `view_count`, `create_time`) VALUES
(1, '赤芝出芝期温湿度管理', '栽培技术', '出芝期建议温度 24-28℃，空气湿度 80%-90%。', NULL, 128, NOW()),
(2, '灵芝病虫害绿色防治要点', '病虫害', '优先物理与生物防治，严格控制用药间隔。', NULL, 86, NOW());

INSERT IGNORE INTO `expert`
(`id`, `name`, `title`, `specialty`, `phone`, `status`) VALUES
(1, '陈专家', '高级农艺师', '灵芝栽培与病虫害', '13800000006', 1),
(2, '林老师', '农技推广员', '设施农业与环境监测', '13800000016', 1);

INSERT IGNORE INTO `consultation`
(`id`, `user_id`, `expert_id`, `question`, `answer`, `status`, `create_time`) VALUES
(1, 2, 1, '棚内湿度偏高容易烂芝，如何处理？', '加强通风，适当降低喷水频率，并检查排水。', 1, NOW());

INSERT IGNORE INTO `training_course`
(`id`, `title`, `teacher`, `course_type`, `start_time`, `location`, `quota`, `status`) VALUES
(1, '灵芝绿色种植培训班', '陈专家', 2, DATE_ADD(NOW(), INTERVAL 10 DAY), '埔寨镇农技站', 40, 1),
(2, '线上孢子粉加工工艺公开课', '林老师', 1, DATE_ADD(NOW(), INTERVAL 5 DAY), '线上直播', 200, 1);

INSERT IGNORE INTO `training_enroll`
(`id`, `course_id`, `user_id`, `enroll_time`, `sign_status`) VALUES
(1, 1, 2, NOW(), 0);

INSERT IGNORE INTO `info_article`
(`id`, `title`, `article_type`, `category`, `content`, `image_url`, `file_url`, `publish_time`, `status`) VALUES
(1, '丰顺灵芝产业高质量发展动态', 1, '产业新闻', '埔寨镇持续推进灵芝标准化种植与品牌建设。', '/img/info/news1.jpg', NULL, NOW(), 1),
(2, '地理标志产品保护管理办法（摘要）', 2, '政策法规', '规范地理标志使用与授权管理，维护品牌公信力。', NULL, '/files/policy-gi.pdf', NOW(), 1);

INSERT IGNORE INTO `review`
(`id`, `user_id`, `order_id`, `product_id`, `rating`, `content`, `images`, `status`, `create_time`) VALUES
(1, 5, 1, 2, 5, '孢子粉品质不错，包装完整。', NULL, 1, NOW());

INSERT IGNORE INTO `complaint`
(`id`, `user_id`, `target_type`, `target_id`, `content`, `status`, `create_time`) VALUES
(1, 5, 1, 3, '物流时效偏慢，希望改进。', 1, NOW());

INSERT IGNORE INTO `message`
(`id`, `user_id`, `title`, `content`, `msg_type`, `is_read`, `create_time`) VALUES
(1, 2, '认证通过通知', '您的种植户实名认证已通过。', 2, 0, NOW()),
(2, 5, '订单支付成功', '订单 PO202612180001 已支付成功。', 1, 0, NOW()),
(3, 3, '新询价提醒', '采购商对赤芝整菇发起询价。', 3, 0, NOW());

INSERT IGNORE INTO `sys_log`
(`id`, `user_id`, `operation`, `module`, `ip`, `create_time`) VALUES
(1, 1, '初始化系统数据', '系统管理', '127.0.0.1', NOW()),
(2, 5, '用户登录', '用户认证', '127.0.0.1', NOW());

INSERT IGNORE INTO `sys_backup`
(`id`, `backup_name`, `backup_path`, `backup_size`, `backup_time`, `status`) VALUES
(1, 'init-baseline', '/backup/puzhi_cloud_init.sql', 204800, NOW(), 1);

SET FOREIGN_KEY_CHECKS = 1;

-- 完成
SELECT 'seed data loaded' AS message;
