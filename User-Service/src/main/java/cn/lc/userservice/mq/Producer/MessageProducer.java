package cn.lc.userservice.mq.Producer;

import cn.lc.commonlibrary.RabbitEvent.DeleteImagesEvent;
import cn.lc.userservice.mq.RabbitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.UUID;
@Component
@Slf4j
public class MessageProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送删除头像的消息
     * @param deleteImagesEvent 旧头像的 URL 或存储路径
     */
    public void sendAvatarDeleteMessage(DeleteImagesEvent deleteImagesEvent) {
        log.info("准备发送删除头像消息，URL: {}", deleteImagesEvent);

        // 发送到 file-service 监听的交换机和特定路由键
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE,
                RabbitConfig.IMAGE_DELETE_ROUTING_KEY,
                deleteImagesEvent,
                msg -> {
                    msg.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                    return msg;
                }
        );

        log.info("删除头像消息已发送至交换机: {}", RabbitConfig.EXCHANGE);
    }
}
