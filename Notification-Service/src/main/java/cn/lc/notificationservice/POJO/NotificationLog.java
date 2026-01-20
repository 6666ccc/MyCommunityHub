package cn.lc.notificationservice.POJO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLog {

    private Long id;

    private Long userId;

    private String receiver;

    private String templateCode;

    private Integer channelType;

    private String context;

    private Integer sendStatus;

    private Integer retryCount;

    private String errorMsg;

    private String businessKey;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}

