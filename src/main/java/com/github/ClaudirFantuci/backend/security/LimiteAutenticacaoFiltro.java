package com.github.ClaudirFantuci.backend.security;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(0)
public class LimiteAutenticacaoFiltro extends OncePerRequestFilter {
    private final Map<String, Janela> tentativas = new HashMap<>();
    private record Janela(long inicio, int quantidade) {}

    private synchronized boolean permitir(String endereco) {
        long agora = System.currentTimeMillis();
        tentativas.entrySet().removeIf(item -> agora - item.getValue().inicio() >= 60_000);
        Janela janela = tentativas.get(endereco);
        if (janela == null) {
            if (tentativas.size() >= 10_000) return false;
            tentativas.put(endereco, new Janela(agora, 1));
            return true;
        }
        if (janela.quantidade() >= 20) return false;
        tentativas.put(endereco, new Janela(janela.inicio(), janela.quantidade() + 1));
        return true;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws IOException, ServletException {
        String caminho = request.getServletPath();
        if ("POST".equals(request.getMethod()) && caminho.startsWith("/autenticacao/")
                && !permitir(request.getRemoteAddr())) {
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            new com.fasterxml.jackson.databind.ObjectMapper().findAndRegisterModules().writeValue(response.getWriter(), new com.github.ClaudirFantuci.backend.dto.ErrorResponse(429, "Limite de tentativas", "Muitas tentativas. Aguarde um minuto e tente novamente.", caminho, null));
            return;
        }
        chain.doFilter(request, response);
    }
}
