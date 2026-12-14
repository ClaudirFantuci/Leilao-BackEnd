package com.github.ClaudirFantuci.backend.controller;
import java.time.LocalDateTime;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.dto.*;
import com.github.ClaudirFantuci.backend.service.CatalogoService;
@RestController @RequiredArgsConstructor
public class CatalogoController {
 private final CatalogoService service;
 private final com.github.ClaudirFantuci.backend.security.AuthPessoaProvider auth;

 @GetMapping("/conta/leiloes")
 @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('COMPRADOR','ADMIN')")
 public Pagina<Participacao> participacoes(@RequestParam(defaultValue="false") boolean ganhos,
         @RequestParam(defaultValue="") String termo, @RequestParam(defaultValue="0") int page,
         @RequestParam(defaultValue="12") int size) {
     return service.participacoes(auth.getUsuarioAutenticado().getId(), ganhos, termo, page, size);
 }

 @GetMapping("/leiloes") public Pagina<LeilaoResumo> listar(@RequestParam(defaultValue="") String termo,@RequestParam(required=false) Long categoria,@RequestParam(defaultValue="false") boolean anteriores,
 @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
 @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="12") int size,@RequestParam(defaultValue="dataHoraFim,asc") String sort) {return service.listar(termo,categoria,anteriores,inicio,fim,page,size,sort);}
 @GetMapping("/leiloes/{id}") public LeilaoResumo detalhe(@PathVariable Long id) {return service.detalhe(id);}
 @GetMapping("/categorias") public Pagina<LeilaoResumo.Referencia> categorias(@RequestParam(defaultValue="") String termo,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="nome,asc") String sort) {return service.categorias(termo,page,size,sort);}
}
