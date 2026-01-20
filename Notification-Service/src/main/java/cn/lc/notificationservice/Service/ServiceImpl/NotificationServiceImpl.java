package cn.lc.notificationservice.Service.ServiceImpl;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.notificationservice.Mapper.NotificationMapper;
import cn.lc.notificationservice.POJO.Notification;
import cn.lc.notificationservice.Service.NotificationService;
import cn.lc.notificationservice.WebSocket.NotificationWebSocketServer;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void createNotification(Notification notification) {
        try {
            notificationMapper.insertNotification(notification);
            NotificationWebSocketServer.sendNotification(notification);
            log.info("通知已入库: {}", notification);
        } catch (Exception e) {
            log.error("通知入库失败", e);
        }
    }

    @Override
    public Result<List<Notification>> getUserNotifications(Long userId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notification> list = notificationMapper.getUserNotifications(userId);
        
        // TODO: 这里后续需要调用 UserFeign 批量填充 fromUserId 对应的昵称和头像
        // 类似于 CommentService 中的逻辑
        
        return Result.success(list);
    }

    @Override
    public Result<Integer> getUnreadCount(Long userId) {
        int count = notificationMapper.getUnreadCount(userId);
        return Result.success(count);
    }

    @Override
    public Result<String> markAsRead(Long id, Long userId) {
        if (id == null || id == 0) {
            // 标记全部已读
            notificationMapper.markAllAsRead(userId);
        } else {
            notificationMapper.markAsRead(id, userId);
        }
        return Result.success("操作成功");
    }
}
