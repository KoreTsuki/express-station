create database if not exists express_station;
use express_station;

create table if not exists user
(
    id                 bigint auto_increment primary key comment 'id',
    userAccount        varchar(256)                           not null comment 'login account',
    userPassword       varchar(512)                           not null comment 'password',
    realName           varchar(256)                           null comment 'real name',
    phone              varchar(128)                           not null comment 'phone',
    userAvatar         varchar(1024)                          null comment 'avatar',
    roleType           tinyint      default 0                 not null comment '0-customer 1-courier 2-admin',
    branchName         varchar(256)                           null comment 'branch name',
    areaId             bigint                                 null comment 'dispatch area id',
    accountStatus      tinyint      default 0                 not null comment '0-active 1-locked 2-disabled',
    passwordErrorCount int          default 0                 not null comment 'password error count',
    lockTime           datetime                               null comment 'lock time',
    lastLoginTime      datetime                               null comment 'last login time',
    passwordUpdateTime datetime                               null comment 'password update time',
    createTime         datetime     default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime         datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete           tinyint      default 0                 not null comment 'is delete',
    index idx_userAccount (userAccount),
    index idx_phone (phone),
    index idx_branchName (branchName),
    index idx_areaId (areaId)
) comment 'user info' collate = utf8mb4_unicode_ci;

create table if not exists waybill
(
    id                 bigint auto_increment primary key comment 'id',
    trackingNo         varchar(128)                           not null comment 'tracking no',
    senderId           bigint                                 not null comment 'sender user id',
    senderName         varchar(256)                           not null comment 'sender name',
    senderPhone        varchar(128)                           not null comment 'sender phone',
    senderAddress      varchar(512)                           not null comment 'sender address',
    receiverName       varchar(256)                           not null comment 'receiver name',
    receiverPhone      varchar(128)                           not null comment 'receiver phone',
    receiverAddress    varchar(512)                           not null comment 'receiver address',
    receiverAreaId     bigint                                 null comment 'receiver area id',
    receiverAreaName   varchar(256)                           null comment 'receiver area name',
    weight             decimal(10, 2) default 0.00           null comment 'weight',
    freightFee         decimal(10, 2) default 0.00           null comment 'freight fee',
    status             tinyint        default 0              not null comment '0-pending pickup 1-picked 2-transporting 3-arrived 4-dispatching 5-signed 6-abnormal',
    assignedCourierId  bigint                                 null comment 'assigned courier id',
    pickupProofUrl     varchar(1024)                          null comment 'pickup proof url',
    deliveryProofUrl   varchar(1024)                          null comment 'delivery proof url',
    pickupTime         datetime                               null comment 'pickup time',
    deliveryTime       datetime                               null comment 'delivery time',
    createTime         datetime       default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime         datetime       default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete           tinyint        default 0                not null comment 'is delete',
    index idx_trackingNo (trackingNo),
    index idx_senderId (senderId),
    index idx_receiverPhone (receiverPhone),
    index idx_assignedCourierId (assignedCourierId),
    index idx_receiverAreaId (receiverAreaId)
) comment 'waybill info' collate = utf8mb4_unicode_ci;

create table if not exists task
(
    id                 bigint auto_increment primary key comment 'id',
    trackingNo         varchar(128)                           not null comment 'tracking no',
    courierId          bigint                                 not null comment 'courier id',
    taskType           tinyint                                not null comment '1-pickup 2-delivery',
    status             tinyint      default 0                 not null comment '0-pending 1-completed 2-abnormal 3-closed',
    remark             varchar(512)                           null comment 'remark',
    expectCompleteTime datetime                               null comment 'expected complete time',
    completeTime       datetime                               null comment 'complete time',
    autoAssigned       tinyint      default 0                 not null comment 'auto assign flag',
    proofUrl           varchar(1024)                          null comment 'proof url',
    proofRemark        varchar(512)                           null comment 'proof remark',
    timeoutReminded    tinyint      default 0                 not null comment 'timeout reminder sent',
    timeoutRemindTime  datetime                               null comment 'timeout reminder time',
    problemType        varchar(128)                           null comment 'problem type',
    problemDescription varchar(512)                           null comment 'problem description',
    problemStatus      tinyint      default 0                 not null comment '0-none 1-pending 2-processing 3-resolved',
    problemHandleRemark varchar(512)                          null comment 'problem handle remark',
    problemHandleTime  datetime                               null comment 'problem handle time',
    createTime         datetime     default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime         datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete           tinyint      default 0                 not null comment 'is delete',
    index idx_trackingNo (trackingNo),
    index idx_courierId (courierId),
    index idx_problemStatus (problemStatus)
) comment 'task info' collate = utf8mb4_unicode_ci;

create table if not exists logistics_record
(
    id                 bigint auto_increment primary key comment 'id',
    trackingNo         varchar(128)                           not null comment 'tracking no',
    nodeStatus         tinyint                                not null comment 'node status',
    description        varchar(512)                           not null comment 'description',
    operatorId         bigint                                 null comment 'operator id',
    pushStatus         tinyint      default 0                 not null comment '0-pending 1-pushed',
    pushContent        varchar(512)                           null comment 'push content',
    pushTime           datetime                               null comment 'push time',
    editedFlag         tinyint      default 0                 not null comment 'edited flag',
    editedBy           bigint                                 null comment 'edited by',
    editRemark         varchar(512)                           null comment 'edit remark',
    createTime         datetime     default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime         datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete           tinyint      default 0                 not null comment 'is delete',
    index idx_trackingNo (trackingNo)
) comment 'logistics record' collate = utf8mb4_unicode_ci;

create table if not exists inventory
(
    id                 bigint auto_increment primary key comment 'id',
    trackingNo         varchar(128)                           not null comment 'tracking no',
    shelfCode          varchar(128)                           not null comment 'shelf code',
    status             tinyint      default 1                 not null comment '1-in stock 2-outbound 3-overdue',
    inboundTime        datetime     default CURRENT_TIMESTAMP null comment 'inbound time',
    outboundTime       datetime                               null comment 'outbound time',
    inboundImageUrl    varchar(1024)                          null comment 'inbound image url',
    outboundImageUrl   varchar(1024)                          null comment 'outbound image url',
    reminderStatus     tinyint      default 0                 not null comment '0-no reminder 1-reminded',
    reminderTime       datetime                               null comment 'reminder time',
    createTime         datetime     default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime         datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete           tinyint      default 0                 not null comment 'is delete',
    index idx_trackingNo (trackingNo),
    index idx_shelfCode (shelfCode)
) comment 'inventory' collate = utf8mb4_unicode_ci;

create table if not exists customer_service
(
    id           bigint auto_increment primary key comment 'id',
    trackingNo   varchar(128)                           null comment 'tracking no',
    userId       bigint                                 not null comment 'user id',
    bizType      tinyint                                not null comment '1-complaint 2-rate 3-message',
    content      text                                   not null comment 'content',
    rating       tinyint                                null comment 'rating',
    replyContent text                                   null comment 'reply content',
    status       tinyint      default 0                 not null comment '0-pending 1-processed',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete     tinyint      default 0                 not null comment 'is delete',
    index idx_trackingNo (trackingNo),
    index idx_userId (userId)
) comment 'customer service' collate = utf8mb4_unicode_ci;

create table if not exists sys_config
(
    id          bigint auto_increment primary key comment 'id',
    configKey   varchar(128)                           not null comment 'config key',
    configValue varchar(512)                           not null comment 'config value',
    configName  varchar(256)                           not null comment 'config name',
    remark      varchar(512)                           null comment 'remark',
    createTime  datetime     default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime  datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete    tinyint      default 0                 not null comment 'is delete',
    unique key uk_configKey (configKey)
) comment 'sys config' collate = utf8mb4_unicode_ci;

create table if not exists dispatch_area
(
    id          bigint auto_increment primary key comment 'id',
    areaCode    varchar(64)                            not null comment 'area code',
    areaName    varchar(256)                           not null comment 'area name',
    remark      varchar(512)                           null comment 'remark',
    createTime  datetime     default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime  datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete    tinyint      default 0                 not null comment 'is delete',
    unique key uk_areaCode (areaCode)
) comment 'dispatch area' collate = utf8mb4_unicode_ci;

create table if not exists operation_log
(
    id             bigint auto_increment primary key comment 'id',
    requestId      varchar(128)                           not null comment 'request id',
    requestPath    varchar(256)                           not null comment 'request path',
    requestMethod  varchar(32)                            not null comment 'request method',
    requestIp      varchar(128)                           null comment 'request ip',
    operatorId     bigint                                 null comment 'operator id',
    operatorName   varchar(256)                           null comment 'operator name',
    requestParams  text                                   null comment 'request params',
    responseCode   integer                                null comment 'response code',
    responseMsg    varchar(512)                           null comment 'response message',
    costMillis     bigint                                 null comment 'cost millis',
    success        tinyint      default 1                 not null comment 'success flag',
    createTime     datetime     default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime     datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete       tinyint      default 0                 not null comment 'is delete',
    index idx_requestPath (requestPath),
    index idx_operatorId (operatorId)
) comment 'operation log' collate = utf8mb4_unicode_ci;

create table if not exists data_backup
(
    id             bigint auto_increment primary key comment 'id',
    backupName     varchar(256)                           not null comment 'backup name',
    filePath       varchar(1024)                          not null comment 'file path',
    backupSize     bigint                                 default 0 null comment 'backup size',
    tableCount     int                                    default 0 null comment 'table count',
    backupStatus   tinyint                                default 0 not null comment '0-created 1-restored',
    remark         varchar(512)                           null comment 'remark',
    creatorId      bigint                                 null comment 'creator id',
    restoreTime    datetime                               null comment 'restore time',
    createTime     datetime     default CURRENT_TIMESTAMP not null comment 'create time',
    updateTime     datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'update time',
    isDelete       tinyint      default 0                 not null comment 'is delete'
) comment 'data backup' collate = utf8mb4_unicode_ci;

insert into sys_config (configKey, configValue, configName, remark)
values ('BASE_FREIGHT_FEE', '10.00', '首重运费', '首重（1公斤内）的基础运费'),
       ('EXTRA_FREIGHT_FEE', '5.00', '续重运费', '每增加1公斤的续重运费'),
       ('INVENTORY_OVERDUE_DAYS', '3', '滞留提醒天数', '快件入库后未取件触发滞留催办提醒的天数'),
       ('ACCOUNT_MAX_FAIL_COUNT', '5', '最大密码错误次数', '密码连续错误达到该次数后自动锁定账号'),
       ('DISPATCH_TIMEOUT_HOURS', '4', '派件任务超时时间', '派件任务时效超时的阈值（单位：小时）')
on duplicate key update configValue = values(configValue), configName = values(configName), remark = values(remark);
