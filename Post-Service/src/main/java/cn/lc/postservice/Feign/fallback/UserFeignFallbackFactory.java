package cn.lc.postservice.Feign.fallback;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.postservice.Feign.UserFeign;
import cn.lc.postservice.POJO.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserFeignFallbackFactory implements FallbackFactory<UserFeign> {
    @Override
    public UserFeign create(Throwable cause) {
        log.error("user-service 调用失败", cause);
        return new UserFeign() {
            @Override
            public Result<User> getUserInfo(Long userId) {
                return Result.error(503, "user-service 不可用");
            }

            @Override
            public Result<User> getUserInfoById(Long id) {
                return Result.error(503, "user-service 不可用");
            }
        };
    }
}

