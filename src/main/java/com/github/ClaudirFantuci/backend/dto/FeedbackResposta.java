package com.github.ClaudirFantuci.backend.dto;
import java.time.LocalDateTime;
import com.github.ClaudirFantuci.backend.model.Feedback;
public record FeedbackResposta(Long id,Long leilaoId,Long autorId,String autor,String titulo,Integer nota,String comentario,LocalDateTime dataHora) {
 public static FeedbackResposta of(Feedback f){return new FeedbackResposta(f.getId(),f.getLeilao()==null?null:f.getLeilao().getId(),f.getAutor().getId(),f.getAutor().getNome(),f.getLeilao()==null?"Leilão":f.getLeilao().getTitulo(),f.getNota(),f.getComentario(),f.getDataHora());}
}
