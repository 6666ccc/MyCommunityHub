package cn.lc.commentservice.Feign.fallback;

import cn.lc.commentservice.Feign.UserFeign;
import cn.lc.commentservice.POJO.User;
import cn.lc.commentservice.POJO.UserInfoDto;
import cn.lc.commonlibrary.Result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class UserFeignFallbackFactory implements FallbackFactory<UserFeign> {
    @Override
    public UserFeign create(Throwable cause) {
        log.error("user-service 调用失败", cause);
        return new UserFeign() {
            @Override
            public Result<User> getUserByUsername(Long userId) {
                return Result.error(503, "user-service 不可用");
            }

            @Override
            public Result<List<UserInfoDto>> getUserInfoBatch(List<Long> ids) {
                return Result.success(Collections.emptyList());
            }
        };
    }
}

