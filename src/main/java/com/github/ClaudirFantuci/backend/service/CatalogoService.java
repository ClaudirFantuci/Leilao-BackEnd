package com.github.ClaudirFantuci.backend.service;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.repository.*;
import com.github.ClaudirFantuci.backend.model.*;
import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
import com.github.ClaudirFantuci.backend.dto.*;
import com.github.ClaudirFantuci.backend.exception.*;
@Service @RequiredArgsConstructor @Transactional(readOnly=true)
public class CatalogoService {
 private final LeilaoRepository leiloes;
 private final LanceRepository lances;
 private final CategoriaRepository categorias;

 public Pagina<Participacao> participacoes(Long pessoa, boolean ganhos, String termo, int page, int size) {
  var pagina = Paginacao.criar(page, size, "id,desc", Set.of("id"));
  var situacoes = List.of(StatusLeilao.ABERTO, StatusLeilao.ENCERRADO, StatusLeilao.CANCELADO);
  return Pagina.of(lances.participacoes(pessoa, termo.trim(), ganhos, LocalDateTime.now(), situacoes, pagina)
      .map(lance -> {
       var lote = resumo(lance.getLeilao(), false);
       boolean venceu = lote.vencedor() != null && lote.vencedor().lanceId().equals(lance.getId());
       return new Participacao(lote, lance.getValorLance(), venceu);
      }));
 }

 public Pagina<LeilaoResumo> listar(String termo,Long categoria,boolean anteriores,LocalDateTime inicio,LocalDateTime fim,int page,int size,String sort) {
  if(inicio!=null && fim!=null && fim.isBefore(inicio)) throw new BusinessException("Intervalo de datas inválido");
  Specification<Leilao> filtro=(r,q,c)-> {
   var p=new ArrayList<jakarta.persistence.criteria.Predicate>();
   LocalDateTime agora=LocalDateTime.now();
   if(anteriores) p.add(c.or(c.equal(r.get("status"),StatusLeilao.ENCERRADO),c.and(c.equal(r.get("status"),StatusLeilao.ABERTO),c.lessThanOrEqualTo(r.get("dataHoraFim"),agora))));
   else {p.add(c.equal(r.get("status"),StatusLeilao.ABERTO));p.add(c.lessThanOrEqualTo(r.get("dataHoraInicio"),agora));p.add(c.greaterThan(r.get("dataHoraFim"),agora));}
   if(termo!=null && !termo.isBlank()) p.add(c.like(c.lower(r.get("titulo")), "%"+termo.toLowerCase(Locale.ROOT).replace("%","\\%").replace("_","\\_")+"%",'\\'));
   if(categoria!=null) p.add(c.equal(r.get("categoria").get("id"),categoria));
   if(inicio!=null) p.add(c.greaterThanOrEqualTo(r.get("dataHoraFim"),inicio));
   if(fim!=null) p.add(c.lessThanOrEqualTo(r.get("dataHoraFim"),fim));
   return c.and(p.toArray(new jakarta.persistence.criteria.Predicate[0]));
  };
  return Pagina.of(leiloes.findAll(filtro,Paginacao.criar(page,size,sort,Set.of("id","titulo","dataHoraInicio","dataHoraFim","lanceMinimo"))).map(l->resumo(l,false)));
 }
 public LeilaoResumo detalhe(Long id) {
  var l=leiloes.findById(id).orElseThrow(()->new NotFoundException("Leilão não encontrado"));
  if(l.getStatus()!=StatusLeilao.ABERTO && l.getStatus()!=StatusLeilao.ENCERRADO) throw new NotFoundException("Leilão não encontrado");
  return resumo(l,true);
 }
 public LeilaoResumo resumo(Leilao l,boolean detalhe) {
  var primeiro = lances.findFirstByLeilaoIdOrderByValorLanceDescIdAsc(l.getId()).orElse(null);
  var maior = primeiro == null ? null : primeiro.getValorLance();
  var fotos=l.getImagens()==null?List.<LeilaoResumo.Foto>of():l.getImagens().stream().sorted(Comparator.comparing(Imagem::getId)).map(i->new LeilaoResumo.Foto(i.getId(),i.getUrlExterna()==null?"/arquivos/"+i.getId():i.getUrlExterna())).toList();
  var ofertas=detalhe?lances.findTop10ByLeilaoIdOrderByDataHoraDesc(l.getId()).stream().map(v->new LeilaoResumo.Oferta(v.getId(),v.getValorLance(),v.getDataHora())).toList():List.<LeilaoResumo.Oferta>of();
  String status=l.getStatus()==StatusLeilao.ABERTO && !l.getDataHoraFim().isAfter(LocalDateTime.now())?"ENCERRADO":l.getStatus().name();
  LeilaoResumo.Vencedor vencedor = null;
  if ("ENCERRADO".equals(status) && primeiro != null) {
   String nome = primeiro.getPessoa().getNome().strip().split("\\s+", 2)[0];
   vencedor = new LeilaoResumo.Vencedor(primeiro.getId(), nome);
  }
  return new LeilaoResumo(l.getId(),l.getTitulo(),l.getDescricao(),l.getDescricaoDetalhada(),status,l.getDataHoraInicio(),l.getDataHoraFim(),l.getLanceMinimo(),l.getValorIncremento(),maior==null?l.getLanceMinimo():maior,primeiro!=null,new LeilaoResumo.Referencia(l.getCategoria().getId(),l.getCategoria().getNome()),new LeilaoResumo.Referencia(l.getPublicador().getId(),l.getPublicador().getNome()),fotos,ofertas,vencedor);
 }
 public Pagina<LeilaoResumo.Referencia> categorias(String termo,int page,int size,String sort) {
  Specification<Categoria> filtro=(r,q,c)->c.like(c.lower(r.get("nome")),"%"+termo.toLowerCase(Locale.ROOT)+"%");
  return Pagina.of(categorias.findAll(filtro,Paginacao.criar(page,size,sort,Set.of("id","nome"))).map(c->new LeilaoResumo.Referencia(c.getId(),c.getNome())));
 }
}
