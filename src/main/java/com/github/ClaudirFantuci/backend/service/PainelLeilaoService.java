package com.github.ClaudirFantuci.backend.service;
import java.util.*;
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
 if(status!=null)p.add(c.equal(r.get("status"),status));
 if(inicio!=null)p.add(c.greaterThanOrEqualTo(r.get("dataHoraInicio"),inicio));
 if(fim!=null)p.add(c.lessThanOrEqualTo(r.get("dataHoraFim"),fim));
 return c.and(p.toArray(new jakarta.persistence.criteria.Predicate[0]));},Paginacao.criar(page,size,sort,Set.of("id","titulo","dataHoraInicio","dataHoraFim","lanceMinimo"))));
 }
}
