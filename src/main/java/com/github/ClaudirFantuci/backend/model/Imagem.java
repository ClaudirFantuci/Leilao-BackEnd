package com.github.ClaudirFantuci.backend.model;


import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Data
@Table(name = "imagem")
public class Imagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{validation.nomeImagem.notblank}")
    @jakarta.validation.constraints.Size(max = 255)
    private String nomeImagem;

    private LocalDateTime dataHoraCadastro;

    @ManyToOne
    @JoinColumn(name = "id_leilao")
    @jakarta.validation.constraints.NotNull
    private Leilao leilao;
}