package cn.lc.postservice.mq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Configuration;

/**
 * @author lc
 */
@Configuration  // 添加此注解，标记为配置类
public class RabbitConfig {
    /**
     * 帖子删除队列
     */
    // 交换机名称
    public static final String EXCHANGE = "postDelete-exchange";
    // 帖子评论删除队列名称
    public static final String POST_COMMENT_DELETE_QUEUE = "postDelete-queue";
    // 图片删除队列名称
    public static final String IMAGE_DELETE_QUEUE = "imageDelete-queue";
    // url删除队列名称
    public static final String IMAGE_URL_QUEUE = "imageUrlDelete-queue";
    // 路由键
    public static final String POST_DELETE_ROUTING_KEY = "postDelete-routing-key";
    public static final String IMAGE_DELETE_ROUTING_KEY = "imageDelete-routing-key";
    public static final String IMAGE_URL_ROUTING_KEY = "imageUrlDelete-routing-key";



    // 创建交换机
    @Bean
    public DirectExchange postExchange() {
        return new DirectExchange(EXCHANGE);
    }

    // 创建评论删除队列
    @Bean
    public Queue postQueue() {
        return new Queue(POST_COMMENT_DELETE_QUEUE);
    }

    //创建url删除队列
    @Bean
    public Queue urlQueue() {
        return new Queue(IMAGE_URL_QUEUE);
    }

    // 创建图片删除队列
    @Bean
    public Queue imageQueue() {
        return new Queue(IMAGE_DELETE_QUEUE);
    }

    // 将评论删除队列绑定到交换机
    @Bean
    public Binding postBinding() {
        return BindingBuilder
                .bind(postQueue())
                .to(postExchange())
                .with(POST_DELETE_ROUTING_KEY);
    }

    // 将图片删除队列绑定到交换机
    @Bean
    public Binding imageBinding() {
        return BindingBuilder
                .bind(imageQueue())
                .to(postExchange())

                .with(IMAGE_DELETE_ROUTING_KEY);
    }

    // 将url删除队列绑定到交换机
    @Bean
    public Binding urlBinding() {
        return BindingBuilder
                .bind(urlQueue())
                .to(postExchange())
                .with(IMAGE_URL_ROUTING_KEY);
    }


    /**
     * 帖子喜欢/收藏队列
     *
     * @return
     */
    // 交换机名称
    public static final String POST_LIKE_FAVORITE_EXCHANGE = "postLike-exchange";
    // 帖子收藏队列名称
    public static final String POST_LIKE_FAVORITE_QUEUE = "postLike-queue";
    // 路由键
    public static final String POST_LIKE_FAVORITE_ROUTING_KEY = "postLike-routing-key";

    @Bean
    public DirectExchange postLikeExchange() {
        return new DirectExchange(POST_LIKE_FAVORITE_EXCHANGE);
    }


    @Bean
    public Queue postLikeQueue() {
        return new Queue(POST_LIKE_FAVORITE_QUEUE);
    }


    // 将帖子喜欢收藏队列绑定到交换机
    @Bean
    public Binding postLikeBinding() {
        return BindingBuilder
                .bind(postLikeQueue())
                .to(postLikeExchange())
                .with(POST_LIKE_FAVORITE_ROUTING_KEY);
    }




    // 定义ES事件
    public static final String ES_EXCHANGE = "es-sync-exchange";
    public static final String POST_ES_QUEUE = "post-es-queue";
    public static final String POST_ES_ROUTING_KEY = "post.es.sync";
    /**
     * ES 同步队列
     *
     * @return
     */
    @Bean
    public DirectExchange esExchange() {
        return new DirectExchange(ES_EXCHANGE, true, false);
    }

    @Bean
    public Queue postEsQueue() {
        return new Queue(POST_ES_QUEUE, true);
    }

    @Bean
    public Binding postEsBinding() {
        return BindingBuilder
                .bind(postEsQueue())
                .to(esExchange())
                .with(POST_ES_ROUTING_KEY);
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
