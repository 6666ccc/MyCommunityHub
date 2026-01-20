package com.example.searchservice.POJO;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;

/**
 * 帖子 Elasticsearch 索引文档
 * 只包含搜索 / 排序 / 展示所需字段
 */
@Data
@Document(indexName = "post_index")
public class PostDocument {

    /**
     * 文档 ID（= 帖子 ID）
     */
    @Id
    private Long id;

    /**
     * 帖子标题（全文搜索）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String title;

    /**
     * 帖子内容（全文搜索）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String content;

    /**
     * 作者 ID（精确匹配）
     */
    @Field(type = FieldType.Long)
    private Long userId;

    /**
     * 点赞数（排序用）
     */
    @Field(type = FieldType.Integer)
    private Integer likeCount;

    /**
     * 创建时间（排序 / 过滤）
     */
    @Field(type = FieldType.Date)
    private LocalDateTime createTime;
}
