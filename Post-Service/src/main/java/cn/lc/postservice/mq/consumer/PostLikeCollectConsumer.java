package cn.lc.postservice.mq.consumer;

import cn.lc.commonlibrary.RabbitEvent.EsEvent;
import cn.lc.commonlibrary.RabbitEvent.PostLikeCollectEvent;
import cn.lc.postservice.Mapper.PostMapper;
import cn.lc.postservice.POJO.Post;
import cn.lc.postservice.mq.RabbitConfig;
import cn.lc.postservice.mq.produce.PostProduce;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class PostLikeCollectConsumer {
    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostProduce postProduce;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public static final String QUEUE = RabbitConfig.POST_LIKE_FAVORITE_QUEUE;

    @RabbitListener(queues = QUEUE)
    public void updatePostLikeCount(PostLikeCollectEvent postLikeCollectEvent, Message message) {
        if (isDuplicate(message, QUEUE)) {
            return;
        }
        log.info("更新帖子喜欢/不喜欢/收藏消息: {}", postLikeCollectEvent);
        switch (postLikeCollectEvent.getOperationType()) {
            case "LIKE":
                postMapper.updatePostLike(postLikeCollectEvent.getPostId(), postLikeCollectEvent.getChangeCount());
                // 同步更新 ES
                syncToEs(postLikeCollectEvent.getPostId());
                break;
            case "COLLECT":
                postMapper.updatePostCollect(postLikeCollectEvent.getPostId(), postLikeCollectEvent.getChangeCount());
                break;
            default:
                break;
        }

    }

    private void syncToEs(Long postId) {
        try {
            Post post = postMapper.getPostById(postId);
            if (post != null) {
                EsEvent esEvent = new EsEvent();
                esEvent.setId(post.getId());
                esEvent.setTitle(post.getTitle());
                esEvent.setContent(post.getContent());
                esEvent.setUserId(post.getUserId());
                esEvent.setLikeCount((int) post.getLikeCount());
                esEvent.setDoType("update");
                esEvent.setCreateTime(LocalDateTime.now());
                postProduce.sendWritePostMessageToEs(esEvent);
                log.info("点赞后同步 ES 成功: {}", postId);
            }
        } catch (Exception e) {
            log.error("点赞后同步 ES 失败: {}", postId, e);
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
