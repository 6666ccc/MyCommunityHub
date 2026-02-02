package cn.lc.postservice.Feign;


import cn.lc.commonlibrary.Result.Result;
import cn.lc.postservice.POJO.User;
import cn.lc.postservice.Feign.fallback.UserFeignFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service", fallbackFactory = UserFeignFallbackFactory.class)
public interface UserFeign {

    // 获取用户信息
    @GetMapping("/user/me")
    Result<User> getUserInfo(@RequestHeader("userId") Long userId);

    @GetMapping("/user/getUserInfoById")
    Result<User> getUserInfoById(@RequestParam Long id);
}
