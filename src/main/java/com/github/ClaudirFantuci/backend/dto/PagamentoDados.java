package com.github.ClaudirFantuci.backend.dto;

import com.github.ClaudirFantuci.backend.model.Pagamento;
import com.github.ClaudirFantuci.backend.model.Leilao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PagamentoDados(@NotNull @Valid IdReferencia leilao,
        @NotNull @Positive @Digits(integer=12, fraction=2) BigDecimal valor, @NotBlank @Size(max=50) String status) {
    public Pagamento entidade() {
        var lote = new Leilao();
        lote.setId(leilao.id());
        var registro = new Pagamento();
        registro.setLeilao(lote);
        registro.setValor(valor);
        registro.setStatus(status.trim());
        return registro;
    }
}
