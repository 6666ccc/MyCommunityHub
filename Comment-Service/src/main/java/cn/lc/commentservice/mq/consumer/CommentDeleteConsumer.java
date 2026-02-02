package cn.lc.commentservice.mq.consumer;


import cn.lc.commentservice.Mapper.CommentMapper;
import cn.lc.commonlibrary.RabbitEvent.DeleteImagesEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class CommentDeleteConsumer {
    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 队列名称
    public static final String QUEUE = "postDelete-queue";
    @RabbitListener(queues = QUEUE)
    public void handleDeleteCommentByPostId(DeleteImagesEvent event, Message message) {
        try {
            if (isDuplicate(message, QUEUE)) {
                return;
            }
            commentMapper.deleteCommentByPostId(event.getArticleId());
            log.info("删除文章id为{}的评论成功", event.getArticleId());
        }catch (Exception e){
            log.error("删除文章id为{}的评论失败", event.getArticleId(), e);
        }
    }

    private boolean isDuplicate(Message message, String queue) {
        if (message == null || message.getMessageProperties() == null) {
            return false;
        }
        String messageId = message.getMessageProperties().getMessageId();
        if (messageId == null || messageId.isBlank()) {
            return false;
        }
        String key = "mq:dedupe:" + queue + ":" + messageId;
        Boolean first = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.DAYS);
        return first == null || !first;
    }
}
