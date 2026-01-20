create table post
(
    id            bigint auto_increment comment '主键'
        primary key,
    user_id       bigint                             not null comment '发帖用户ID',
    title         varchar(255)                       not null comment '帖子标题',
    content       text                               null comment '帖子内容（支持 HTML）',
    tag_id        bigint                             null comment '关联标签ID',
    view_count    int      default 0                 null comment '浏览数',
    likes         int      default 0                 null comment '点赞数',
    collect_count int      default 0                 null comment '收藏数',
    status        tinyint  default 0                 null comment '状态（0正常，1隐藏，2删除）',
    create_time   datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_time   datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '修改时间',
    image         varchar(1000)                      null comment '封面图路径'
)
    comment '帖子表';

create index idx_tag_id
    on post (tag_id);

create index idx_user_id
    on post (user_id);

create table post_collections
(
    id          bigint unsigned auto_increment
        primary key,
    user_id     bigint unsigned                           not null comment '收藏用户ID',
    post_id     bigint unsigned                           not null comment '被收藏帖子ID',
    folder_id   bigint unsigned default '0'               null comment '收藏夹ID (可选)',
    create_time datetime        default CURRENT_TIMESTAMP null comment '收藏时间',
    constraint uk_user_post
        unique (user_id, post_id)
)
    comment '帖子收藏关联表';

create index idx_post_id
    on post_collections (post_id);

create table post_image
(
    id          bigint auto_increment comment '主键'
        primary key,
    post_id     bigint                             not null comment '关联帖子ID',
    url         varchar(500)                       not null comment '图片路径或URL',
    sort_order  int      default 0                 null comment '图片顺序',
    create_time datetime default CURRENT_TIMESTAMP null comment '上传时间'
)
    comment '帖子图片表';

create index idx_post_id
    on post_image (post_id);

create table post_likes
(
    id          bigint unsigned auto_increment
        primary key,
    user_id     bigint unsigned                    not null comment '点赞用户ID',
    post_id     bigint unsigned                    not null comment '被点赞帖子ID',
    create_time datetime default CURRENT_TIMESTAMP null comment '点赞时间',
    constraint uk_user_post
        unique (user_id, post_id)
)
    comment '帖子点赞关联表';

create index idx_post_id
    on post_likes (post_id);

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

