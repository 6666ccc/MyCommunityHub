package cn.lc.postservice.mq.consumer;

import cn.lc.commonlibrary.RabbitEvent.EsEvent;
import cn.lc.commonlibrary.RabbitEvent.PostLikeCollectEvent;
import cn.lc.postservice.Mapper.PostMapper;
import cn.lc.postservice.POJO.Post;
import cn.lc.postservice.mq.RabbitConfig;
import cn.lc.postservice.mq.produce.PostProduce;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class PostLikeCollectConsumer {
    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostProduce postProduce;

    public static final String QUEUE = RabbitConfig.POST_LIKE_FAVORITE_QUEUE;

    @RabbitListener(queues = QUEUE)
    public void updatePostLikeCount(PostLikeCollectEvent postLikeCollectEvent) {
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
}
