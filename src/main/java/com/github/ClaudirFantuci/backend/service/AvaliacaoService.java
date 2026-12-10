package com.github.ClaudirFantuci.backend.service;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.*;
import com.github.ClaudirFantuci.backend.repository.*;
import com.github.ClaudirFantuci.backend.dto.*;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;
import com.github.ClaudirFantuci.backend.exception.*;
@Service @Transactional @RequiredArgsConstructor
public class AvaliacaoService {
 private final FeedbackRepository feedbacks;private final LeilaoRepository leiloes;private final LanceRepository lances;private final PessoaRepository pessoas;private final AuthPessoaProvider auth;
 public record Avaliacoes(String vendedor,Double media,Pagina<FeedbackResposta> avaliacoes){}
 public Avaliacoes listar(Long vendedor,int page,int size,String sort){var p=pessoas.findById(vendedor).orElseThrow(()->new NotFoundException("Vendedor não encontrado"));return new Avaliacoes(p.getNome(),feedbacks.media(vendedor),Pagina.of(feedbacks.findAll((r,q,c)->c.equal(r.get("destinatario").get("id"),vendedor),Paginacao.criar(page,size,sort,Set.of("id","nota","dataHora"))).map(FeedbackResposta::of)));}
 public FeedbackResposta criar(FeedbackDados dados){var l=leiloes.bloquear(dados.leilaoId()).orElseThrow(()->new NotFoundException("Leilão não encontrado"));var p=auth.getUsuarioAutenticado();
 if(!(l.getStatus().name().equals("ENCERRADO")||(l.getStatus().name().equals("ABERTO")&&!l.getDataHoraFim().isAfter(LocalDateTime.now()))))throw new BusinessException("Avalie somente leilões encerrados");
 if(p.getId().equals(l.getPublicador().getId())||!lances.existsByLeilaoIdAndPessoaId(l.getId(),p.getId()))throw new BusinessException("Somente participantes podem avaliar este leilão");
 if(feedbacks.existsByLeilaoIdAndAutorId(l.getId(),p.getId()))throw new BusinessException("Você já avaliou este leilão");
 var f=new Feedback();f.setLeilao(l);f.setAutor(p);f.setDestinatario(l.getPublicador());f.setNota(dados.nota());f.setComentario(dados.comentario().trim());f.setDataHora(LocalDateTime.now());return FeedbackResposta.of(feedbacks.save(f));}
 private Feedback editavel(Long id){var f=feedbacks.findById(id).orElseThrow(()->new NotFoundException("Avaliação não encontrada"));var p=auth.getUsuarioAutenticado();if(!f.getAutor().getId().equals(p.getId())&&p.getAuthorities().stream().noneMatch(a->a.getAuthority().equals("ADMIN")))throw new AccessDeniedException("Acesso negado");return f;}
 public FeedbackResposta editar(Long id,FeedbackDados dados){var f=editavel(id);if(f.getLeilao()==null||!f.getLeilao().getId().equals(dados.leilaoId()))throw new BusinessException("Não altere o leilão de uma avaliação");f.setNota(dados.nota());f.setComentario(dados.comentario().trim());return FeedbackResposta.of(feedbacks.save(f));}
 public void excluir(Long id){feedbacks.delete(editavel(id));}
}
