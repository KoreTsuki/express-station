# 数据库初始化
#

-- 创建库
create database if not exists express_station;

-- 切换库
use express_station;

-- 1. 用户表 (整合客户、快递员、管理员)
create table if not exists user
(
    id           bigint auto_increment comment 'id' primary key,
    userAccount  varchar(256)                           not null comment '登录账号',
    userPassword varchar(512)                           not null comment '密码',
    realName     varchar(256)                           null comment '真实姓名',
    phone        varchar(128)                           not null comment '手机号码',
    userAvatar   varchar(1024)                          null comment '用户头像',
    roleType     tinyint      default 0                 not null comment '角色类型：0-客户, 1-快递员, 2-管理员',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    index idx_userAccount (userAccount),
    index idx_phone (phone)
) comment '用户信息' collate = utf8mb4_unicode_ci;

-- 2. 运单表 (核心物流单据)
create table if not exists waybill
(
    id              bigint auto_increment comment 'id' primary key,
    trackingNo      varchar(128)                           not null comment '运单号',
    senderId        bigint                                 not null comment '寄件人用户id',
    senderName      varchar(256)                           not null comment '寄件人姓名',
    senderPhone     varchar(128)                           not null comment '寄件人电话',
    senderAddress   varchar(512)                           not null comment '寄件详细地址',
    receiverName    varchar(256)                           not null comment '收件人姓名',
    receiverPhone   varchar(128)                           not null comment '收件人电话',
    receiverAddress varchar(512)                           not null comment '收件详细地址',
    weight          decimal(10, 2) default 0.00            null comment '物品重量(kg)',
    freightFee      decimal(10, 2) default 0.00            null comment '运费金额(元)',
    status          tinyint        default 0               not null comment '运单状态：0-待取件, 1-已揽收, 2-运输中, 3-已到站, 4-派件中, 5-已签收, 6-异常',
    createTime      datetime       default CURRENT_TIMESTAMP not null comment '创建时间(下单时间)',
    updateTime      datetime       default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete        tinyint        default 0                 not null comment '是否删除',
    index idx_trackingNo (trackingNo),
    index idx_senderId (senderId),
    index idx_receiverPhone (receiverPhone)
) comment '运单信息' collate = utf8mb4_unicode_ci;

-- 3. 收派件任务表
create table if not exists task
(
    id           bigint auto_increment comment 'id' primary key,
    trackingNo   varchar(128)                           not null comment '运单号',
    courierId    bigint                                 not null comment '分配的快递员id',
    taskType     tinyint                                not null comment '任务类型：1-上门收件，2-网点派件',
    status       tinyint      default 0                 not null comment '任务状态：0-待处理，1-已完成，2-异常',
    remark       varchar(512)                           null comment '任务备注',
    completeTime datetime                               null comment '任务完成时间',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    index idx_trackingNo (trackingNo),
    index idx_courierId (courierId)
) comment '收派件任务' collate = utf8mb4_unicode_ci;

-- 4. 物流轨迹表 (通常为追加写入，但保持基础字段统一)
create table if not exists logistics_record
(
    id          bigint auto_increment comment 'id' primary key,
    trackingNo  varchar(128)                           not null comment '运单号',
    nodeStatus  tinyint                                not null comment '节点状态代码(对应运单状态)',
    description varchar(512)                           not null comment '轨迹描述',
    operatorId  bigint                                 null comment '操作员/快递员id',
    createTime  datetime     default CURRENT_TIMESTAMP not null comment '创建时间(轨迹发生时间)',
    updateTime  datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete    tinyint      default 0                 not null comment '是否删除',
    index idx_trackingNo (trackingNo)
) comment '物流轨迹记录' collate = utf8mb4_unicode_ci;

-- 5. 网点库存表
create table if not exists inventory
(
    id           bigint auto_increment comment 'id' primary key,
    trackingNo   varchar(128)                           not null comment '运单号',
    shelfCode    varchar(128)                           not null comment '货架/库位号',
    status       tinyint      default 1                 not null comment '库存状态：1-在库，2-已出库，3-超期滞留',
    inboundTime  datetime     default CURRENT_TIMESTAMP null comment '入库时间',
    outboundTime datetime                               null comment '出库时间',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    index idx_trackingNo (trackingNo),
    index idx_shelfCode (shelfCode)
) comment '网点暂存库存' collate = utf8mb4_unicode_ci;

-- 6. 客服与评价表
create table if not exists customer_service
(
    id           bigint auto_increment comment 'id' primary key,
    trackingNo   varchar(128)                           null comment '相关运单号',
    userId       bigint                                 not null comment '客户id',
    bizType      tinyint                                not null comment '业务类型：1-投诉，2-评价，3-留言',
    content      text                                   not null comment '具体内容',
    rating       tinyint                                null comment '评分(1-5星)',
    replyContent text                                   null comment '管理员回复内容',
    status       tinyint      default 0                 not null comment '处理状态：0-待处理，1-已处理',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    index idx_trackingNo (trackingNo),
    index idx_userId (userId)
) comment '客服与评价' collate = utf8mb4_unicode_ci;

-- ----------------------------
-- 7. 系统参数配置表
-- ----------------------------
create table if not exists sys_config
(
    id          bigint auto_increment comment 'id' primary key,
    configKey   varchar(128)                           not null comment '参数键名(如：BASE_FREIGHT_FEE)',
    configValue varchar(512)                           not null comment '参数键值(如：10.00)',
    configName  varchar(256)                           not null comment '参数名称(如：基础首重运费)',
    createTime  datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime  datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete    tinyint      default 0                 not null comment '是否删除',
    unique key uk_configKey (configKey)
) comment '系统参数配置' collate = utf8mb4_unicode_ci;

-- ----------------------------
-- 8. 派件区域配置表
-- ----------------------------
create table if not exists dispatch_area
(
    id          bigint auto_increment comment 'id' primary key,
    areaName    varchar(256)                           not null comment '区域名称(如：高新区A栋、清华大学紫荆公寓)',
    courierId   bigint                                 not null comment '负责该区域的快递员ID',
    remark      varchar(512)                           null comment '备注说明',
    createTime  datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime  datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete    tinyint      default 0                 not null comment '是否删除'
) comment '派件区域配置' collate = utf8mb4_unicode_ci;