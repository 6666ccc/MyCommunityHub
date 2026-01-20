package com.example.searchservice.service;

import com.example.searchservice.POJO.PostDocument;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 帖子搜索服务（Elasticsearch）
 *
 * 只定义“能做什么”，不关心“怎么查”
 */
public interface PostSearchService {

    /**
     * 关键词搜索帖子（标题 + 内容）
     *
     * @param keyword 关键词（可为空）
     * @param page    页码（从 0 开始）
     * @param size    每页大小
     */
    Page<PostDocument> searchPosts(String keyword, int page, int size);

    /**
     * 根据标签 ID 搜索
     */
    List<PostDocument> findByTagId(String tagId);

    /**
     * 根据用户 ID 搜索
     */
    List<PostDocument> findByUserId(Long userId);

    /**
     * 根据用户名搜索
     */
    List<PostDocument> findByUsername(String username);

    /**
     * 保存 / 更新帖子索引
     */
    void save(PostDocument postDocument);

    /**
     * 根据帖子 ID 删除索引
     */
    void deleteById(String postId);
}
