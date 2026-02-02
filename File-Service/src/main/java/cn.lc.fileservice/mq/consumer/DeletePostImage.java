package cn.lc.fileservice.mq.consumer;

import cn.lc.commonlibrary.RabbitEvent.DeleteImagesEvent;

import cn.lc.fileservice.mapper.FileMapper;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

import static cn.lc.fileservice.mq.RabbitConfig.IMAGE_DELETE_QUEUE;


@Slf4j
@Component
public class DeletePostImage {
    @Autowired
    private FileMapper fileMapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @RabbitListener(queues = IMAGE_DELETE_QUEUE)

    //类名是删除文章图片起始额外会执行删除用户头像功能
    public void deletePostImages(DeleteImagesEvent event, Message message) {
        if (isDuplicate(message, IMAGE_DELETE_QUEUE)) {
            return;
        }
// 直接传入 URL，框架会自动完成：1.查库获取详情 2.删云端 3.删数据库
        try {
            for (String url : event.getImageUrls()) {
                log.info("mq消息队列接收到删除cos图片指令,图片url数据为:{}", event.getImageUrls());
                boolean delete = fileStorageService.delete(url);
            }
        } catch (Exception e) {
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


