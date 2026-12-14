package com.github.ClaudirFantuci.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.ClaudirFantuci.backend.model.Imagem;

public interface ImagemRepository extends JpaRepository<Imagem, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Imagem> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("""
        select i from Imagem i
        where i.nomeImagem = :nome and i.urlExterna is null and i.blocos is empty
        """)
    java.util.Optional<Imagem> pendenteDeImportacao(String nome);
}
