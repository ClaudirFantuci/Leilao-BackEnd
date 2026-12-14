package com.github.ClaudirFantuci.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.ClaudirFantuci.backend.model.Pessoa;

public interface PessoaRepository extends JpaRepository<Pessoa, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Pessoa> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Pessoa p where p.email = :email")
    Optional<Pessoa> bloquearPorEmail(@org.springframework.data.repository.query.Param("email") String email);

    public Optional<Pessoa> findByEmail(String email);

    String VENDEDORES = " from Pessoa p join p.pessoaPerfil v where p.ativo = true " +
            "and v.perfil.tipo = com.github.ClaudirFantuci.backend.enums.TipoPerfil.VENDEDOR ";

    @org.springframework.data.jpa.repository.Query("select p" + VENDEDORES + "and p.id = :id")
    Optional<Pessoa> vendedorAtivo(Long id);

    @org.springframework.data.jpa.repository.Query("select p" + VENDEDORES)
    org.springframework.data.domain.Page<Pessoa> vendedoresAtivos(org.springframework.data.domain.Pageable pagina);
}
