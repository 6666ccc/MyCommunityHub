package com.example.searchservice.constant;

/**
 * Elasticsearch 操作类型常量
 * 定义了Elasticsearch中常用的操作类型，包括创建、更新和删除文档的操作标识符
 */
public final class EsOpConst {

    private EsOpConst() {
        // 禁止实例化
    }

    /**
     * 新增文档操作类型标识符
     * 用于标识在Elasticsearch中创建新文档的操作
     */
    public static final String CREATE = "CREATE";

    /**
     * 更新文档操作类型标识符
     * 用于标识在Elasticsearch中更新现有文档的操作
     */
    public static final String UPDATE = "UPDATE";

    /**
     * 删除文档操作类型标识符
     * 用于标识在Elasticsearch中删除文档的操作
     */
    public static final String DELETE = "DELETE";
}
