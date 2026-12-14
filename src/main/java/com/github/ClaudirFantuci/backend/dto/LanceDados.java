package com.github.ClaudirFantuci.backend.dto;

import com.github.ClaudirFantuci.backend.model.Lance;
import com.github.ClaudirFantuci.backend.model.Leilao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LanceDados(@NotNull @Valid IdReferencia leilao,
        @NotNull @Positive @Digits(integer=12, fraction=2) BigDecimal valorLance) {
    public Lance entidade() {
        var lote = new Leilao();
        lote.setId(leilao.id());
        var registro = new Lance();
        registro.setLeilao(lote);
        registro.setValorLance(valorLance);
        return registro;
    }
}
