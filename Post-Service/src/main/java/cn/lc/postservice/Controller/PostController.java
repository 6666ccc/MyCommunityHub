package cn.lc.postservice.Controller;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.postservice.POJO.Post;
import cn.lc.postservice.POJO.Tage;
import cn.lc.postservice.Service.PostService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * @author lc
 */
@RestController
@RequestMapping("/post")
@Slf4j
public class PostController {

    @Autowired
    private PostService postService;

    /**
     * 发帖
     * 逻辑：从 Header 获取 userId 关联作者
     */
    @PostMapping("/postout")
    public Result<Long> postOut(@RequestBody Post post, @RequestHeader("userId") Long userId) {
        return postService.postOut(post, userId);
    }

    /**
     * 帖子详情
     */
    @GetMapping("/postdetail/{id}")
    public Result<Post> postDetail(@PathVariable("id") Long id) {
        return postService.postDetail(id);
    }

    /**
     * 分页查询帖子列表
     */
    @GetMapping("/list")
    public Result<PageInfo<Post>> listPosts(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {

        PageInfo<Post> pageInfo = postService.listPosts(pageNum, pageSize, keyword);
        return Result.success(pageInfo);
    }

    /**
     * 删除帖子
     * 逻辑：根据 userId 校验是否有权删除（本人或管理员）
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> deletePost(@PathVariable("id") Long id, @RequestHeader("userId") Long userId) {
        log.info("用户ID: {} 请求删除帖子: {}", userId, id);
        return postService.deletePost(id, userId);
    }

    /**
     * 修改帖子
     */
    @PutMapping("/update/{id}")
    public Result<String> updatePost(@PathVariable("id") Long id,
                                     @RequestBody Post post,
                                     @RequestHeader("userId") Long userId) {
        log.info("用户ID: {} 请求修改帖子: {}", userId, id);
        log.info("前端传过来的数据为:{}",post);
        return postService.updatePost(id, post, userId);
    }

    /**
     * 将图片URL和文章关联
     */
    @PostMapping("/upload")
    public Result<String> upload(
            @RequestParam("url") String url,
            @RequestParam("postId") long postId
    ) throws IOException {
        log.info("关联图片接口被调用, postId: {}, url: {}", postId, url);
        return postService.upload(url, postId);
    }

    /**
     * 点赞帖子
     */
    @PostMapping("/like/{id}")
    public Result<String> likePost(@PathVariable("id") Long id,
                                   @RequestHeader("userId") Long userId) {
        log.info("用户ID: {} 点赞了帖子: {}", userId, id);
        return postService.likePost(id, userId);
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/like/{id}")
    public Result<String> unlikePost(@PathVariable("id") Long id,
                                     @RequestHeader("userId") Long userId) {
        log.info("用户ID: {} 取消点赞了帖子: {}", userId, id);
        return postService.unlikePost(id, userId);
    }

    /**
     * 收藏帖子
     */
    @PostMapping("/collect/{id}")
    public Result<String> collectPost(@PathVariable("id") Long id,
                                      @RequestHeader("userId") Long userId) {
        log.info("用户ID: {} 收藏了帖子: {}", userId, id);
        return postService.collectPost(id, userId);
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/collect/{id}")
    public Result<String> uncollectPost(@PathVariable("id") Long id,
                                        @RequestHeader("userId") Long userId) {
        log.info("用户ID: {} 取消收藏了帖子: {}", userId, id);
        return postService.uncollectPost(id, userId);
    }

    /**
     * 标签获取接口
     * todo
     * @return
     */
    @GetMapping("/Tag")
    public Result<List<Tage>> getTage(){
        log.info("获取文章标签接口被调用");
        return postService.getTage();

    }

    @GetMapping("/test")
    public String test() {
        return "Post-Service is running.";
    }
}