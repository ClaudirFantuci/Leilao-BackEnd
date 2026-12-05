package com.github.ClaudirFantuci.backend.controller;

import java.security.Principal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.service.ContaService;

@RestController
@RequestMapping("/autenticacao")
@RequiredArgsConstructor
public class ContaController {
    private final ContaService contas;
    private final com.github.ClaudirFantuci.backend.security.AuthPessoaProvider autenticacao;
    private static final String SENHA = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^\\p{L}\\p{N}\\s]).{6,72}$";

    public record Cadastro(@NotBlank String nome, @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = SENHA) String senha) {}
    public record Recuperacao(@NotBlank @Email String email) {}
    public record Redefinicao(@NotBlank @Email String email, @NotBlank String codigo,
            @NotBlank @Pattern(regexp = SENHA) String senha) {}
    public record Alteracao(@NotBlank String atual, @NotBlank @Pattern(regexp = SENHA) String senha) {}

    @PostMapping("/cadastro")
    public ResponseEntity<Void> cadastrar(@Valid @RequestBody Cadastro dados) {
        contas.cadastrar(dados.nome(), dados.email(), dados.senha());
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/recuperar")
    public ResponseEntity<Void> recuperar(@Valid @RequestBody Recuperacao dados) {
        contas.recuperar(dados.email());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/redefinir")
    public ResponseEntity<Void> redefinir(@Valid @RequestBody Redefinicao dados) {
        contas.redefinir(dados.email(), dados.codigo(), dados.senha());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/senha")
    public ResponseEntity<Void> alterar(Principal usuario, @Valid @RequestBody Alteracao dados) {
        contas.alterar(usuario.getName(), dados.atual(), dados.senha());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sessao")
    public ResponseEntity<Long> sessao() {
        return ResponseEntity.ok(autenticacao.getUsuarioAutenticado().getId());
    }
}
