package cn.lc.notificationservice.Mapper;

import cn.lc.notificationservice.POJO.NotificationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationLogMapper {

    int insert(NotificationLog log);

    NotificationLog selectByBusinessKey(@Param("businessKey") String businessKey);

    int updateSendResult(@Param("id") Long id,
                         @Param("sendStatus") Integer sendStatus,
                         @Param("errorMsg") String errorMsg,
                         @Param("retryCount") Integer retryCount);

    List<NotificationLog> listByUser(@Param("userId") Long userId);
}

