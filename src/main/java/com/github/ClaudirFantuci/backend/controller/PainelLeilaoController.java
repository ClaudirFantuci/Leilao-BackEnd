package com.github.ClaudirFantuci.backend.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.dto.Pagina;
import com.github.ClaudirFantuci.backend.model.Leilao;
import com.github.ClaudirFantuci.backend.service.*;
import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
@RestController @RequestMapping("/painel/leiloes") @RequiredArgsConstructor @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
public class PainelLeilaoController {
 private final PainelLeilaoService consulta;private final LeilaoService service;
 @GetMapping("/{id}") public Leilao buscar(@PathVariable Long id){return consulta.buscar(id);}
 @GetMapping public Pagina<Leilao> listar(@RequestParam(defaultValue="") String termo,@RequestParam(required=false) Long categoria,@RequestParam(required=false) StatusLeilao status,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="12") int size,@RequestParam(defaultValue="id,desc") String sort){return consulta.listar(termo,categoria,status,inicio,fim,page,size,sort);}
 @PostMapping @ResponseStatus(org.springframework.http.HttpStatus.CREATED) public Leilao criar(@Valid @RequestBody Leilao dados, @RequestParam(required=false) Long vendedorId){
     return service.inserir(dados, vendedorId);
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
 @PutMapping("/{id}") public Leilao editar(@PathVariable Long id,@Valid @RequestBody Leilao dados){return service.alterar(id,dados);}
 @DeleteMapping("/{id}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id){service.remover(id);}
}
