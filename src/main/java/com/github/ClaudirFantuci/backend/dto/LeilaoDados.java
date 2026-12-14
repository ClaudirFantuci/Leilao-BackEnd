package com.github.ClaudirFantuci.backend.dto;

import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
import com.github.ClaudirFantuci.backend.model.Categoria;
import com.github.ClaudirFantuci.backend.model.Leilao;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record LeilaoDados(
        @NotBlank @Size(max=255) String titulo,
        @NotBlank @Size(max=255) String descricao,
        @Size(max=255) String descricaoDetalhada,
        @Size(max=255) String observacao,
        @NotNull LocalDateTime dataHoraInicio,
        @NotNull LocalDateTime dataHoraFim,
        @NotNull StatusLeilao status,
        @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal lanceMinimo,
        @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal valorIncremento,
        @NotNull @Valid IdReferencia categoria) {
    public Leilao entidade() {
        var lote = new Leilao();
        lote.setTitulo(titulo.trim());
        lote.setDescricao(descricao.trim());
        lote.setDescricaoDetalhada(descricaoDetalhada);
        lote.setObservacao(observacao);
        lote.setDataHoraInicio(dataHoraInicio);
        lote.setDataHoraFim(dataHoraFim);
        lote.setStatus(status);
        lote.setLanceMinimo(lanceMinimo);
        lote.setValorIncremento(valorIncremento);
        var grupo = new Categoria();
        grupo.setId(categoria.id());
        lote.setCategoria(grupo);
        return lote;
    }
}
