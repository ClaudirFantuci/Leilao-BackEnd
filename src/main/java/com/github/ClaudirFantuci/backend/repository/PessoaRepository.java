package com.github.ClaudirFantuci.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.ClaudirFantuci.backend.model.Pessoa;

public interface PessoaRepository extends JpaRepository<Pessoa, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Pessoa> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Pessoa p where p.email = :email")
    Optional<Pessoa> bloquearPorEmail(@org.springframework.data.repository.query.Param("email") String email);

    public Optional<Pessoa> findByEmail(String email);
}
