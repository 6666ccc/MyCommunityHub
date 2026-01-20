package cn.lc.commonlibrary.RabbitEvent;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostLikeCollectEvent {
    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 操作类型 (LIKE/COLLECT)
     */
    private String operationType;

    /**
     * 变化量 (+1/-1)
     */
    private Integer changeCount;
}
