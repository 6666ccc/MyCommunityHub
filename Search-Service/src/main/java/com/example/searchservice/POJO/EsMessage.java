package com.example.searchservice.POJO;

import lombok.Data;

/**
 * MQ → Elasticsearch 通用消息模型
 * 用于定义从消息队列传输到Elasticsearch的数据结构，支持创建、更新、删除操作
 *
 * @param <T> 索引文档类型，泛型参数用于指定具体的文档数据类型
 */
@Data
public class EsMessage<T> {

    /**
     * 操作类型：CREATE / UPDATE / DELETE
     * 用于标识对Elasticsearch文档执行的具体操作类型
     */
    private String op;

    /**
     * Elasticsearch 索引名称
     * 指定目标Elasticsearch索引的名称
     */
    private String index;

    /**
     * 文档 ID
     * Elasticsearch中文档的唯一标识符
     */
    private String docId;

    /**
     * 索引数据（DELETE 操作时可为 null）
     * 存储要索引的文档数据，删除操作时此字段可为空
     */
    private T data;
}
