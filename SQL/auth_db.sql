create table auth_account
(
    id          bigint                             not null comment '分布式唯一ID (由雪花算法生成)'
        primary key,
    username    varchar(50)                        not null comment '登录用户名',
    password    varchar(255)                       not null comment '加密存储的密码',
    email       varchar(50)                        null comment '登录邮箱',
    status      tinyint  default 0                 null comment '用户状态（0正常，1封禁，2注销）',
    create_time datetime default CURRENT_TIMESTAMP null comment '注册时间',
    update_time datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_email
        unique (email),
    constraint uk_username
        unique (username)
)
    comment '账号认证表';

create table role
(
    id          bigint auto_increment
        primary key,
    code        varchar(50)                         not null comment '角色代码 (如 ROLE_ADMIN)',
    name        varchar(100)                        not null comment '角色名称 (如 管理员)',
    description varchar(255)                        null,
    create_time timestamp default CURRENT_TIMESTAMP null,
    constraint uq_role_code
        unique (code)
)
    comment '角色定义表';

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

create table user_role
(
    id          bigint auto_increment
        primary key,
    user_id     bigint                             not null comment '关联 auth_account 的 id',
    role_id     bigint                             not null comment '关联 role 的 id',
    create_time datetime default CURRENT_TIMESTAMP null,
    constraint uq_user_role
        unique (user_id, role_id)
)
    comment '用户-角色映射表';

