package cn.lc.notificationservice.Service;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.notificationservice.POJO.Notification;
import java.util.List;

public interface NotificationService {
    
    /**
     * 创建通知 (通常由MQ调用)
     */
    void createNotification(Notification notification);

    /**
     * 获取用户通知列表
     */
    Result<List<Notification>> getUserNotifications(Long userId, int pageNum, int pageSize);

    /**
     * 获取未读数量
     */
    Result<Integer> getUnreadCount(Long userId);

    /**
     * 标记已读
     */
    Result<String> markAsRead(Long id, Long userId);
}
