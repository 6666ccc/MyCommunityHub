package cn.lc.postservice.mq.produce;

import cn.lc.commonlibrary.RabbitEvent.DeleteImagesEvent;
import cn.lc.commonlibrary.RabbitEvent.EsEvent;
import cn.lc.commonlibrary.RabbitEvent.PostLikeCollectEvent;
import cn.lc.postservice.mq.RabbitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class PostProduce {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 删除帖子需要使用的mq
     *
     * @param deleteCommentEvent
     */

    // 发送删除帖子评论消息
    public void sendDeleteCommentMessage(DeleteImagesEvent deleteCommentEvent) {
        log.info("发送删除评论消息: {}", deleteCommentEvent);
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.POST_DELETE_ROUTING_KEY, deleteCommentEvent,
                msg -> {
                    msg.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                    return msg;
                });
    }

    // 发送删除帖子图片url消息
    public void sendDeleteImageUrlMessage(DeleteImagesEvent deleteImageUrlEvent) {
        log.info("发送删除图片url消息: {}", deleteImageUrlEvent);
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.IMAGE_URL_ROUTING_KEY, deleteImageUrlEvent,
                msg -> {
                    msg.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                    return msg;
                });
    }

    // 发送删除帖子图片消息,目标是文件删除
    public void sendDeleteImageMessage(DeleteImagesEvent deleteImageEvent) {
        log.info("发送删除图片消息: {}", deleteImageEvent);
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.IMAGE_DELETE_ROUTING_KEY, deleteImageEvent,
                msg -> {
                    msg.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                    return msg;
                });
    }


    //发送喜欢/不喜欢消息;收藏不收藏的消息
    public void sendUpdateCountMessage(Long id, String like, int i) {
        log.info("发送更新帖子喜欢/不喜欢/收藏消息: {}", id);
        PostLikeCollectEvent postLikeCollectEvent = new PostLikeCollectEvent();
        postLikeCollectEvent.setOperationType(like);
        postLikeCollectEvent.setPostId(id);
        postLikeCollectEvent.setChangeCount(i);

        rabbitTemplate.convertAndSend(RabbitConfig.POST_LIKE_FAVORITE_EXCHANGE, RabbitConfig.POST_LIKE_FAVORITE_ROUTING_KEY, postLikeCollectEvent,
                msg -> {
                    msg.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                    return msg;
                });
    }

    //发送写帖子的消息给es确保可以被搜索到
     public void sendWritePostMessageToEs(EsEvent esEvent) {
        log.info("发送写帖子消息: {}", esEvent);
        rabbitTemplate.convertAndSend(RabbitConfig.ES_EXCHANGE, RabbitConfig.POST_ES_ROUTING_KEY, esEvent,
                msg -> {
                    msg.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                    return msg;
                });
    }



}
