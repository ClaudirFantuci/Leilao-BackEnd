package com.github.ClaudirFantuci.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "pessoa_perfil", uniqueConstraints = @jakarta.persistence.UniqueConstraint(columnNames={"id_pessoa","id_perfil"}))
public class PessoaPerfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_perfil")
    @jakarta.validation.constraints.NotNull
    private Perfil perfil;

    @ManyToOne
    @JoinColumn(name = "id_pessoa")
    @jakarta.validation.constraints.NotNull
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"email", "username", "senha", "password", "fotoPerfil", "ativo", "enabled", "accountNonExpired", "accountNonLocked", "credentialsNonExpired"})
    private Pessoa pessoa;
}
