package com.github.ClaudirFantuci.backend.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Data
@Table(name = "categoria")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{validation.name.notblank}")
    @jakarta.validation.constraints.Size(max = 255)
    private String nome;

    @jakarta.validation.constraints.Size(max = 255)
    private String observacao;

    @ManyToOne
    @JoinColumn(name = "id_pessoa")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"email", "username", "senha", "password", "fotoPerfil", "ativo", "enabled", "accountNonExpired", "accountNonLocked", "credentialsNonExpired"})
    private Pessoa criador;
}