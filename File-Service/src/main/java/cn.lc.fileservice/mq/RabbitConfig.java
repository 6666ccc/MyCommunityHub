package cn.lc.fileservice.mq;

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
 * @author lc
 */
@Configuration
public class RabbitConfig {
    // 交换机名称
    public static final String EXCHANGE = "postDelete-exchange";
    // 图片删除队列名称
    public static final String IMAGE_DELETE_QUEUE = "imageDelete-queue";
    // 路由键
    public static final String IMAGE_DELETE_ROUTING_KEY = "imageDelete-routing-key";

    // 创建交换机
    @Bean
    public DirectExchange postExchange() {
        return new DirectExchange(EXCHANGE);
    }

    // 创建图片删除队列
    @Bean
    public Queue imageQueue() {
        return new Queue(IMAGE_DELETE_QUEUE);
    }

    // 将图片删除队列绑定到交换机
    @Bean
    public Binding imageBinding() {
        return BindingBuilder
                .bind(imageQueue())
                .to(postExchange())
                .with(IMAGE_DELETE_ROUTING_KEY);
    }

    // 消息转换器：JSON 序列化
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitTemplate 使用 JSON 消息转换器

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2JsonMessageConverter());
        return template;
    }

}
