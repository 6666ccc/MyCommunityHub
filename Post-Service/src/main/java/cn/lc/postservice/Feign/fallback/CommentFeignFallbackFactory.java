package cn.lc.postservice.Feign.fallback;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.postservice.Feign.CommentFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CommentFeignFallbackFactory implements FallbackFactory<CommentFeign> {
    @Override
    public CommentFeign create(Throwable cause) {
        log.error("comment-service 调用失败", cause);
        return postId -> Result.error(503, "comment-service 不可用");
    }
}

