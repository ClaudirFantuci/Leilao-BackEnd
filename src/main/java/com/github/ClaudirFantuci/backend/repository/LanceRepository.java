package com.github.ClaudirFantuci.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.ClaudirFantuci.backend.model.Lance;

public interface LanceRepository extends JpaRepository<Lance, Long> {
    java.util.List<Lance> findByLeilaoIdOrderByValorLanceDesc(Long leilao);
    java.util.List<Lance> findTop10ByLeilaoIdOrderByDataHoraDesc(Long leilao);
    org.springframework.data.domain.Page<Lance> findByLeilaoId(Long leilaoId, org.springframework.data.domain.Pageable pagina);
    boolean existsByLeilaoId(Long leilao);
    boolean existsByLeilaoIdAndPessoaId(Long leilao,Long pessoa);

    @org.springframework.data.jpa.repository.Query("select max(l.valorLance) from Lance l where l.leilao.id = :leilao and (:ignorar is null or l.id <> :ignorar)")
    java.math.BigDecimal maiorValor(@org.springframework.data.repository.query.Param("leilao") Long leilao,
            @org.springframework.data.repository.query.Param("ignorar") Long ignorar);

    java.util.Optional<Lance> findFirstByLeilaoIdOrderByValorLanceDescIdAsc(Long leilaoId);

    // Uma linha por carro: melhor lance do usuário. Em empate histórico prevalece o primeiro.
    @org.springframework.data.jpa.repository.Query("""
        select l from Lance l join l.leilao a
        where l.pessoa.id = :pessoa and lower(a.titulo) like lower(concat('%', :termo, '%'))
        and a.status in :situacoes
        and not exists (select outro.id from Lance outro where outro.leilao = a
            and (:ganhos = true or outro.pessoa = l.pessoa)
            and (outro.valorLance > l.valorLance or (outro.valorLance = l.valorLance and outro.id < l.id)))
        and (:ganhos = false or a.status = com.github.ClaudirFantuci.backend.enums.StatusLeilao.ENCERRADO
             or (a.status = com.github.ClaudirFantuci.backend.enums.StatusLeilao.ABERTO and a.dataHoraFim <= :agora))
        order by a.dataHoraFim desc, a.id desc
        """)
    org.springframework.data.domain.Page<Lance> participacoes(Long pessoa, String termo, boolean ganhos,
            java.time.LocalDateTime agora, java.util.List<com.github.ClaudirFantuci.backend.enums.StatusLeilao> situacoes,
            org.springframework.data.domain.Pageable pagina);
}
