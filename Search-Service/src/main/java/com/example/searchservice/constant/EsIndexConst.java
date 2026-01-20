package com.example.searchservice.constant;

/**
 * Elasticsearch 索引常量定义
 * 定义系统中使用的 Elasticsearch 索引名称常量
 */
public final class EsIndexConst {

    private EsIndexConst() {
        // 禁止实例化
    }

    /**
     * 帖子索引
     * 用于存储帖子相关数据的 Elasticsearch 索引名称
     */
    public static final String POST_INDEX = "post_index";
}
