package com.github.ClaudirFantuci.backend.config;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.websocket.DeploymentException;
import jakarta.websocket.server.ServerContainer;
import jakarta.websocket.server.ServerEndpointConfig;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.github.ClaudirFantuci.backend.websocket.*;

@Configuration
public class ConfiguracaoWebSocket {
    @Bean
    ServletListenerRegistrationBean<ServletContextListener> registrarLeilaoSocket(
            ObjectProvider<LeilaoSocketHub> hub,
            @Value("${leilao.websocket-origins:http://localhost:5173,http://127.0.0.1:5173,http://localhost:3000}") String origens) {
        Set<String> permitidas = Arrays.stream(origens.split(",")).map(String::trim).collect(Collectors.toSet());
        // O Tomcat incluído no starter-web já fornece a API Jakarta WebSocket.
        return new ServletListenerRegistrationBean<>(new ServletContextListener() {
            @Override
            public void contextInitialized(ServletContextEvent event) {
                var container = (ServerContainer) event.getServletContext().getAttribute(ServerContainer.class.getName());
                if (container == null) throw new IllegalStateException("Servidor WebSocket indisponível");
                var configurador = new ServerEndpointConfig.Configurator() {
                    @Override public boolean checkOrigin(String origin) { return origin != null && permitidas.contains(origin); }
                    @Override public <T> T getEndpointInstance(Class<T> tipo) {
                        return tipo.cast(new LeilaoSocketEndpoint(hub.getObject()));
                    }
                };
                try {
                    container.addEndpoint(ServerEndpointConfig.Builder.create(LeilaoSocketEndpoint.class, "/ws/leiloes/{id}")
                            .configurator(configurador).build());
                } catch (DeploymentException e) { throw new IllegalStateException("Não foi possível registrar WebSocket", e); }
            }
        });
    }
}
