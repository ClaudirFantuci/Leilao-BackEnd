package com.github.ClaudirFantuci.backend.dto;

import com.github.ClaudirFantuci.backend.model.Lance;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LanceResposta(Long id, Long leilaoId, BigDecimal valorLance, LocalDateTime dataHora, String participante) {
    public static LanceResposta de(Lance p) {
        return new LanceResposta(p.getId(), p.getLeilao().getId(), p.getValorLance(), p.getDataHora(), p.getPessoa().getNome().strip().split("\\s+", 2)[0]);
    }
}
