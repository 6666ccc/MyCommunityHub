create table notification
(
    id           bigint auto_increment comment '主键'
        primary key,
    from_user_id bigint                             not null comment '触发者用户ID（执行操作的人）',
    to_user_id   bigint                             not null comment '接收者用户ID（被通知的人）',
    type         tinyint                            not null comment '通知类型（0回复评论，1点赞帖子，2点赞评论，3收藏帖子，4系统通知）',
    target_id    bigint                             not null comment '关联目标ID（帖子或评论ID）',
    content      varchar(255)                       null comment '通知内容摘要（可选）',
    is_read      tinyint  default 0                 null comment '是否已读（0未读，1已读）',
    status       tinyint  default 0                 null comment '通知状态（0正常，1删除）',
    create_time  datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_time  datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '用户通知表';

create index idx_is_read
    on notification (is_read);

create index idx_to_user
    on notification (to_user_id);

create index idx_type
    on notification (type);

create table notification_log
(
    id            bigint                             not null comment '分布式ID'
        primary key,
    user_id       bigint                             not null comment '用户ID',
    receiver      varchar(128)                       not null comment '接收账号',
    template_code varchar(64)                        not null comment '模板编码',
    channel_type  tinyint                            not null comment '渠道类型',
    context       json                               null comment '变量参数(JSON)',
    send_status   tinyint  default 0                 null comment '状态: 0-待发 1-成功 2-失败',
    retry_count   int      default 0                 null comment '重试次数',
    error_msg     text                               null comment '错误详情',
    business_key  varchar(128)                       null comment '业务幂等Key',
    create_time   datetime default CURRENT_TIMESTAMP null,
    constraint uk_biz_key
        unique (business_key)
)
    comment '通知日志表';

create index idx_create_time
    on notification_log (create_time);

create index idx_user_id
    on notification_log (user_id);

create table notification_template
(
    id           bigint auto_increment comment '主键ID'
        primary key,
    code         varchar(64)                        not null comment '模板唯一编码',
    name         varchar(128)                       not null comment '模板名称',
    channel_type tinyint                            not null comment '渠道类型: 1-短信 2-邮件 3-PUSH 4-站内信',
    title        varchar(255)                       null comment '标题',
    content      text                               not null comment '模板内容(含占位符)',
    status       tinyint  default 1                 null comment '状态: 0-禁用 1-启用',
    create_time  datetime default CURRENT_TIMESTAMP null,
    update_time  datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    constraint uk_code
        unique (code)
)
    comment '通知模板表';

