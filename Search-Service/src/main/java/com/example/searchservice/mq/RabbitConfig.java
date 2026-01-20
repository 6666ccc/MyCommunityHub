package com.example.searchservice.mq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置（ES 同步）
 * 配置用于Elasticsearch同步的RabbitMQ交换机、队列和绑定关系
 */
@Configuration
public class RabbitConfig {

    /**
     * ES 同步交换机
     */
    public static final String ES_EXCHANGE = "es-sync-exchange";

    /**
     * 帖子 ES 同步队列
     */
    public static final String POST_ES_QUEUE = "post-es-queue";

    /**
     * 帖子 ES 路由键
     */
    public static final String POST_ES_ROUTING_KEY = "post.es.sync";

    /**
     * 创建ES同步交换机
     *
     * @return DirectExchange 交换机实例，持久化，不自动删除
     */
    @Bean
    public DirectExchange esExchange() {
        return new DirectExchange(ES_EXCHANGE, true, false);
    }

    /**
     * 创建帖子ES同步队列
     *
     * @return Queue 队列实例，持久化
     */
    @Bean
    public Queue postEsQueue() {
        return new Queue(POST_ES_QUEUE, true);
    }

    /**
     * 创建帖子ES同步绑定关系
     * 将队列绑定到交换机，使用指定的路由键
     *
     * @return Binding 绑定实例
     */
    @Bean
    public Binding postEsBinding() {
        return BindingBuilder
                .bind(postEsQueue())
                .to(esExchange())
                .with(POST_ES_ROUTING_KEY);
    }

    /**
     * 创建JSON消息转换器
     * 用于将消息对象序列化为JSON格式
     *
     * @return Jackson2JsonMessageConverter JSON消息转换器实例
     */
    // 消息转换器：JSON 序列化
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
