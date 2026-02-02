package cn.lc.commentservice.Feign.fallback;

import cn.lc.commentservice.Feign.NotificationFeign;
import cn.lc.commentservice.POJO.NotificationCreateDTO;
import cn.lc.commonlibrary.Result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationFeignFallbackFactory implements FallbackFactory<NotificationFeign> {
    @Override
    public NotificationFeign create(Throwable cause) {
        log.error("notification-service 调用失败", cause);
        return new NotificationFeign() {
            @Override
            public Result<String> createNotification(NotificationCreateDTO dto) {
                return Result.error(503, "notification-service 不可用");
            }
        };
    }
}

