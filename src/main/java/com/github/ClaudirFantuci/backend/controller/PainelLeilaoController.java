package com.github.ClaudirFantuci.backend.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.dto.Pagina;
import com.github.ClaudirFantuci.backend.dto.*;
import com.github.ClaudirFantuci.backend.service.*;
import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
@RestController @RequestMapping("/painel/leiloes") @RequiredArgsConstructor @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
public class PainelLeilaoController {
 private final PainelLeilaoService consulta;private final LeilaoService service;
 @GetMapping("/{id}/gestao")
 public GestaoLeilao gestao(@PathVariable Long id, @RequestParam(defaultValue="0") int page,
         @RequestParam(defaultValue="10") int size) {
     return consulta.gestao(id, page, size);
 }
 @GetMapping("/{id}") public LeilaoResposta buscar(@PathVariable Long id){return LeilaoResposta.de(consulta.buscar(id));}
 @GetMapping public Pagina<LeilaoResposta> listar(@RequestParam(defaultValue="") String termo,@RequestParam(required=false) Long categoria,@RequestParam(required=false) StatusLeilao status,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="12") int size,@RequestParam(defaultValue="id,desc") String sort){return consulta.listar(termo,categoria,status,inicio,fim,page,size,sort).map(LeilaoResposta::de);}
 @PostMapping @ResponseStatus(org.springframework.http.HttpStatus.CREATED) public LeilaoResposta criar(@Valid @RequestBody LeilaoDados dados, @RequestParam(required=false) Long vendedorId){
     return LeilaoResposta.de(service.inserir(dados.entidade(), vendedorId));
 }
 @GetMapping("/vendedores") @PreAuthorize("hasAuthority('ADMIN')")
 public Pagina<com.github.ClaudirFantuci.backend.dto.LeilaoResumo.Referencia> vendedores(@RequestParam(defaultValue="0") int page){
     return consulta.vendedores(page);
 }
 @PostMapping("/{id}/abrir")
 public void abrir(@PathVariable Long id){service.transicionar(id, StatusLeilao.ABERTO);}
 @PostMapping("/{id}/encerrar")
 public void encerrar(@PathVariable Long id){service.transicionar(id, StatusLeilao.ENCERRADO);}
 @PostMapping("/{id}/cancelar")
 public void cancelar(@PathVariable Long id){service.transicionar(id, StatusLeilao.CANCELADO);}
 @PutMapping("/{id}") public LeilaoResposta editar(@PathVariable Long id,@Valid @RequestBody LeilaoDados dados){return LeilaoResposta.de(service.alterar(id,dados.entidade()));}
 @DeleteMapping("/{id}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id){service.remover(id);}
}
