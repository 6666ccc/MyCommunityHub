package cn.lc.commentservice.Controller;


import cn.lc.commentservice.POJO.VO.CommentVo;
import cn.lc.commentservice.Service.CommentService;
import cn.lc.commonlibrary.Result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author lc
 */
@Tag(name = "评论管理模块", description = "提供评论的发布、查询和测试功能")
@RestController
@RequestMapping("/comment")
@Slf4j
public class CommentController {

    @Autowired
    CommentService commentService;

    @GetMapping("/test")
    @Operation(summary = "测试接口", description = "用于验证评论服务是否正常运行，返回简单的字符串")
    public String test() {
        return "评论测试返回数据";
    }

    /**
     * 文章/帖子评论
     *
     * @return 所有评论列表
     */
    @GetMapping("/getCommentByPostId")
    public Result getCommentByPostId(@RequestParam Long postId) {
        return commentService.getCommentByPostId(postId);
    }


    /**
     * 添加评论
     *
     * @param comment 评论内容
     * @return 添加结果
     */
    @PostMapping("/addComment")
    public Result<String> addComment(@RequestBody CommentVo comment, @RequestHeader("userId") Long userId) {
        log.info("添加评论接口被调用,前端传过来的信息是comment:{},userId:{}",comment,userId);
        return commentService.addComment(comment, userId);
    }

    /**
     * 删除评论
     *
     * @param commentId 评论ID
     * @param userId    用户名
     * @return 删除结果
     */
    @DeleteMapping("/deleteComment/{commentId}")
    @Operation(summary = "删除评论", description = "根据评论ID删除指定评论")
    public Result<String> deleteComment(@PathVariable Long commentId,
                                        @RequestHeader("userId") Long userId) {
        return commentService.deleteComment(commentId, userId);
    }


    /**
     * 获取用户的所有评论
     *
     * @param userId 用户名
     * @return 用户的评论列表
     */
    @GetMapping("/getUserComments")
    @Operation(summary = "获取用户评论", description = "根据用户名获取该用户发表的所有评论")
    public Result getUserComments(@RequestHeader("userId") Long userId) {
        return commentService.getUserComments(userId);
    }

    /**
     * 点赞评论
     *
     * @param commentId 评论ID
     * @param userId    用户名
     * @return 点赞结果
     */
    @PostMapping("/likeComment/{commentId}")
    @Operation(summary = "点赞评论", description = "为指定评论点赞")
    public Result<String> likeComment(@PathVariable Long commentId,
                                      @RequestHeader("userId") Long userId) {
        return commentService.likeComment(commentId, userId);
    }

    /**
     * 取消点赞评论
     *
     * @param commentId 评论ID
     * @param userId    用户名
     * @return 取消点赞结果
     */
    @DeleteMapping("/unlikeComment/{commentId}")
    @Operation(summary = "取消点赞评论", description = "取消对指定评论的点赞")
    public Result<String> unlikeComment(@PathVariable Long commentId,
                                        @RequestHeader("userId") Long userId) {
        return commentService.unlikeComment(commentId, userId);
    }

    /**
     * 执行sql语句删除评论(通常是帖子被删除后该接口被调用)
     *
     * @param userId 用户名
     * @return 用户所有点赞的评论列表
     */
    @DeleteMapping("/deleteCommentByPostId")
    @Operation(summary = "删除用户所有点赞的评论", description = "根据用户名删除该用户所有点赞的评论")
    public Result<String> deleteCommentByPostId(@RequestParam Long postId,
                                                @RequestHeader("userId") Long userId) {
        return commentService.deleteCommentByPostId(postId, userId);
    }


}
