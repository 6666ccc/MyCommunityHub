package cn.lc.postservice.mq.consumer;


import cn.lc.commonlibrary.RabbitEvent.DeleteImagesEvent;
import cn.lc.postservice.Mapper.PostMapper;
import cn.lc.postservice.mq.RabbitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 通过接收mq包含的文章id来删除文章图片在数据库的url
 * 此外还要删除存放在腾讯云的图片,见文件微服务
 * @author lc
 */
@Slf4j
@Component
public class DeletePostImageUrlConsumer {
    @Autowired
    private PostMapper postMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public static final String QUEUE = RabbitConfig.IMAGE_URL_QUEUE;

    @RabbitListener(queues = QUEUE)
    public void deletePostImageByPostId(DeleteImagesEvent deleteImagesEvent, Message message) {
        if (isDuplicate(message, QUEUE)) {
            return;
        }
        try {
            postMapper.delectPostImage(deleteImagesEvent.getArticleId());
            log.info("删除表post_image的sql已经被执行,接收到删除图片url消息: {}", deleteImagesEvent);
        } catch (Exception e) {
            log.error("删除图片url失败,该消息为消费者发出");
            throw new RuntimeException(e);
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
