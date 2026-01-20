package cn.lc.commonlibrary.RabbitEvent;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评论点赞事件
 * @author lc
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommentLikeEvent  {
    private Long commentId;
    private Long userId;
    private boolean like;
}
