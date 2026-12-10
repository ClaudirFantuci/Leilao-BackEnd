package com.github.ClaudirFantuci.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.github.ClaudirFantuci.backend.model.Leilao;
import com.github.ClaudirFantuci.backend.enums.StatusLeilao;

public interface LeilaoRepository extends JpaRepository<Leilao, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Leilao> {
    boolean existsByCategoriaId(Long id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select l from Leilao l where l.id = :id")
    java.util.Optional<Leilao> bloquear(@org.springframework.data.repository.query.Param("id") Long id);

    List<Leilao> findByStatus(StatusLeilao status);
}
