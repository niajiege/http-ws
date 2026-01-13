package com.dhj;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 自定义WebSocket处理器：处理连接、消息、主动推送
 */
@Component
public class MyWebSocketHandler extends TextWebSocketHandler {
    private static final ConcurrentHashMap<String, WebSocketSession> SESSION = new ConcurrentHashMap<>();
    //定时任务:服务器主动推送消息
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    //连接建立时触发
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("客户端已连接:" + session.getId());
        SESSION.put(session.getId(), session);

        //启动定时任务,每5秒发送消息
        scheduler.scheduleAtFixedRate(() -> {
            String msg = "{\"msg\":\"服务端主动推送（WebSocket）\",\"time\":\"" + LocalTime.now() + "\"}";
            try {
                session.sendMessage(new TextMessage(msg));
            } catch (IOException e) {
                e.printStackTrace();
            }

        }, 0, 5, TimeUnit.SECONDS);
    }

    //接收客户端消息时触发
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String clientMsg = message.getPayload();
        System.out.println("收到客户端消息" + clientMsg);
        //服务端收到回复消息
        String reply = "{\"reply\":\"服务端已收到消息并回复：" + "\",\"time\":\"" + LocalTime.now() + "\"}";
        session.sendMessage(new TextMessage(reply));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        System.out.println("客户端断开连接" + session.getId());
        SESSION.remove(session.getId());
    }
}