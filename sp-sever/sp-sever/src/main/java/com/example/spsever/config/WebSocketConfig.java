package com.example.spsever.config;

import com.example.spsever.interceptor.MyWebSocketInterceptor;
import com.example.spsever.interceptor.WebSocketInboundInterceptor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.broker.BrokerAvailabilityEvent;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.concurrent.DefaultManagedTaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;
@Slf4j
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer, ApplicationListener<BrokerAvailabilityEvent> {
    @Resource
    MyWebSocketInterceptor myWsInterceptor;
    @Resource
    WebSocketInboundInterceptor webSocketInboundInterceptor;
    public WebSocketConfig(WebSocketInboundInterceptor webSocketInboundInterceptor) {
        this.webSocketInboundInterceptor = webSocketInboundInterceptor;
    }
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*").addInterceptors(myWsInterceptor).withSockJS();
    }
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic","/queue")
        //配置stomp协议里, server返回的心跳
//                .setHeartbeatValue(new long[]{10000L, 10000L})
//                //配置发送心跳的scheduler
//                .setTaskScheduler(new DefaultManagedTaskScheduler());
        ;
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");

        // 启用发布顺序保留,对同一会话的消息使用单线程处理队列,禁用并发消息调度
        config.setPreservePublishOrder(true);
    }
    //根据业务需求动态调整（如聊天室设为 10KB，文件传输设为 100MB）
    @Override
    public void configureWebSocketTransport(WebSocketTransportRegistration registry) {
        registry.setMessageSizeLimit(10240).setSendBufferSizeLimit(10240).setSendTimeLimit(3000);
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(webSocketInboundInterceptor);
        registration.taskExecutor().corePoolSize(5)
                .maxPoolSize(20)
                .queueCapacity(500)
                .keepAliveSeconds(30);
    }


    //监听BrokerAvailabilityEvent事件，当消息代理（如RabbitMQ、ActiveMQ等）的可用性状态发生变化时触发。
    @Override
    public void onApplicationEvent(BrokerAvailabilityEvent event) {

        if (!event.isBrokerAvailable()) {
            log.warn("stomp broker is not available!!!!!!!!");
        } else {
            log.info("stomp broker is available");
        }
    }



}

