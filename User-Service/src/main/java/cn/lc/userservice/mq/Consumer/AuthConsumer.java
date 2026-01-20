package cn.lc.userservice.mq.Consumer;

import cn.lc.userservice.Mapper.UserMapper;
import cn.lc.userservice.POJO.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class AuthConsumer {

    @Autowired
    private UserMapper userInfoMapper;

    /**
     * 监听注册队列，完成用户信息初始化
     */
    @RabbitListener(queues = "auth.register.queue")
    public void handleUserRegister(Map<String, Object> message) {
        log.info("User-Service 接收到注册消息: {}", message);

        try {
            // 1. 解析消息内容
            // 注意：RabbitMQ 传输 Long 类型时可能会变成 Integer，String.valueOf 最稳妥
            Long userId = Long.valueOf(message.get("userId").toString());
            String username = (String) message.get("username");

            // 2. 检查该用户是否已经初始化（幂等性处理，防止重复消费）
            if (userInfoMapper.findById(userId) != null) {
                log.warn("用户资料已存在，跳过初始化: userId={}", userId);
                return;
            }

            // 3. 构建初始用户信息
            UserInfo userInfo = UserInfo.builder()
                    .userId(userId)
                    .nickname("用户_" + username) // 默认昵称
                    .avatar("https://api.dicebear.com/7.x/adventurer/svg?seed=" + username)
                    .bio("这个家伙很懒，什么都没有留下。")
                    .gender(0)
                    .build();

            // 4. 写入数据库
            userInfoMapper.initUserInfo(userInfo);

            log.info("用户资料初始化成功: userId={}", userId);

        } catch (Exception e) {
            // 这里可以加入重试机制或死信队列处理
            log.error("用户资料初始化失败: {}", e.getMessage(), e);
        }
    }
}