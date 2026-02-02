create table file_detail
(
    id                bigint auto_increment comment '文件id'
        primary key,
    url               varchar(512)                       not null comment '文件访问地址',
    size              bigint                             null,
    filename          varchar(256)                       null,
    original_filename varchar(256)                       null,
    base_path         varchar(256)                       null,
    path              varchar(256)                       null,
    ext               varchar(32)                        null,
    content_type      varchar(128)                       null,
    platform          varchar(32)                        null,
    object_id         varchar(32)                        null comment '通常对应 user_id 或 业务ID',
    object_type       varchar(32)                        null,
    create_time       datetime default CURRENT_TIMESTAMP null
)
    comment '文件记录表';

create table user_follow
(
    id          bigint unsigned auto_increment
        primary key,
    follower_id bigint unsigned                      not null comment '关注者用户ID',
    followee_id bigint unsigned                      not null comment '被关注者用户ID',
    status      tinyint(1) default 1                 not null comment '关注状态: 1=关注, 0=取消关注',
    created_at  datetime   default CURRENT_TIMESTAMP null,
    constraint uniq_follower_followee
        unique (follower_id, followee_id)
)
    comment '用户关注关系表';

create index idx_followee
    on user_follow (followee_id);

create index idx_follower
    on user_follow (follower_id);

create table user_info
(
    user_id     bigint                             not null comment '与 Auth-Service 一致的分布式ID'
        primary key,
    nickname    varchar(50)                        null comment '昵称',
    avatar      varchar(500)                       null comment '头像地址',
    bio         varchar(255)                       null comment '个人简介',
    email       varchar(50)                        null comment '展示用邮箱',
    create_time datetime default CURRENT_TIMESTAMP null comment '注册时间',
    update_time datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    gender      int                                not null comment '性别'
)
    comment '用户信息业务表';

create table undo_log
(
    branch_id     bigint       not null comment 'branch transaction id',
    xid           varchar(128) not null comment 'global transaction id',
    context       varchar(128) not null comment 'undo_log context,such as serialization',
    rollback_info longblob     not null comment 'rollback info',
    log_status    int          not null comment '0:normal status,1:defense status',
    log_created   datetime(6)  not null comment 'create datetime',
    log_modified  datetime(6)  not null comment 'modify datetime',
    constraint ux_undo_log
        unique (xid, branch_id)
)
    comment 'AT transaction mode undo table';

create index ix_log_created
    on undo_log (log_created);

