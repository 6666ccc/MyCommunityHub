package cn.lc.commentservice.Feign;

import cn.lc.commentservice.POJO.NotificationCreateDTO;
import cn.lc.commonlibrary.Result.Result;
import cn.lc.commentservice.Feign.fallback.NotificationFeignFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service", fallbackFactory = NotificationFeignFallbackFactory.class)
public interface NotificationFeign {

    @PostMapping("/notification/internal/create")
    Result<String> createNotification(@RequestBody NotificationCreateDTO dto);
}
