package cn.lc.notificationservice.WebSocket;

import cn.lc.notificationservice.POJO.Notification;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@ServerEndpoint("/ws/notification/{userId}")
public class NotificationWebSocketServer {

    private static final Map<Long, Session> SESSION_MAP = new ConcurrentHashMap<>();

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        if (userId == null) {
            try {
                session.close();
            } catch (IOException e) {
                log.error("关闭非法连接失败", e);
            }
            return;
        }
        SESSION_MAP.put(userId, session);
        log.info("WebSocket 建立连接, userId={}", userId);
    }

    @OnMessage
    public void onMessage(String message, Session session, @PathParam("userId") Long userId) {
        log.debug("收到客户端消息 userId={}, msg={}", userId, message);
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") Long userId) {
        if (userId != null) {
            SESSION_MAP.remove(userId);
            log.info("WebSocket 连接关闭, userId={}", userId);
        }
    }

    @OnError
    public void onError(Session session, Throwable error, @PathParam("userId") Long userId) {
        log.error("WebSocket 发生错误, userId=" + userId, error);
    }

    public static void sendNotification(Notification notification) {
        if (notification == null || notification.getToUserId() == null) {
            return;
        }
        Session session = SESSION_MAP.get(notification.getToUserId());
        if (session == null || !session.isOpen()) {
            return;
        }
        try {
            String json = OBJECT_MAPPER.writeValueAsString(notification);
            session.getBasicRemote().sendText(json);
        } catch (JsonProcessingException e) {
            log.error("序列化通知失败", e);
        } catch (IOException e) {
            log.error("通过 WebSocket 发送通知失败", e);
        }
    }
}

