package com.github.ClaudirFantuci.backend.websocket;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import jakarta.websocket.CloseReason;
import jakarta.websocket.Session;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
import com.github.ClaudirFantuci.backend.repository.LeilaoRepository;

/** Canal público de leitura; lances continuam passando pela API autenticada. */
@Component
@RequiredArgsConstructor
public class LeilaoSocketHub {
    private final LeilaoRepository leiloes;
    private final ConcurrentHashMap<String, Canal> canais = new ConcurrentHashMap<>();
    private final Semaphore vagas = new Semaphore(1000);

    public void conectar(Session session) {
        Long id;
        try { id = Long.valueOf(session.getPathParameters().get("id")); }
        catch (RuntimeException e) { fechar(session, "Leilão inválido"); return; }
        var leilao = leiloes.findById(id);
        if (leilao.isEmpty() || (leilao.get().getStatus() != StatusLeilao.ABERTO
                && leilao.get().getStatus() != StatusLeilao.ENCERRADO)) {
            fechar(session, "Leilão indisponível"); return;
        }
        if (!vagas.tryAcquire()) { fechar(session, "Limite de conexões"); return; }
        session.setMaxIdleTimeout(90_000);
        session.setMaxTextMessageBufferSize(32);
        session.setMaxBinaryMessageBufferSize(32);
        session.getAsyncRemote().setSendTimeout(5_000);
        var canal = new Canal(session, id);
        canais.put(session.getId(), canal);
        // Atualizar após conectar também cobre lances enviados durante a reconexão.
        canal.notificar();
    }

    public void desconectar(Session session) {
        if (canais.remove(session.getId()) != null) vagas.release();
    }

    public void fechar(Session session, String motivo) {
        desconectar(session);
        try { session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, motivo)); }
        catch (IOException ignored) { /* conexão já encerrada */ }
    }

    @TransactionalEventListener
    public void lanceConfirmado(LanceAtualizado evento) {
        canais.values().stream().filter(c -> c.leilaoId.equals(evento.leilaoId())).forEach(Canal::notificar);
    }

    private final class Canal {
        private final Session session;
        private final Long leilaoId;
        private final AtomicBoolean enviando = new AtomicBoolean();
        private final AtomicBoolean pendente = new AtomicBoolean();
        Canal(Session session, Long leilaoId) { this.session = session; this.leilaoId = leilaoId; }
        void notificar() { pendente.set(true); enviar(); }
        void enviar() {
            if (!enviando.compareAndSet(false, true)) return;
            pendente.set(false);
            if (!session.isOpen()) { desconectar(session); return; }
            try {
                session.getAsyncRemote().sendText("{\"tipo\":\"LANCE_ATUALIZADO\",\"leilaoId\":" + leilaoId + "}", resultado -> {
                    enviando.set(false);
                    if (!resultado.isOK()) fechar(session, "Falha na conexão");
                    else if (pendente.get()) enviar();
                });
            } catch (RuntimeException e) { enviando.set(false); fechar(session, "Falha na conexão"); }
        }
    }
}
