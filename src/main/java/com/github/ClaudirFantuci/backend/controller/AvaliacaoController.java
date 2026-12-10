package com.github.ClaudirFantuci.backend.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.dto.*;
import com.github.ClaudirFantuci.backend.service.AvaliacaoService;
@RestController @RequiredArgsConstructor
public class AvaliacaoController {
 private final AvaliacaoService service;
 @GetMapping("/vendedores/{id}/feedbacks") public AvaliacaoService.Avaliacoes listar(@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@RequestParam(defaultValue="dataHora,desc") String sort){return service.listar(id,page,size,sort);}
 @PostMapping("/feedbacks") @PreAuthorize("hasAnyAuthority('ADMIN','COMPRADOR')") @ResponseStatus(HttpStatus.CREATED) public FeedbackResposta criar(@Valid @RequestBody FeedbackDados d){return service.criar(d);}
 @PutMapping("/feedbacks/{id}") public FeedbackResposta editar(@PathVariable Long id,@Valid @RequestBody FeedbackDados d){return service.editar(id,d);}
 @DeleteMapping("/feedbacks/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id){service.excluir(id);}
}
