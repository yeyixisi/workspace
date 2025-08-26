package com.example.spsever.interceptor;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.example.spsever.utils.JwtUtil;
import com.example.spsever.utils.UserSession;
import com.example.spsever.utils.UserSessionPrincipal;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;



@Slf4j
@Component
public class WebSocketInboundInterceptor implements ChannelInterceptor {
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }

        //建立连接
        if (Objects.equals(accessor.getCommand(), StompCommand.CONNECT)) {
            try {
                connect(message, accessor);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return message;
    }

    /**
     * 建立会话
     *
     * @param message
     * @param accessor
     */
    private void connect(Message<?> message, StompHeaderAccessor accessor) throws Exception {
        String token = accessor.getFirstNativeHeader("Authorization");
        if (!org.springframework.util.StringUtils.hasText(token) || !token.startsWith("Bearer ")) {
            throw new MessageDeliveryException("not start with bearer token");
        }

        token = token.substring(7);//取出token部分
        if (StringUtils.isEmpty(token)) {
            throw new MessageDeliveryException("token missing!");
        }
        Claims claims = JwtUtil.parseJWT(token,JwtUtil.ACCESS_TOKEN);
        String userId = claims.getSubject();
        if (StringUtils.isEmpty(userId)) {
            throw new MessageDeliveryException("userId missing!");
        }
        String simpleSessionId = (String) message.getHeaders().get(SimpMessageHeaderAccessor.SESSION_ID_HEADER);
        log.info(simpleSessionId);
        UserSession userSession = new UserSession();
        userSession.setSimpleSessionId(simpleSessionId);
        userSession.setUserId(userId);
        userSession.setCreateTime(LocalDateTime.now());
        log.info(String.valueOf(userSession));
        //关联用户的会话。通过msgOperations.convertAndSendToUser(username, "/topic/subNewMsg", msg); 此方法，可以发送给用户消息
        accessor.setUser(new UserSessionPrincipal(userSession));
    }
}
