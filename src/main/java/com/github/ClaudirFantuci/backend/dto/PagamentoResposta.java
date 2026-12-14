package com.github.ClaudirFantuci.backend.dto;

import com.github.ClaudirFantuci.backend.model.Pagamento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResposta(Long id, Long leilaoId, BigDecimal valor, LocalDateTime dataHora, String status) {
    public static PagamentoResposta de(Pagamento p) {
        return new PagamentoResposta(p.getId(), p.getLeilao().getId(), p.getValor(), p.getDataHora(), p.getStatus());
    }
}
