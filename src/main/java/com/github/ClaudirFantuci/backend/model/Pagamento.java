package com.github.ClaudirFantuci.backend.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Data
@Table(name = "pagamento")
public class Pagamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "{validation.valor.notnull}")
    @jakarta.validation.constraints.Positive
    @jakarta.validation.constraints.Digits(integer = 12, fraction = 2)
    @Column(precision = 14, scale = 2)
    private java.math.BigDecimal valor;

    private LocalDateTime dataHora;

    @NotBlank(message = "{validation.status.notblank}")
    private String status;

    @OneToOne
    @JoinColumn(name = "id_leilao")
    @jakarta.validation.constraints.NotNull
    private Leilao leilao;
}