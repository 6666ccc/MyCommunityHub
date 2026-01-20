package cn.lc.fileservice.Feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 上传用户头像
 */
@FeignClient("user-service")
public interface UserFeignClient {

    @PostMapping("/user/uploadAvatar")
    void updateAvatar(@RequestParam("url") String url,
                      @RequestHeader("username") String username);
}

