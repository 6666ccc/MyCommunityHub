package cn.lc.notificationservice.Mapper;

import cn.lc.notificationservice.POJO.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationMapper {

    /**
     * 插入通知
     */
    int insertNotification(Notification notification);

    /**
     * 查询用户的通知列表
     */
    List<Notification> getUserNotifications(@Param("userId") Long userId);

    /**
     * 查询未读数量
     */
    int getUnreadCount(@Param("userId") Long userId);

    /**
     * 标记单条通知为已读
     */
    int markAsRead(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 标记所有为已读
     */
    int markAllAsRead(@Param("userId") Long userId);
}
