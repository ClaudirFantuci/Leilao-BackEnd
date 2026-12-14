package com.github.ClaudirFantuci.backend.service;
import java.util.*;
import com.github.ClaudirFantuci.backend.dto.*;
import com.github.ClaudirFantuci.backend.repository.LanceRepository;
import com.github.ClaudirFantuci.backend.dto.LeilaoResumo.Referencia;
import com.github.ClaudirFantuci.backend.repository.PessoaRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.dto.Pagina;
import com.github.ClaudirFantuci.backend.model.Leilao;
import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
import com.github.ClaudirFantuci.backend.repository.LeilaoRepository;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
@Service @RequiredArgsConstructor @Transactional(readOnly=true)
public class PainelLeilaoService {
 private final LeilaoRepository repository;private final AuthPessoaProvider auth;
 private final PessoaRepository pessoas;
 private final LanceRepository lances;

 public GestaoLeilao gestao(Long id, int page, int size) {
     var leilao = buscar(id);
     var maior = lances.findFirstByLeilaoIdOrderByValorLanceDescIdAsc(id)
             .map(LanceResposta::de).orElse(null);
     var pagina = Paginacao.criar(page, size, "dataHora,desc", Set.of("dataHora"));
     var historico = lances.findByLeilaoId(id, pagina).map(LanceResposta::de);
     var pagamento = leilao.getPagamento();
     return new GestaoLeilao(LeilaoResposta.de(leilao), maior, Pagina.of(historico),
             pagamento == null ? null : PagamentoResposta.de(pagamento));
 }

 public Pagina<Referencia> vendedores(int page) {
     return Pagina.of(pessoas.vendedoresAtivos(Paginacao.criar(page,100,"nome,asc",Set.of("nome")))
             .map(p -> new Referencia(p.getId(),p.getNome())));
 }
 public Leilao buscar(Long id) {
 var l=repository.findById(id).orElseThrow(()->new com.github.ClaudirFantuci.backend.exception.NotFoundException("Leilão não encontrado"));
 var usuario=auth.getUsuarioAutenticado();
 if(usuario.getAuthorities().stream().noneMatch(a->a.getAuthority().equals("ADMIN")) && !l.getPublicador().getId().equals(usuario.getId())) throw new org.springframework.security.access.AccessDeniedException("Acesso negado");
 return l;
 }
 public Pagina<Leilao> listar(String termo,Long categoria,StatusLeilao status,LocalDateTime inicio,LocalDateTime fim,int page,int size,String sort) {
 if(inicio!=null&&fim!=null&&fim.isBefore(inicio))throw new BusinessException("Intervalo de datas inválido");
 var usuario=auth.getUsuarioAutenticado();boolean admin=usuario.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ADMIN"));
 return Pagina.of(repository.findAll((r,q,c)->{var p=new ArrayList<jakarta.persistence.criteria.Predicate>();
 if(!admin)p.add(c.equal(r.get("publicador").get("id"),usuario.getId()));
 p.add(c.like(c.lower(r.get("titulo")),"%"+termo.toLowerCase(Locale.ROOT)+"%"));
 if(categoria!=null)p.add(c.equal(r.get("categoria").get("id"),categoria));
 var agora=LocalDateTime.now();
 if(status==StatusLeilao.ENCERRADO) p.add(c.or(c.equal(r.get("status"),status),
     c.and(c.equal(r.get("status"),StatusLeilao.ABERTO),c.lessThanOrEqualTo(r.get("dataHoraFim"),agora))));
 else if(status!=null){
     p.add(c.equal(r.get("status"),status));
     if(status==StatusLeilao.ABERTO)p.add(c.greaterThan(r.get("dataHoraFim"),agora));
 }
 if(inicio!=null)p.add(c.greaterThanOrEqualTo(r.get("dataHoraInicio"),inicio));
 if(fim!=null)p.add(c.lessThanOrEqualTo(r.get("dataHoraFim"),fim));
 return c.and(p.toArray(new jakarta.persistence.criteria.Predicate[0]));},Paginacao.criar(page,size,sort,Set.of("id","titulo","dataHoraInicio","dataHoraFim","lanceMinimo"))));
 }
}
