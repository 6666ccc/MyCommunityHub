package cn.lc.fileservice.Feign;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.fileservice.Feign.fallback.UserFeignClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 上传用户头像
 */
@FeignClient(name = "user-service", fallbackFactory = UserFeignClientFallbackFactory.class)
public interface UserFeignClient {

    @PostMapping("/user/uploadAvatar")
    Result<?> uploadAvatar(@RequestParam("url") String url,
                           @RequestHeader("userId") Long userId);
}

