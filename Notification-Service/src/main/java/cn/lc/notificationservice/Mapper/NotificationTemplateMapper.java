package cn.lc.notificationservice.Mapper;

import cn.lc.notificationservice.POJO.NotificationTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationTemplateMapper {

    int insert(NotificationTemplate template);

    int update(NotificationTemplate template);

    NotificationTemplate selectByCode(@Param("code") String code);

    List<NotificationTemplate> listAll();
}

