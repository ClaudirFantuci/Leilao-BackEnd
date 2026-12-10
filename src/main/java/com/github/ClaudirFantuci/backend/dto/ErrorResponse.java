package com.github.ClaudirFantuci.backend.dto;
import java.util.List;
import java.time.LocalDateTime;
import lombok.Data;
@Data
public class ErrorResponse {
 private LocalDateTime dataHora=LocalDateTime.now();
 private int codigo;
 private String erro,mensagem,caminho;
 private List<String> detalhes;
 private List<Campo> campos=List.of();
 public record Campo(String campo,String mensagem,String codigo) {}
 public ErrorResponse(int codigo,String erro,String mensagem,String caminho,List<String> detalhes) {this.codigo=codigo;this.erro=erro;this.mensagem=mensagem;this.caminho=caminho;this.detalhes=detalhes==null?List.of():detalhes;}
}
