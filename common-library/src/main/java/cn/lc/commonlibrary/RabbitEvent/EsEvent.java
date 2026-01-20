package cn.lc.commonlibrary.RabbitEvent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author lc
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EsEvent implements Serializable {
    Long id;
    private String title;
    private String content;
    private Long userId;
    private Integer likeCount;
    private String doType;
    private LocalDateTime createTime;
}
