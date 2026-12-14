package com.github.ClaudirFantuci.backend.dto;

import com.github.ClaudirFantuci.backend.dto.LeilaoResumo.Referencia;
import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
import com.github.ClaudirFantuci.backend.model.Leilao;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LeilaoResposta(Long id, String titulo, String descricao, String descricaoDetalhada,
        String observacao, LocalDateTime dataHoraInicio, LocalDateTime dataHoraFim, StatusLeilao status,
        BigDecimal lanceMinimo, BigDecimal valorIncremento, Referencia categoria, Referencia publicador) {
    public static LeilaoResposta de(Leilao l) {
        var vendedor = l.getPublicador();
        var categoria = l.getCategoria();
        var status = l.getStatus() == StatusLeilao.ABERTO && !l.getDataHoraFim().isAfter(LocalDateTime.now())
                ? StatusLeilao.ENCERRADO : l.getStatus();
        return new LeilaoResposta(l.getId(), l.getTitulo(), l.getDescricao(), l.getDescricaoDetalhada(),
                l.getObservacao(), l.getDataHoraInicio(), l.getDataHoraFim(), status,
                l.getLanceMinimo(), l.getValorIncremento(), new Referencia(categoria.getId(), categoria.getNome()),
                new Referencia(vendedor.getId(), vendedor.getNome()));
    }
}
