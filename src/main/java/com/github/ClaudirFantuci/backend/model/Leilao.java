package com.github.ClaudirFantuci.backend.model;

import java.time.LocalDateTime;
import java.util.List;

import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"imagens", "lances", "pagamento"})
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "leilao")
public class Leilao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{validation.titulo.notblank}")
    @jakarta.validation.constraints.Size(max = 255)
    private String titulo;

    @NotBlank(message = "{validation.descricao.notblank}")
    @jakarta.validation.constraints.Size(max = 255)
    private String descricao;

    @jakarta.validation.constraints.Size(max = 255)
    private String descricaoDetalhada;

    @NotNull
    private LocalDateTime dataHoraInicio;

    @NotNull
    private LocalDateTime dataHoraFim;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "{validation.status.notnull}")
    private StatusLeilao status;

    @jakarta.validation.constraints.Size(max = 255)
    private String observacao;

    @NotNull(message = "{validation.valorIncremento.notnull}")
    @jakarta.validation.constraints.Positive
    @jakarta.validation.constraints.Digits(integer = 12, fraction = 2)
    @Column(precision = 14, scale = 2)
    private java.math.BigDecimal valorIncremento;

    @NotNull(message = "{validation.lanceMinimo.notnull}")
    @jakarta.validation.constraints.Positive
    @jakarta.validation.constraints.Digits(integer = 12, fraction = 2)
    @Column(precision = 14, scale = 2)
    private java.math.BigDecimal lanceMinimo;

    @ManyToOne
    @JoinColumn(name = "id_categoria")
    @NotNull(message = "{validation.categoria.notnull}")
    private Categoria categoria;

    @OneToMany(mappedBy = "leilao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Imagem> imagens;

    @OneToMany(mappedBy = "leilao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lance> lances;

    @OneToOne(mappedBy = "leilao", cascade = CascadeType.ALL, orphanRemoval = true)
    private Pagamento pagamento;

    @ManyToOne
    @JoinColumn(name = "id_pessoa")
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"email", "username", "senha", "password", "fotoPerfil", "ativo", "enabled", "accountNonExpired", "accountNonLocked", "credentialsNonExpired"})
    private Pessoa publicador;
}