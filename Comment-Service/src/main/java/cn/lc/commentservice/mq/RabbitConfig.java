package cn.lc.commentservice.mq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置（支持 JSON 消息）
 */
@Configuration
public class RabbitConfig {

    /* ========= 点赞事件 ========= */
    public static final String LIKE_EXCHANGE = "like.exchange";
    public static final String LIKE_QUEUE = "like.queue";
    public static final String LIKE_ROUTING_KEY = "like.action";

    @Bean
    public DirectExchange likeExchange() {
        return new DirectExchange(LIKE_EXCHANGE);
    }

    @Bean
    public Queue likeQueue() {
        return new Queue(LIKE_QUEUE, true);
    }

    @Bean
    public Binding likeBinding() {
        return BindingBuilder
                .bind(likeQueue())
                .to(likeExchange())
                .with(LIKE_ROUTING_KEY);
    }

    /* ========= 删除评论事件 ========= */
    public static final String DELETE_EXCHANGE = "postDelete-exchange";
    public static final String DELETE_QUEUE = "postDelete-queue";
    public static final String DELETE_ROUTING_KEY = "postDelete-routing-key";

    @Bean
    public DirectExchange deleteExchange() {
        return new DirectExchange(DELETE_EXCHANGE);
    }

    @Bean
    public Queue deleteQueue() {
        return new Queue(DELETE_QUEUE, true);
    }

    @Bean
    public Binding deleteBinding() {
        return BindingBuilder
                .bind(deleteQueue())
                .to(deleteExchange())
                .with(DELETE_ROUTING_KEY);
    }

    /* ========= 公共 ========= */
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
