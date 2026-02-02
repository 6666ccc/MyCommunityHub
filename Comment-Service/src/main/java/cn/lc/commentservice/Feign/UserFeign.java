package cn.lc.commentservice.Feign;

import cn.lc.commentservice.POJO.User;
import cn.lc.commentservice.POJO.UserInfoDto;
import cn.lc.commonlibrary.Result.Result;
import cn.lc.commentservice.Feign.fallback.UserFeignFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author lc
 */
@FeignClient(name = "user-service", fallbackFactory = UserFeignFallbackFactory.class)
public interface UserFeign {

    @GetMapping("/user/me")
    Result<User> getUserByUsername(@RequestHeader("userId") Long userId);

    @GetMapping("/user/getUserInfoBatch")
    Result<List<UserInfoDto>> getUserInfoBatch(@RequestParam("ids") List<Long> ids);
}
