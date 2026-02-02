package cn.lc.commentservice.mq.producer;

import cn.lc.commonlibrary.RabbitEvent.CommentLikeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 点赞/取消点赞生产者
 * 负责将点赞事件发送到 MQ
 */
@Component
public class LikeCommentProducer {

    // 日志记录器
    private static final Logger logger = LoggerFactory.getLogger(LikeCommentProducer.class);


    private final RabbitTemplate rabbitTemplate;

    // MQ 交换机名称
    private static final String EXCHANGE = "like.exchange";
    // MQ 路由键
    private static final String ROUTING_KEY = "like.action";

    @Autowired
    public LikeCommentProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * 发送点赞事件
     *
     * @param commentId 评论ID
     * @param userId  用户名
     * @param like      true=点赞，false=取消
     */
    public void sendLikeEvent(Long commentId, Long userId, boolean like) {
        CommentLikeEvent event = new CommentLikeEvent(commentId, userId, like);
        rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY, event, msg -> {
            msg.getMessageProperties().setMessageId(UUID.randomUUID().toString());
            return msg;
        });
        logger.info("已发送点赞事件: {}", event);
    }
}
