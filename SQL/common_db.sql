create table file_detail
(
    id                bigint auto_increment comment '文件id'
        primary key,
    url               varchar(512)                       not null comment '文件访问地址',
    size              bigint                             null comment '文件大小，单位字节',
    filename          varchar(256)                       null comment '文件名称',
    original_filename varchar(256)                       null comment '原始文件名',
    base_path         varchar(256)                       null comment '基础存储路径',
    path              varchar(256)                       null comment '存储路径',
    ext               varchar(32)                        null comment '文件扩展名',
    content_type      varchar(128)                       null comment 'MIME类型',
    platform          varchar(32)                        null comment '存储平台',
    th_url            varchar(512)                       null comment '缩略图访问地址',
    th_filename       varchar(256)                       null comment '缩略图名称',
    th_size           bigint                             null comment '缩略图大小，单位字节',
    th_content_type   varchar(128)                       null comment '缩略图MIME类型',
    object_id         varchar(32)                        null comment '文件所属对象id',
    object_type       varchar(32)                        null comment '文件所属对象类型',
    metadata          text                               null comment '文件元数据',
    user_metadata     text                               null comment '用户自定义元数据',
    th_metadata       text                               null comment '缩略图元数据',
    th_user_metadata  text                               null comment '缩略图用户自定义元数据',
    attr              text                               null comment '附加属性',
    create_time       datetime default CURRENT_TIMESTAMP null comment '创建时间'
)
    comment '文件记录表';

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

