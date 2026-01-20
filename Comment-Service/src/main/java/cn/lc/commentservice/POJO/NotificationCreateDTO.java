package cn.lc.commentservice.POJO;

import lombok.Data;

@Data
public class NotificationCreateDTO {

    private Long fromUserId;

    private Long toUserId;

    private Integer type;

    private Long targetId;

    private String content;
}

