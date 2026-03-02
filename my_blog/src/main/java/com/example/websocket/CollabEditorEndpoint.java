package com.example.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
@ServerEndpoint("/collab/{documentId}")
public class CollabEditorEndpoint {

    // 存储文档ID -> 用户会话的映射
    private static final ConcurrentHashMap<String, CopyOnWriteArraySet<Session>> sessions = new ConcurrentHashMap<>();

    /**
     * 用户连接时触发
     */
    @OnOpen
    public void onOpen(@PathParam("documentId") String documentId, Session session) {
        // ✅ 确保文档 ID 对应的集合存在
        CopyOnWriteArraySet<Session> docSessions = sessions.computeIfAbsent(documentId, k -> new CopyOnWriteArraySet<>());
        docSessions.add(session);
        log.info("用户加入协作文档: {}，当前在线人数: {}", documentId, docSessions.size());
    }

    /**
     * 收到客户端消息时触发（Yjs 的更新数据）
     */
    @OnMessage
    public void onMessage(String message, @PathParam("documentId") String documentId, Session session) {
        log.info("收到消息: {} from {}", message, session.getId());

        // ✅ 获取文档的所有会话
        CopyOnWriteArraySet<Session> docSessions = sessions.get(documentId);
        if (docSessions != null) {
            for (Session s : docSessions) {
                if (!s.equals(session)) {
                    try {
                        s.getBasicRemote().sendText(message);
                        log.info("广播消息给: {}", s.getId()); // 👈 添加这行
                    } catch (IOException e) {
                        log.error("发送更新失败", e);
                        docSessions.remove(s); // 移除失效连接
                    }
                }
            }
        } else {
            log.warn("文档 {} 没有在线用户", documentId);
        }
    }

    /**
     * 用户断开连接时触发
     */
    @OnClose
    public void onClose(@PathParam("documentId") String documentId, Session session) {
        CopyOnWriteArraySet<Session> docSessions = sessions.get(documentId);
        if (docSessions != null) {
            docSessions.remove(session);
            if (docSessions.isEmpty()) {
                sessions.remove(documentId); // 清理空文档
            }
            log.info("用户离开协作文档: {}，当前在线人数: {}", documentId, docSessions.size());
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("WebSocket 错误", throwable);
    }
}