package cn.lc.postservice.Feign;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.postservice.Feign.fallback.CommentFeignFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author lc
 */

@FeignClient(name = "comment-service", fallbackFactory = CommentFeignFallbackFactory.class)
public interface CommentFeign {

    @GetMapping("/comment/getCommentByPostId")
    Result getCommentByPostId(@RequestParam Long postId);

}
