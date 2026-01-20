package cn.lc.userservice.mq;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author lc
 */
@Configuration
public class RabbitConfig {

    // ==================== 帖子删除相关 ====================
    public static final String EXCHANGE = "postDelete-exchange";
    public static final String IMAGE_DELETE_QUEUE = "imageDelete-queue";
    public static final String IMAGE_DELETE_ROUTING_KEY = "imageDelete-routing-key";

    // ==================== 注册开户相关 (需与 Auth-Service 保持一致) ====================
    public static final String AUTH_EXCHANGE = "auth.exchange";
    public static final String REGISTER_QUEUE = "auth.register.queue";
    public static final String REGISTER_ROUTING_KEY = "auth.register.routing";

    // -------------------- 1. 帖子相关 Bean --------------------
    @Bean
    public DirectExchange postExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue imageQueue() {
        return new Queue(IMAGE_DELETE_QUEUE);
    }

    @Bean
    public Binding imageBinding() {
        return BindingBuilder.bind(imageQueue()).to(postExchange()).with(IMAGE_DELETE_ROUTING_KEY);
    }

    // -------------------- 2. 注册相关 Bean (新增) --------------------
    @Bean
    public DirectExchange authExchange() {
        return new DirectExchange(AUTH_EXCHANGE);
    }

    @Bean
    public Queue registerQueue() {
        return new Queue(REGISTER_QUEUE, true);
    }

    @Bean
    public Binding registerBinding() {
        return BindingBuilder.bind(registerQueue()).to(authExchange()).with(REGISTER_ROUTING_KEY);
    }

    // -------------------- 3. 公用基础配置 --------------------

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2JsonMessageConverter());
        return template;
    }
}