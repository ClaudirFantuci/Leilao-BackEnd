package com.github.ClaudirFantuci.backend.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Data
@Table(name = "lance")
public class Lance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "{validation.valorLance.notnull}")
    @jakarta.validation.constraints.Positive
    @jakarta.validation.constraints.Digits(integer = 12, fraction = 2)
    @Column(precision = 14, scale = 2)
    private java.math.BigDecimal valorLance;

    private LocalDateTime dataHora;

    @ManyToOne
    @JoinColumn(name = "id_pessoa")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"email", "username", "senha", "password", "fotoPerfil", "ativo", "enabled", "accountNonExpired", "accountNonLocked", "credentialsNonExpired"})
    private Pessoa pessoa;

    @ManyToOne
    @JoinColumn(name = "id_leilao")
    @jakarta.validation.constraints.NotNull
    private Leilao leilao;
}