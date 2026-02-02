package cn.lc.fileservice.Feign.fallback;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.fileservice.Feign.PostFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PostFeignClientFallbackFactory implements FallbackFactory<PostFeignClient> {
    @Override
    public PostFeignClient create(Throwable cause) {
        log.error("post-service 调用失败", cause);
        return (url, postId) -> Result.error(503, "post-service 不可用");
    }
}

