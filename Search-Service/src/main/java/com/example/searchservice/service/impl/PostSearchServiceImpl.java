package com.example.searchservice.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.DeleteRequest;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.example.searchservice.constant.EsIndexConst;
import com.example.searchservice.POJO.PostDocument;
import com.example.searchservice.service.PostSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 帖子搜索服务实现
 */
@Service
@RequiredArgsConstructor
public class PostSearchServiceImpl implements PostSearchService {

    @Autowired
    private ElasticsearchClient elasticsearchClient;

    /**
     * 关键词搜索（标题 + 内容）
     *
     * @param keyword 搜索关键词
     * @param page    页码，从0开始
     * @param size    每页大小
     * @return 搜索结果分页对象
     */
    @Override
    public Page<PostDocument> searchPosts(String keyword, int page, int size) {
        try {
            // 构建BoolQuery用来构建查询条件
            BoolQuery.Builder bool = new BoolQuery.Builder();


            if (StringUtils.hasText(keyword)) {
                // 构建标题字段的should查询条件
                bool.should(MatchQuery.of(m -> m
                        .field("title")
                        .query(keyword)
                )._toQuery());

                // 构建内容字段的should查询条件
                bool.should(MatchQuery.of(m -> m
                        .field("content")
                        .query(keyword)
                )._toQuery());

                // 至少匹配一个条件
                bool.minimumShouldMatch("1");
            }

            SearchRequest request = new SearchRequest.Builder()
                    .index(EsIndexConst.POST_INDEX)
                    .query(bool.build()._toQuery())
                    .from(page * size)
                    .size(size)
                    .build();

            SearchResponse<PostDocument> response =
                    elasticsearchClient.search(request, PostDocument.class);

            List<PostDocument> records = response.hits().hits()
                    .stream()
                    .map(hit -> hit.source())
                    .collect(Collectors.toList());

            long total = response.hits().total().value();

            return new PageImpl<>(records, PageRequest.of(page, size), total);
        } catch (IOException e) {
            throw new RuntimeException("ES 搜索失败", e);
        }
    }

    /**
     * 根据标签搜索
     *
     * @param tagId 标签ID
     * @return 匹配的帖子文档列表
     */
    @Override
    public List<PostDocument> findByTagId(String tagId) {
        return simpleMatchSearch("tagIds", tagId);
    }

    /**
     * 根据用户 ID 搜索
     *
     * @param userId 用户ID
     * @return 匹配的帖子文档列表
     */
    @Override
    public List<PostDocument> findByUserId(Long userId) {
        return simpleMatchSearch("userId", userId);
    }

    /**
     * 根据用户名搜索
     *
     * @param username 用户名
     * @return 匹配的帖子文档列表
     */
    @Override
    public List<PostDocument> findByUsername(String username) {
        return simpleMatchSearch("username", username);
    }

    /**
     * 保存 / 更新 ES 文档
     *
     * @param postDocument 帖子文档对象
     */
    @Override
    public void save(PostDocument postDocument) {
        try {
            IndexRequest<PostDocument> request = new IndexRequest.Builder<PostDocument>()
                    .index(EsIndexConst.POST_INDEX)
                    .id(String.valueOf(postDocument.getId()))
                    .document(postDocument)
                    .build();

            elasticsearchClient.index(request);
        } catch (IOException e) {
            throw new RuntimeException("ES 写入失败", e);
        }
    }

    /**
     * 删除 ES 文档
     *
     * @param postId 帖子ID
     */
    @Override
    public void deleteById(String postId) {
        try {
            DeleteRequest request = new DeleteRequest.Builder()
                    .index(EsIndexConst.POST_INDEX)
                    .id(postId)
                    .build();

            elasticsearchClient.delete(request);
        } catch (IOException e) {
            throw new RuntimeException("ES 删除失败", e);
        }
    }

    /**
     * 通用 match 查询
     *
     * @param field 字段名
     * @param value 查询值
     * @return 匹配的帖子文档列表
     */
    private List<PostDocument> simpleMatchSearch(String field, Object value) {
        try {
            Query query = MatchQuery.of(m -> m
                    .field(field)
                    .query(String.valueOf(value))
            )._toQuery();

            SearchResponse<PostDocument> response =
                    elasticsearchClient.search(s -> s
                                    .index(EsIndexConst.POST_INDEX)
                                    .query(query),
                            PostDocument.class
                    );

            return response.hits().hits()
                    .stream()
                    .map(hit -> hit.source())
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("ES 查询失败", e);
        }
    }
}
