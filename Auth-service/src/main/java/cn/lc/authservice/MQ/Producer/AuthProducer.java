package cn.lc.authservice.mq.producer;

import cn.lc.authservice.mq.RabbitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class AuthProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送注册成功消息
     * @param userId   雪花算法生成的ID
     * @param username 用户名
     * @param email    邮箱
     */
    public void sendRegisterMessage(Long userId, String username, String email) {
        // 1. 构建消息体
        Map<String, Object> message = new HashMap<>();
        message.put("userId", userId);
        message.put("username", username);
        message.put("email", email);
        message.put("createTime", System.currentTimeMillis());

        log.info("准备发送注册异步消息 [Exchange: {}, RoutingKey: {}], 消息内容: {}",
                RabbitConfig.AUTH_EXCHANGE, RabbitConfig.REGISTER_ROUTING_KEY, message);

        try {
            // 2. 执行发送
            rabbitTemplate.convertAndSend(
                    RabbitConfig.AUTH_EXCHANGE,
                    RabbitConfig.REGISTER_ROUTING_KEY,
                    message,
                    msg -> {
                        msg.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                        return msg;
                    }
            );
            log.info("注册异步消息发送成功, userId: {}", userId);
        } catch (Exception e) {
            // 3. 异常处理 (生产环境建议加入重试机制或记录到异常表)
            log.error("注册异步消息发送失败! userId: {}, 原因: {}", userId, e.getMessage());
        }
    }
}
