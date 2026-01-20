package cn.lc.notificationservice.Controller;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.notificationservice.POJO.Notification;
import cn.lc.notificationservice.Service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/internal/create")
    public Result<String> create(@RequestBody Notification notification) {
        notificationService.createNotification(notification);
        log.info("添加通知接口被调用,数据为:{}",notification);
        return Result.success("ok");
    }

    @GetMapping("/list")
    public Result<List<Notification>> list(@RequestHeader("userId") Long userId,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int pageSize) {
        return notificationService.getUserNotifications(userId, pageNum, pageSize);
    }

    @GetMapping("/unreadCount")
    public Result<Integer> getUnreadCount(@RequestHeader("userId") Long userId) {
        return notificationService.getUnreadCount(userId);
    }

    @PutMapping("/read")
    public Result<String> markRead(@RequestHeader("userId") Long userId,
                                   @RequestParam(required = false) Long id) {
        return notificationService.markAsRead(id, userId);
    }
}
