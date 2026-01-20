create table comment
(
    id           bigint auto_increment comment '主键'
        primary key,
    post_id      bigint                             not null comment '所属帖子ID',
    user_id      bigint                             not null comment '评论人ID',
    parent_id    bigint                             null comment '父评论ID（楼中楼）',
    content      varchar(500)                       not null comment '评论内容',
    likes        int      default 0 null comment '点赞数',
    status       tinyint  default 0                 null comment '状态（0正常，1屏蔽，2删除）',
    creat_time   datetime default CURRENT_TIMESTAMP null comment '评论时间',
    update_time  datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '修改时间',
    root_comment mediumtext                         null comment '根级评论'
)
    comment '评论表';

create index idx_post_id
    on comment (post_id);

create index idx_user_id
    on comment (user_id);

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

