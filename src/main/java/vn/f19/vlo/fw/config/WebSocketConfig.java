package vn.f19.vlo.fw.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.lang.NonNull;

import java.security.Principal;
import java.util.Map;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enable a simple in-memory message broker to carry messages back to client
        config.enableSimpleBroker("/topic", "/queue");
        // Set application destination prefix
        config.setApplicationDestinationPrefixes("/app");
        // Set user destination prefix for private messages
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Register WebSocket endpoint with handshake interceptor
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .addInterceptors(new UserHandshakeInterceptor())
                .withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new UserChannelInterceptor());
    }

    /**
     * WebSocket handshake interceptor to capture userId from connection headers
     * and store it in session attributes for user-specific messaging
     */
    private static class UserHandshakeInterceptor implements HandshakeInterceptor {

        @Override
        public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                     WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
            
            // Extract userId from query parameters
            String query = request.getURI().getQuery();
            if (query != null && query.contains("userId=")) {
                String[] params = query.split("&");
                for (String param : params) {
                    if (param.startsWith("userId=")) {
                        String userId = param.substring("userId=".length());
                        attributes.put("userId", userId);
                        System.out.println("WebSocket handshake: userId=" + userId + " stored in session");
                        break;
                    }
                }
            }
            
            // Check for userId in headers as fallback
            if (!attributes.containsKey("userId")) {
                String userIdHeader = request.getHeaders().getFirst("userId");
                if (userIdHeader != null && !userIdHeader.isEmpty()) {
                    attributes.put("userId", userIdHeader);
                    System.out.println("WebSocket handshake: userId=" + userIdHeader + " from header stored in session");
                }
            }
            
            return true; // Allow the handshake to proceed
        }

        @Override
        public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                 WebSocketHandler wsHandler, Exception exception) {
            // Nothing to do after handshake
        }
    }

    /**
     * Channel interceptor to set user principal for proper user-specific messaging
     */
    private static class UserChannelInterceptor implements ChannelInterceptor {
        
        @Override
        public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
            SimpMessageHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, SimpMessageHeaderAccessor.class);
            
            if (accessor != null && accessor.getSessionAttributes() != null) {
                String userId = (String) accessor.getSessionAttributes().get("userId");
                if (userId != null && accessor.getUser() == null) {
                    // Set user principal for convertAndSendToUser to work
                    accessor.setUser(new UserPrincipal(userId));
                    System.out.println("WebSocket: User principal set for userId=" + userId);
                }
            }
            
            return message;
        }
    }

    /**
     * Simple user principal implementation for WebSocket user identification
     */
    private static class UserPrincipal implements Principal {
        private final String name;

        public UserPrincipal(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }
} 