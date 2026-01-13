package com.dhj;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Configuration
@EnableWebSocket // 开启WebSocket支持
public class WebSocketConfig implements WebSocketConfigurer {

    private final TextWebSocketHandler webSocketHandler;

    // 注入自定义的WebSocket处理器
    public WebSocketConfig(TextWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 配置WebSocket访问路径，允许跨域
        registry.addHandler(webSocketHandler, "/ws/connect")
                .setAllowedOrigins("*"); // 开发环境允许所有跨域，生产环境指定具体域名
    }
}