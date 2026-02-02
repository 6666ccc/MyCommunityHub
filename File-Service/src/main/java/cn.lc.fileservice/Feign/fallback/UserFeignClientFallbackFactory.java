package cn.lc.fileservice.Feign.fallback;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.fileservice.Feign.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserFeignClientFallbackFactory implements FallbackFactory<UserFeignClient> {
    @Override
    public UserFeignClient create(Throwable cause) {
        log.error("user-service 调用失败", cause);
        return (url, userId) -> Result.error(503, "user-service 不可用");
    }
}

