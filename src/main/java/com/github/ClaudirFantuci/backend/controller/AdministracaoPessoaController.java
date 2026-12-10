package com.github.ClaudirFantuci.backend.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.dto.*;
import com.github.ClaudirFantuci.backend.service.AdministracaoPessoaService;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;
@RestController @RequiredArgsConstructor
public class AdministracaoPessoaController {
 private final AdministracaoPessoaService service;private final AuthPessoaProvider auth;
 @GetMapping("/conta") public PessoaResposta conta(){return service.buscar(auth.getUsuarioAutenticado().getId());}
 @PutMapping("/conta") public PessoaResposta conta(@Valid @RequestBody PessoaDados d){return service.salvar(auth.getUsuarioAutenticado().getId(),d);}
 @GetMapping("/pessoas") @PreAuthorize("hasAuthority('ADMIN')") public Pagina<PessoaResposta> listar(@RequestParam(defaultValue="") String termo,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="nome,asc") String sort){return service.listar(termo,page,size,sort);}
 @GetMapping("/pessoas/{id}") public PessoaResposta buscar(@PathVariable Long id){return service.buscar(id);}
 @PostMapping("/pessoas") @PreAuthorize("hasAuthority('ADMIN')") @ResponseStatus(org.springframework.http.HttpStatus.CREATED) public PessoaResposta criar(@Valid @RequestBody PessoaDados d){return service.salvar(null,d);}
 @PutMapping("/pessoas/{id}") public PessoaResposta editar(@PathVariable Long id,@Valid @RequestBody PessoaDados d){return service.salvar(id,d);}
 @DeleteMapping("/pessoas/{id}") @PreAuthorize("hasAuthority('ADMIN')") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void remover(@PathVariable Long id){service.excluir(id);}
 @PostMapping("/pessoas/{id}/perfis/{perfil}") @PreAuthorize("hasAuthority('ADMIN')") public PessoaResposta adicionar(@PathVariable Long id,@PathVariable Long perfil){return service.adicionarPerfil(id,perfil);}
 @DeleteMapping("/pessoas/{id}/perfis/{perfil}") @PreAuthorize("hasAuthority('ADMIN')") public PessoaResposta retirar(@PathVariable Long id,@PathVariable Long perfil){return service.removerPerfil(id,perfil);}
}
