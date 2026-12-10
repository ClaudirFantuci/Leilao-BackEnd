package com.github.ClaudirFantuci.backend.repository;

import com.github.ClaudirFantuci.backend.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Feedback> {

    boolean existsByLeilaoIdAndAutorId(Long leilao,Long autor);
    @org.springframework.data.jpa.repository.Query("select avg(f.nota) from Feedback f where f.destinatario.id = :id")
    Double media(@org.springframework.data.repository.query.Param("id") Long id);
}
