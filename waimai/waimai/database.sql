-- 创建数据库
CREATE DATABASE IF NOT EXISTS waimai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE waimai;

-- 角色表（只有买家和卖家两种角色）
CREATE TABLE IF NOT EXISTS role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称：BUYER-买家，SELLER-卖家',
    description VARCHAR(255) COMMENT '角色描述'
);

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    phone VARCHAR(20),
    address VARCHAR(255),
    hometown VARCHAR(100),
    taste_preference VARCHAR(500) COMMENT '口味偏好，多个口味用逗号分隔，如：辣，甜，咸',
    status INT DEFAULT 1 COMMENT '状态：0-禁用或新注册商家待店铺审核；1-启用；商家在管理员审核通过店铺后由程序置为1',
    rider_audit_status INT DEFAULT NULL COMMENT '骑手入驻审核：0待审1通过2拒绝；非骑手为NULL',
    rider_lat DOUBLE COMMENT '骑手最近一次上报纬度',
    rider_lng DOUBLE COMMENT '骑手最近一次上报经度',
    rider_loc_time DATETIME COMMENT '骑手位置上报时间',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
);

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES role(id) ON DELETE CASCADE
);

-- 地址表
CREATE TABLE IF NOT EXISTS address (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    province VARCHAR(50) NOT NULL,
    city VARCHAR(50) NOT NULL,
    district VARCHAR(50) NOT NULL,
    detail VARCHAR(255) NOT NULL,
    postal_code VARCHAR(20),
    latitude DOUBLE COMMENT '收货点纬度 gcj02',
    longitude DOUBLE COMMENT '收货点经度 gcj02',
    is_default INT DEFAULT 0 COMMENT '是否默认地址：0-否，1-是',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 员工表（卖家子账号）
CREATE TABLE IF NOT EXISTS employee (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    gender INT COMMENT '性别：0-女，1-男',
    position VARCHAR(50) COMMENT '职位',
    seller_id BIGINT NOT NULL COMMENT '所属卖家 ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    create_user BIGINT COMMENT '创建人 ID',
    update_user BIGINT COMMENT '更新人 ID',
    FOREIGN KEY (seller_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 分类表
CREATE TABLE IF NOT EXISTS category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    type INT NOT NULL COMMENT '分类类型：1-菜品分类，2-套餐分类',
    sort INT NOT NULL COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    review_status INT DEFAULT 1 COMMENT '平台审核：0-审核中，1-已通过，2-未通过（买家仅见已通过）',
    audit_reject_reason VARCHAR(500) COMMENT '审核拒绝说明',
    seller_id BIGINT NOT NULL COMMENT '卖家 ID',
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT,
    FOREIGN KEY (seller_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 菜品表
CREATE TABLE IF NOT EXISTS dish (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    price DOUBLE NOT NULL,
    description VARCHAR(255),
    image VARCHAR(255),
    status INT DEFAULT 1 COMMENT '状态：0-停售，1-在售',
    category_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    sort INT NOT NULL COMMENT '排序',
    sort_category BIGINT COMMENT '排序分类 ID',
    review_status INT DEFAULT 1 COMMENT '平台审核：0-审核中，1-已通过，2-未通过（买家仅见已通过）',
    audit_reject_reason VARCHAR(500) COMMENT '审核拒绝说明',
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT,
    FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 菜品口味表
CREATE TABLE IF NOT EXISTS dish_flavor (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    dish_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    value VARCHAR(255) NOT NULL,
    FOREIGN KEY (dish_id) REFERENCES dish(id) ON DELETE CASCADE
);

-- 套餐表
CREATE TABLE IF NOT EXISTS setmeal (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    price DOUBLE NOT NULL,
    description VARCHAR(255),
    image VARCHAR(255),
    status INT DEFAULT 1 COMMENT '状态：0-停售，1-在售',
    category_id BIGINT NULL COMMENT '可选，套餐可不绑定分类',
    seller_id BIGINT NOT NULL,
    sort INT NOT NULL COMMENT '排序',
    sort_category BIGINT COMMENT '排序分类 ID',
    review_status INT DEFAULT 1 COMMENT '平台审核：0-审核中，1-已通过，2-未通过（买家仅见已通过）',
    audit_reject_reason VARCHAR(500) COMMENT '审核拒绝说明',
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT,
    FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL,
    FOREIGN KEY (seller_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 套餐菜品关联表
CREATE TABLE IF NOT EXISTS setmeal_dish (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    setmeal_id BIGINT NOT NULL,
    dish_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    price DOUBLE NOT NULL,
    copies INT NOT NULL,
    FOREIGN KEY (setmeal_id) REFERENCES setmeal(id) ON DELETE CASCADE,
    FOREIGN KEY (dish_id) REFERENCES dish(id) ON DELETE CASCADE
);

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL COMMENT '买家 ID',
    address_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL COMMENT '卖家 ID',
    status INT NOT NULL COMMENT '1待完成 2待送达 3待确认 4已确认 5已取消 6配送超时（与 Order.java 一致）',
    amount DOUBLE NOT NULL,
    payment_method INT COMMENT '支付方式',
    payment_status INT COMMENT '支付状态',
    order_time DATETIME,
    complete_time DATETIME,
    remark VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (address_id) REFERENCES address(id) ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 订单详情表
CREATE TABLE IF NOT EXISTS order_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    dish_id BIGINT,
    setmeal_id BIGINT,
    name VARCHAR(50) NOT NULL,
    number INT NOT NULL,
    price DOUBLE NOT NULL,
    image VARCHAR(255),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (dish_id) REFERENCES dish(id) ON DELETE CASCADE,
    FOREIGN KEY (setmeal_id) REFERENCES setmeal(id) ON DELETE CASCADE
);

-- 订单问题反馈（用户提交给管理员）
CREATE TABLE IF NOT EXISTS order_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content VARCHAR(2000) NOT NULL,
    create_time DATETIME,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    INDEX idx_order_feedback_order (order_id)
);

-- 商家对已上线内容的修改审核队列
CREATE TABLE IF NOT EXISTS seller_audit_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    seller_id BIGINT NOT NULL,
    biz_type VARCHAR(48) NOT NULL,
    ref_id BIGINT NOT NULL,
    status INT NOT NULL COMMENT '0待审1通过2拒绝',
    reject_reason VARCHAR(500),
    payload_json LONGTEXT NOT NULL,
    create_time DATETIME,
    resolve_time DATETIME,
    admin_user_id BIGINT,
    INDEX idx_seller_audit_seller (seller_id),
    INDEX idx_seller_audit_status (status),
    FOREIGN KEY (seller_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 店铺设置表
CREATE TABLE IF NOT EXISTS shop_setting (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    image VARCHAR(255),
    description VARCHAR(255),
    status INT DEFAULT 1 COMMENT '状态：0-停业，1-营业',
    audit_status INT DEFAULT 0 COMMENT '平台审核：0-待审，1-通过，2-拒绝',
    audit_reject_reason VARCHAR(500) COMMENT '审核拒绝说明',
    longitude DOUBLE COMMENT '经度',
    latitude DOUBLE COMMENT '纬度',
    geo_address VARCHAR(500) COMMENT '地图地址',
    canteen_address VARCHAR(500) COMMENT '食堂/取餐精确位置',
    seller_id BIGINT NOT NULL,
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT,
    FOREIGN KEY (seller_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 商品排序分类表
CREATE TABLE IF NOT EXISTS sort_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    sort INT NOT NULL,
    review_status INT DEFAULT 1 COMMENT '平台审核：0-审核中，1-已通过，2-未通过（买家仅见已通过）',
    audit_reject_reason VARCHAR(500) COMMENT '审核拒绝说明',
    seller_id BIGINT NOT NULL,
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT,
    FOREIGN KEY (seller_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 购物车表
CREATE TABLE IF NOT EXISTS shopping_cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    dish_id BIGINT,
    setmeal_id BIGINT,
    name VARCHAR(50) NOT NULL,
    image VARCHAR(255),
    price DOUBLE NOT NULL,
    number INT NOT NULL DEFAULT 1,
    shop_id BIGINT NOT NULL,
    create_time DATETIME,
    update_time DATETIME,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (dish_id) REFERENCES dish(id) ON DELETE CASCADE,
    FOREIGN KEY (setmeal_id) REFERENCES setmeal(id) ON DELETE CASCADE
);

-- 插入初始数据

-- 插入角色数据（指定 ID：卖家 id=2，买家 id=3）
INSERT INTO role (id, name, description) VALUES
(2, 'SELLER', '卖家角色'),
(3, 'BUYER', '买家角色');

-- 重置自增计数器，确保新角色从 id=4 开始
ALTER TABLE role AUTO_INCREMENT = 4;
