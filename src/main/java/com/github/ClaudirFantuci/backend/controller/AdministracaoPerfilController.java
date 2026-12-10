package com.github.ClaudirFantuci.backend.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.Perfil;
import com.github.ClaudirFantuci.backend.enums.TipoPerfil;
import com.github.ClaudirFantuci.backend.dto.Pagina;
import com.github.ClaudirFantuci.backend.service.AdministracaoPerfilService;
@RestController @RequestMapping("/perfis") @RequiredArgsConstructor @PreAuthorize("hasAuthority('ADMIN')")
public class AdministracaoPerfilController {
 private final AdministracaoPerfilService service;public record Dados(@NotNull TipoPerfil tipo){}
 @GetMapping public Pagina<Perfil> listar(@RequestParam(defaultValue="") String termo,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="tipo,asc") String sort){return service.listar(termo,page,size,sort);}
 @PostMapping @ResponseStatus(org.springframework.http.HttpStatus.CREATED) public Perfil criar(@Valid @RequestBody Dados d){return service.salvar(null,d.tipo());}
 @PutMapping("/{id}") public Perfil editar(@PathVariable Long id,@Valid @RequestBody Dados d){return service.salvar(id,d.tipo());}
 @DeleteMapping("/{id}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id){service.excluir(id);}
}
