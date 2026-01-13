# HTTP长连接与WebSocket区别演示项目
本项目基于**SpringBoot**实现，通过实际代码示例直观展示HTTP长连接（含轮询/长轮询）与WebSocket协议的核心差异，帮助理解两种通信方式的适用场景与底层特性。
<img width="831" height="895" alt="image" src="https://github.com/user-attachments/assets/c04b42ec-de98-487b-9491-6161f9682221" />
<img width="1035" height="356" alt="image" src="https://github.com/user-attachments/assets/33509988-38ba-4b86-8a7c-cd93f91ad323" />
## 核心区别说明
### 1. 通信模式
- **HTTP长连接**：基于HTTP/1.1的`Keep-Alive`机制实现长连接，但本质是**半双工通信**——数据传输只能单向进行（客户端发起请求→服务端响应），服务端无法主动向客户端推送数据。
- **WebSocket**：基于TCP的全双工通信协议，握手完成后客户端与服务端可双向、实时传输数据，服务端可主动推送数据给客户端，无需客户端先发起请求。

### 2. 应用场景
- **HTTP长连接（轮询/长轮询）**：适用于交互频率低、服务端推送需求简单的场景（如登录状态同步、简单通知）。通过「定时轮询」（客户端定时发请求查数据）或「长轮询（Comet）」（服务端挂起请求直到有数据/超时）模拟服务端推送效果。
- **WebSocket**：适用于客户端与服务端高频、实时交互的场景（如网页游戏、在线聊天、实时数据监控），无需频繁建立/断开连接，交互效率更高。

### 3. 通信开销
- **HTTP长连接**：即便复用连接，每次通信仍需携带完整的HTTP请求头/响应头，额外开销大。
- **WebSocket**：仅在握手阶段使用HTTP协议，握手完成后采用轻量级的帧格式传输数据，仅包含少量控制字段，后续通信开销极小。

## 项目目录结构
```
http-ws/
├── src/
│   ├── main/
│   │   ├── java/com/example/httpws/  # 核心代码目录
│   │   │   ├── HttpWsApplication.java  # SpringBoot启动类
│   │   │   ├── http/                  # HTTP长连接（轮询+长轮询）相关
│   │   │   │   └── LongConnectionController.java  # 处理轮询/长轮询请求
│   │   │   └── websocket/             # WebSocket相关
│   │   │       ├── WebSocketConfig.java  # WebSocket配置类
│   │   │       └── WsServerEndpoint.java # WebSocket端点（双向通信）
│   │   ├── resources/
│   │   │   ├── static/                # 前端静态页面
│   │   │   │   ├── http-client.html   # HTTP长连接客户端页面
│   │   │   │   └── ws-client.html     # WebSocket客户端页面
│   │   │   └── application.properties # SpringBoot配置文件
│   └── test/                          # 测试目录（可选）
├── .gitignore                         # Git忽略文件
├── pom.xml                            # Maven依赖配置
└── README.md                          # 项目说明文档
```

## 快速开始
### 环境准备
- JDK 8+（推荐JDK 11/17）
- Maven 3.6+ 或 Gradle 7+（本示例以Maven为例）
- 任意浏览器（用于访问前端页面）

### 依赖说明（pom.xml核心依赖）
```xml
<!-- SpringBoot Web核心依赖（处理HTTP请求） -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<!-- SpringBoot WebSocket依赖 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>
<!-- 可选：lombok简化代码 -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

### 运行项目
#### 1. 启动SpringBoot应用
- 方式1：直接运行`src/main/java/com/example/httpws/HttpWsApplication.java`的`main`方法；
- 方式2：通过Maven命令启动：
  ```bash
  cd http-ws
  mvn spring-boot:run
  ```

#### 2. 访问示例页面
应用启动后，默认端口为8080（可在`application.properties`中修改`server.port`），访问以下页面测试：
- HTTP长连接示例：http://localhost:8080/http-client.html
- WebSocket示例：http://localhost:8080/ws-client.html

## 核心代码说明
### 1. HTTP长连接（轮询/长轮询）
`LongConnectionController.java` 核心逻辑：
```java
package com.example.httpws.http;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

@RestController
public class LongConnectionController {

    // 定时轮询：直接返回最新数据
    @GetMapping("/polling")
    public String polling() {
        return "定时轮询 - 服务端当前时间：" + System.currentTimeMillis();
    }

    // 长轮询：挂起请求直到有数据/超时
    @GetMapping("/long-polling")
    public String longPolling() {
        try {
            // 模拟服务端等待数据（最多挂起5秒）
            for (int i = 0; i < 5; i++) {
                TimeUnit.SECONDS.sleep(1);
                // 模拟「有新数据」的场景，可根据业务逻辑调整
                if (Math.random() > 0.7) {
                    return "长轮询 - 服务端推送新数据：" + System.currentTimeMillis();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // 超时无数据，返回空/默认值
        return "长轮询 - 超时无新数据";
    }
}
```

### 2. WebSocket双向通信
#### （1）WebSocket配置类
`WebSocketConfig.java`：
```java
package com.example.httpws.websocket;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration
public class WebSocketConfig {
    // 注册WebSocket端点处理器
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
```

#### （2）WebSocket端点实现
`WsServerEndpoint.java`：
```java
package com.example.httpws.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
@ServerEndpoint("/ws/connect")
public class WsServerEndpoint {

    // 存储所有在线会话（线程安全）
    private static final CopyOnWriteArraySet<Session> SESSIONS = new CopyOnWriteArraySet<>();

    // 连接建立时触发
    @OnOpen
    public void onOpen(Session session) {
        SESSIONS.add(session);
        log.info("客户端连接成功：{}，当前在线数：{}", session.getId(), SESSIONS.size());
        // 服务端主动推送欢迎消息
        sendMessage(session, "WebSocket连接成功！服务端已就绪");
    }

    // 接收客户端消息时触发
    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("收到客户端{}消息：{}", session.getId(), message);
        // 1. 回复当前客户端
        sendMessage(session, "服务端已收到消息：" + message);
        // 2. 广播给所有在线客户端（可选）
        broadcast("客户端" + session.getId() + "：" + message);
    }

    // 连接关闭时触发
    @OnClose
    public void onClose(Session session) {
        SESSIONS.remove(session);
        log.info("客户端断开连接：{}，当前在线数：{}", session.getId(), SESSIONS.size());
    }

    // 服务端主动发送消息给单个客户端
    private void sendMessage(Session session, String message) {
        try {
            session.getBasicRemote().sendText(message);
        } catch (IOException e) {
            log.error("发送消息失败", e);
        }
    }

    // 服务端广播消息给所有客户端
    private void broadcast(String message) {
        for (Session session : SESSIONS) {
            sendMessage(session, message);
        }
    }
}
```

## 效果验证
### 1. HTTP长连接
- 访问`http-client.html`，可观察「定时轮询」每隔N秒发起一次HTTP请求，「长轮询」请求会被服务端挂起直到有数据/超时；
- 核心特点：**所有数据推送均由客户端主动发起请求触发，服务端无法主动推送**。

### 2. WebSocket
- 访问`ws-client.html`，连接成功后可向服务端发送消息，服务端实时回复并广播；
- 核心特点：**连接建立后，服务端可主动推送消息（如定时推送、事件触发推送），客户端无需频繁发起请求**。

## 总结
- 若业务场景仅需「客户端主动查询、服务端被动响应」，且交互频率低，HTTP长连接（轮询/长轮询）是低成本选择；
- 若需要「实时双向交互、服务端主动推送」，WebSocket是更高效、更贴合需求的方案，能显著降低通信开销与延迟；
- 本项目基于SpringBoot原生能力实现，生产环境中可结合实际需求补充：鉴权、连接异常重连、消息序列化、负载均衡（如WebSocket集群需借助Redis发布订阅）等能力。
