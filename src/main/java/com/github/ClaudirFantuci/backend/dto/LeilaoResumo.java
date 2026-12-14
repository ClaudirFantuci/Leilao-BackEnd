package com.github.ClaudirFantuci.backend.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
public record LeilaoResumo(Long id,String titulo,String descricao,String descricaoDetalhada,String status,
 LocalDateTime dataHoraInicio,LocalDateTime dataHoraFim,BigDecimal lanceMinimo,BigDecimal valorIncremento,
 BigDecimal precoAtual,boolean possuiLances,Referencia categoria,Referencia publicador,List<Foto> imagens,List<Oferta> lances, Vencedor vencedor) {
 public record Referencia(Long id,String nome) {}
 public record Vencedor(Long lanceId, String nome) {}
 public record Foto(Long id,String url) {}
 public record Oferta(Long id,BigDecimal valorLance,LocalDateTime dataHora) {}
}
