-- 旅行者APP数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS traveler DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE traveler;

-- 用户信息表
CREATE TABLE IF NOT EXISTS user_info (
    id BIGINT AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    status TINYINT DEFAULT 0 COMMENT '状态（0-正常，1-禁用）',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色（USER-普通用户，ADMIN-管理员）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记（0-未删除，1-已删除）',
    version INT DEFAULT 0 COMMENT '版本号（乐观锁）',
    PRIMARY KEY (id),
    UNIQUE KEY uk_phone (phone),
    UNIQUE KEY uk_username (username),
    KEY idx_status (status),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 景区表
CREATE TABLE IF NOT EXISTS scenic_spot (
    id BIGINT AUTO_INCREMENT COMMENT '景区ID',
    name VARCHAR(100) NOT NULL COMMENT '景区名称',
    description TEXT NOT NULL COMMENT '景区描述',
    image_url VARCHAR(255) DEFAULT NULL COMMENT '景区图片',
    address VARCHAR(200) NOT NULL COMMENT '地址',
    longitude DECIMAL(10,7) COMMENT '经度',
    latitude DECIMAL(10,7) COMMENT '纬度',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    open_time VARCHAR(100) DEFAULT NULL COMMENT '开放时间',
    ticket_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '门票价格',
    max_capacity INT DEFAULT 0 COMMENT '最大承载量',
    current_visitors INT DEFAULT 0 COMMENT '当前客流',
    status TINYINT DEFAULT 0 COMMENT '状态（0-开放，1-关闭）',
    user_id BIGINT NOT NULL COMMENT '创建者ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记（0-未删除，1-已删除）',
    version INT DEFAULT 0 COMMENT '版本号（乐观锁）',
    PRIMARY KEY (id),
    KEY idx_status (status),
    KEY idx_user_id (user_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区表';

-- 景区路线表
CREATE TABLE IF NOT EXISTS scenic_spot_route (
    id BIGINT AUTO_INCREMENT COMMENT '路线ID',
    scenic_id BIGINT NOT NULL COMMENT '景区ID',
    route_name VARCHAR(100) NOT NULL COMMENT '路线名称',
    route_desc TEXT COMMENT '路线描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (id),
    KEY idx_scenic_id (scenic_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区路线表';

-- 用户收藏表
CREATE TABLE IF NOT EXISTS user_favorite (
    id BIGINT AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    scenic_id BIGINT NOT NULL COMMENT '景区ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_scenic (user_id, scenic_id),
    KEY idx_user_id (user_id),
    KEY idx_scenic_id (scenic_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- 社交动态表
CREATE TABLE IF NOT EXISTS post (
    id BIGINT AUTO_INCREMENT COMMENT '动态ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    scenic_id BIGINT DEFAULT NULL COMMENT '景区ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    image_urls TEXT COMMENT '图片URLs（JSON）',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    status TINYINT DEFAULT 0 COMMENT '状态（0-正常，1-删除）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_scenic_id (scenic_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社交动态表';

-- 评论表
CREATE TABLE IF NOT EXISTS comment (
    id BIGINT AUTO_INCREMENT COMMENT '评论ID',
    post_id BIGINT NOT NULL COMMENT '动态ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    content TEXT NOT NULL COMMENT '评论内容',
    parent_id BIGINT DEFAULT NULL COMMENT '父评论ID',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_post_id (post_id),
    KEY idx_user_id (user_id),
    KEY idx_parent_id (parent_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 点赞表
CREATE TABLE IF NOT EXISTS post_like (
    id BIGINT AUTO_INCREMENT COMMENT '点赞ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    post_id BIGINT NOT NULL COMMENT '动态ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_post (user_id, post_id),
    KEY idx_user_id (user_id),
    KEY idx_post_id (post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞表';

-- 求助表
CREATE TABLE IF NOT EXISTS help (
    id BIGINT AUTO_INCREMENT COMMENT '求助ID',
    user_id BIGINT NOT NULL COMMENT '求助者ID',
    scenic_id BIGINT DEFAULT NULL COMMENT '景区ID',
    title VARCHAR(100) NOT NULL COMMENT '求助标题',
    content TEXT NOT NULL COMMENT '求助内容',
    status TINYINT DEFAULT 0 COMMENT '状态（0-求助中，1-已解决）',
    solved_user_id BIGINT DEFAULT NULL COMMENT '解决者ID',
    solved_time DATETIME DEFAULT NULL COMMENT '解决时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_scenic_id (scenic_id),
    KEY idx_status (status),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求助表';

-- 求助回答表
CREATE TABLE IF NOT EXISTS help_answer (
    id BIGINT AUTO_INCREMENT COMMENT '回答ID',
    help_id BIGINT NOT NULL COMMENT '求助ID',
    user_id BIGINT NOT NULL COMMENT '回答者ID',
    content TEXT NOT NULL COMMENT '回答内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_help_id (help_id),
    KEY idx_user_id (user_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求助回答表';

-- 商家信息表
CREATE TABLE IF NOT EXISTS merchant (
    id BIGINT AUTO_INCREMENT COMMENT '商家ID',
    name VARCHAR(100) NOT NULL COMMENT '商家名称',
    description TEXT COMMENT '商家描述',
    address VARCHAR(200) NOT NULL COMMENT '地址',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    status TINYINT DEFAULT 0 COMMENT '状态（0-正常，1-禁用）',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家信息表';

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    id BIGINT AUTO_INCREMENT COMMENT '商品ID',
    merchant_id BIGINT NOT NULL COMMENT '商家ID',
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    description TEXT COMMENT '商品描述',
    image_url VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    stock INT DEFAULT 0 COMMENT '库存',
    status TINYINT DEFAULT 0 COMMENT '状态（0-上架，1-下架）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (id),
    KEY idx_merchant_id (merchant_id),
    KEY idx_status (status),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 订单表
CREATE TABLE IF NOT EXISTS order_info (
    id BIGINT AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    merchant_id BIGINT NOT NULL COMMENT '商家ID',
    quantity INT DEFAULT 1 COMMENT '数量',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    status TINYINT DEFAULT 0 COMMENT '状态（0-待支付，1-已支付，2-已取消）',
    payment_time DATETIME DEFAULT NULL COMMENT '支付时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id),
    KEY idx_merchant_id (merchant_id),
    KEY idx_status (status),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 旅游路线表
CREATE TABLE IF NOT EXISTS travel_route (
    id BIGINT AUTO_INCREMENT COMMENT '路线ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(100) NOT NULL COMMENT '路线名称',
    description TEXT COMMENT '路线描述',
    days INT NOT NULL DEFAULT 1 COMMENT '路线天数',
    travel_date DATE DEFAULT NULL COMMENT '出行日期',
    budget DECIMAL(10,2) DEFAULT 0.00 COMMENT '预算金额',
    type VARCHAR(20) NOT NULL DEFAULT 'SELF' COMMENT '路线类型',
    is_public TINYINT NOT NULL DEFAULT 0 COMMENT '是否公开',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0-规划中，1-进行中，2-已完成）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_public (is_public),
    KEY idx_travel_date (travel_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旅游路线表';

-- 路线节点表
CREATE TABLE IF NOT EXISTS route_node (
    id BIGINT AUTO_INCREMENT COMMENT '节点ID',
    route_id BIGINT NOT NULL COMMENT '路线ID',
    sequence INT NOT NULL COMMENT '节点序号',
    scenic_id BIGINT DEFAULT NULL COMMENT '景区ID',
    name VARCHAR(100) NOT NULL COMMENT '节点名称',
    arrive_time TIME DEFAULT NULL COMMENT '到达时间',
    leave_time TIME DEFAULT NULL COMMENT '离开时间',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_route_id (route_id),
    KEY idx_sequence (route_id, sequence),
    KEY idx_scenic_id (scenic_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='路线节点表';

-- 用户关注表
CREATE TABLE IF NOT EXISTS user_follow (
    id BIGINT AUTO_INCREMENT COMMENT '关注ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    follow_user_id BIGINT NOT NULL COMMENT '被关注用户ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_follow (user_id, follow_user_id),
    KEY idx_user_id (user_id),
    KEY idx_follow_user_id (follow_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注表';

-- 住宿表
CREATE TABLE IF NOT EXISTS accommodation (
    id BIGINT AUTO_INCREMENT COMMENT '住宿ID',
    name VARCHAR(100) NOT NULL COMMENT '名称',
    type VARCHAR(20) NOT NULL COMMENT '类型',
    address VARCHAR(255) NOT NULL COMMENT '地址',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    longitude DECIMAL(10,6) COMMENT '经度',
    latitude DECIMAL(10,6) COMMENT '纬度',
    images TEXT COMMENT '图片JSON',
    description TEXT COMMENT '描述',
    min_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低价',
    max_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '最高价',
    rating DECIMAL(3,2) DEFAULT 0.00 COMMENT '评分',
    rating_count INT DEFAULT 0 COMMENT '评分人数',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    facilities TEXT COMMENT '设施JSON',
    merchant_id BIGINT DEFAULT NULL COMMENT '商家ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_city (city),
    KEY idx_type (type),
    KEY idx_merchant_id (merchant_id),
    KEY idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='住宿表';

-- 餐饮表
CREATE TABLE IF NOT EXISTS restaurant (
    id BIGINT AUTO_INCREMENT COMMENT '餐饮ID',
    name VARCHAR(100) NOT NULL COMMENT '名称',
    type VARCHAR(20) NOT NULL COMMENT '类型',
    address VARCHAR(255) NOT NULL COMMENT '地址',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    longitude DECIMAL(10,6) COMMENT '经度',
    latitude DECIMAL(10,6) COMMENT '纬度',
    images TEXT COMMENT '图片JSON',
    description TEXT COMMENT '描述',
    avg_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '人均消费',
    rating DECIMAL(3,2) DEFAULT 0.00 COMMENT '评分',
    rating_count INT DEFAULT 0 COMMENT '评分人数',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    open_time VARCHAR(100) DEFAULT NULL COMMENT '营业时间',
    special_dishes TEXT COMMENT '特色菜品JSON',
    merchant_id BIGINT DEFAULT NULL COMMENT '商家ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_city (city),
    KEY idx_type (type),
    KEY idx_merchant_id (merchant_id),
    KEY idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐饮表';

-- 反馈表
CREATE TABLE IF NOT EXISTS feedback (
    id BIGINT AUTO_INCREMENT COMMENT '反馈ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    type VARCHAR(20) NOT NULL COMMENT '反馈类型',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    status TINYINT DEFAULT 0 COMMENT '状态（0-待处理，1-处理中，2-已完成）',
    reply_content TEXT COMMENT '回复内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_type (type),
    KEY idx_status (status),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='反馈表';

-- 初始化管理员账号
INSERT INTO user_info (username, phone, password, status, role, created_at)
VALUES ('admin', '13800138000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYITi', 0, 'ADMIN', NOW())
ON DUPLICATE KEY UPDATE username = username;

-- 添加示例数据
INSERT INTO scenic_spot (name, description, image_url, address, ticket_price, max_capacity, user_id, created_at)
VALUES
('黄山', '黄山风景区位于安徽省南部黄山市境内，是著名的山岳风景区', 'https://example.com/huangshan.jpg', '安徽省黄山市黄山区', 230.00, 30000, 1, NOW()),
('西湖', '杭州西湖，位于浙江省杭州市西面，是中国大陆首批国家重点风景名胜区', 'https://example.com/xihu.jpg', '浙江省杭州市西湖区', 0.00, 50000, 1, NOW()),
('故宫', '故宫旧称紫禁城，位于北京中轴线的中心，是中国古代宫廷建筑之精华', 'https://example.com/gugong.jpg', '北京市东城区', 60.00, 80000, 1, NOW());