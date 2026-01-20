package com.example.searchservice.Controller;

import cn.lc.commonlibrary.Result.Result;
import com.example.searchservice.POJO.PostDocument;
import com.example.searchservice.service.PostSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帖子搜索控制器（只负责查询）
 * 提供帖子的多种搜索功能，包括关键词搜索、标签搜索、用户搜索等
 */
@Slf4j
@RestController
@RequestMapping("/search")
public class PostSearchController {

    @Autowired
    private PostSearchService postSearchService;

    /**
     * 关键词搜索（标题 / 内容）
     * 支持对帖子标题和内容进行关键词搜索，支持分页查询
     *
     * @param keyword 搜索关键词，可选参数
     * @param page    页码，默认为0
     * @param size    每页大小，默认为10
     * @return 包含分页结果的PostDocument列表的Result对象
     */
    @GetMapping
    public Result<Page<PostDocument>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("关键词搜索接口被调用：keyword={}, page={}, size={}", keyword, page, size);
        return Result.success(
                postSearchService.searchPosts(keyword, page, size)
        );
    }

    /**
     * 按标签搜索
     * 根据标签ID搜索相关的帖子
     *
     * @param tagId 标签ID路径变量
     * @return 包含PostDocument列表的Result对象
     */
    @GetMapping("/tag/{tagId}")
    public Result<List<PostDocument>> searchByTag(
            @PathVariable String tagId) {
        log.info("按标签搜索接口被调用：tagId={}", tagId);

        return Result.success(
                postSearchService.findByTagId(tagId)
        );
    }

    /**
     * 按用户 ID 搜索
     * 根据用户ID搜索该用户发布的帖子
     *
     * @param userId 用户ID路径变量
     * @return 包含PostDocument列表的Result对象
     */
    @GetMapping("/user/{userId}")
    public Result<List<PostDocument>> searchByUser(
            @PathVariable Long userId) {
        log.info("按用户ID搜索接口被调用：userId={}", userId);

        return Result.success(
                postSearchService.findByUserId(userId)
        );
    }

    /**
     * 按用户名搜索
     * 根据用户名搜索该用户发布的帖子
     *
     * @param username 用户名路径变量
     * @return 包含PostDocument列表的Result对象
     */
    @GetMapping("/username/{username}")
    public Result<List<PostDocument>> searchByUsername(
            @PathVariable String username) {
        log.info("按用户名搜索接口被调用：username={}", username);

        return Result.success(
                postSearchService.findByUsername(username)
        );
    }

    /**
     * 存储关键字
     *
     * @param postDocument 帖子文档对象
     * @return 保存成功后的帖子文档对象
     */
    @PostMapping("/save")
    public Result<PostDocument> save(@RequestBody PostDocument postDocument) {
        log.info("存储关键字接口被调用：postDocument={}", postDocument);
        postSearchService.save(postDocument);
        return Result.success(postDocument);
    }


}
