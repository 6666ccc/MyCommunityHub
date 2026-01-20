package cn.lc.commentservice.mq.consumer;


import cn.lc.commentservice.Mapper.CommentMapper;
import cn.lc.commonlibrary.RabbitEvent.DeleteImagesEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CommentDeleteConsumer {
    @Autowired
    private CommentMapper commentMapper;

    // 队列名称
    public static final String QUEUE = "postDelete-queue";
    @RabbitListener(queues = QUEUE)
    public void handleDeleteCommentByPostId(DeleteImagesEvent event) {
        try {
            commentMapper.deleteCommentByPostId(event.getArticleId());
            log.info("删除文章id为{}的评论成功", event.getArticleId());
        }catch (Exception e){
            log.error("删除文章id为{}的评论失败", event.getArticleId(), e);
        }
    }
}
