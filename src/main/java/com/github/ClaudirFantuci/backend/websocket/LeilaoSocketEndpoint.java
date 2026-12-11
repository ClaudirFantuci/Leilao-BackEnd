package com.github.ClaudirFantuci.backend.websocket;

import jakarta.websocket.*;

public class LeilaoSocketEndpoint extends Endpoint {
    private final LeilaoSocketHub hub;
    public LeilaoSocketEndpoint(LeilaoSocketHub hub) { this.hub = hub; }

    @Override
    public void onOpen(Session session, EndpointConfig config) {
        hub.conectar(session);
        if (!session.isOpen()) return;
        session.addMessageHandler(String.class, mensagem -> {
            // Keep-alive apenas. Nenhum comando recebido pelo socket altera dados.
            if (!"ping".equals(mensagem)) hub.fechar(session, "Canal somente de leitura");
        });
    }
    @Override public void onClose(Session session, CloseReason motivo) { hub.desconectar(session); }
    @Override public void onError(Session session, Throwable erro) { hub.fechar(session, "Falha na conexão"); }
}
