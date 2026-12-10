package com.github.ClaudirFantuci.backend.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@RequiredArgsConstructor
@Table(name = "feedback", uniqueConstraints=@UniqueConstraint(columnNames={"id_pessoa_autor","id_leilao"}))
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="id_leilao")
    private Leilao leilao;

    @jakarta.validation.constraints.Size(max = 255)
    private String comentario;

    @jakarta.validation.constraints.NotNull
    @jakarta.validation.constraints.Min(1)
    @jakarta.validation.constraints.Max(5)
    private Integer nota;

    private LocalDateTime dataHora;

    @ManyToOne
    @JoinColumn(name = "id_pessoa_destinatario")
    @NotNull(message = "{validation.destinatario.notnull}")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"email", "username", "senha", "password", "fotoPerfil", "ativo", "enabled", "accountNonExpired", "accountNonLocked", "credentialsNonExpired"})
    private Pessoa destinatario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_pessoa_autor")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"email", "username", "senha", "password", "fotoPerfil", "ativo", "enabled", "accountNonExpired", "accountNonLocked", "credentialsNonExpired"})
    private Pessoa autor;
}