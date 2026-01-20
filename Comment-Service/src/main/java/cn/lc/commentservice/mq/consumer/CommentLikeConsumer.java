package cn.lc.commentservice.mq.consumer;


import cn.lc.commonlibrary.RabbitEvent.CommentLikeEvent;
import cn.lc.commentservice.Mapper.CommentMapper;
import cn.lc.commentservice.mq.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 点赞/取消点赞消费者
 * 监听 MQ 中点赞事件并执行数据库操作
 */
@Component
public class CommentLikeConsumer {

    private static final Logger logger = LoggerFactory.getLogger(CommentLikeConsumer.class);

    @Autowired
    private CommentMapper commentMapper;

    @RabbitListener(queues = RabbitConfig.LIKE_QUEUE)
    public void handleLike(CommentLikeEvent event) {
        try {
            if (event.isLike()) {
                commentMapper.like(event.getCommentId());
            } else {
                commentMapper.unlike(event.getCommentId());
            }
            logger.info("处理点赞事件成功: {}", event);
        } catch (Exception e) {
            logger.error("处理点赞事件失败: {}", event, e);
            // 可考虑抛出异常让 MQ 重试
        }
    }

}
