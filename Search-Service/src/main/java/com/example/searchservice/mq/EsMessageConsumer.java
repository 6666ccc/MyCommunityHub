package com.example.searchservice.mq;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import cn.lc.commonlibrary.RabbitEvent.EsEvent; // 确保引用了你定义的那个类
import com.example.searchservice.POJO.PostDocument;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 帖子搜索服务 - 消费者
 */
@Slf4j
@Component
public class EsMessageConsumer {

    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 对应你配置类里的队列名
    private static final String POST_ES_QUEUE = "post-es-queue";
    // 对应你 PostDocument 里的索引名
    private static final String INDEX_NAME = "post_index";

    @RabbitListener(queues = POST_ES_QUEUE)
    public void consume(EsEvent esEvent, Message message) {
        if (esEvent == null || esEvent.getDoType() == null) {
            log.warn("收到空消息或非法消息内容");
            return;
        }

        if (isDuplicate(message, POST_ES_QUEUE)) {
            return;
        }

        log.info("接收到 MQ 消息，开始同步 ES: {}", esEvent);

        try {
            String doType = esEvent.getDoType();

            // 根据生产者发送的 doType (add/update/delete) 进行分发
            switch (doType) {
                case "add":
                case "update":
                    handleSaveOrUpdate(esEvent);
                    break;
                case "delete":
                    handleDelete(esEvent);
                    break;
                default:
                    log.warn("未知的操作类型: {}", doType);
            }
        } catch (Exception e) {
            log.error("处理 ES 同步消息失败: {}", esEvent, e);
            // 抛出异常触发重试机制（如果配置了重试）
            throw new RuntimeException("ES 同步异常", e);
        }
    }

    /**
     * 处理新增或更新逻辑
     */
    private void handleSaveOrUpdate(EsEvent esEvent) throws Exception {
        if (esEvent.getId() == null) {
            log.error("收到非法 ES 同步消息：ID 为空，已跳过处理。内容: {}", esEvent);
            return;
        }
        // 1. 将 EsEvent 转换为 PostDocument
        PostDocument doc = new PostDocument();
        // 使用 BeanUtils 拷贝属性（前提是字段名一致：id, title, content, userId, createTime）
        BeanUtils.copyProperties(esEvent, doc);

        // 2. 调用 ES 客户端写入
        elasticsearchClient.index(i -> i
                .index(INDEX_NAME)
                .id(doc.getId().toString()) // ES 的 ID 建议存为 String
                .document(doc)
        );

    }

    /**
     * 处理删除逻辑
     */
    private void handleDelete(EsEvent esEvent) throws Exception {
        if (esEvent.getId() == null) {
            log.warn("删除操作 ID 为空，跳过处理");
            return;
        }

        elasticsearchClient.delete(d -> d
                .index(INDEX_NAME)
                .id(esEvent.getId().toString())
        );

        log.info("ES 索引删除成功: id={}", esEvent.getId());
    }

    private boolean isDuplicate(Message message, String queue) {
        if (message == null || message.getMessageProperties() == null) {
            return false;
        }
        String messageId = message.getMessageProperties().getMessageId();
        if (messageId == null || messageId.isBlank()) {
            return false;
        }
        String key = "mq:dedupe:" + queue + ":" + messageId;
        Boolean first = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.DAYS);
        return first == null || !first;
    }
}
