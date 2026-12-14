package com.github.ClaudirFantuci.backend.controller;

import java.security.Principal;
import com.github.ClaudirFantuci.backend.service.AutenticacaoService;
import com.github.ClaudirFantuci.backend.dto.PessoaAutenticacaoDTO;
import com.github.ClaudirFantuci.backend.dto.PessoaRequestDTO;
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
    private static final String SENHA = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^\\p{L}\\p{N}\\s]).{8,72}$";

    public record Cadastro(@NotBlank @Size(max = 120) String nome, @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Pattern(regexp = SENHA) String senha) {}
    public record Recuperacao(@NotBlank @Email @Size(max = 254) String email) {}
    public record Redefinicao(@NotBlank @Email @Size(max = 254) String email, @NotBlank @Size(max = 64) String codigo,
            @NotBlank @Pattern(regexp = SENHA) String senha) {}
    public record Alteracao(@NotBlank @Size(max = 72) String atual, @NotBlank @Pattern(regexp = SENHA) String senha) {}

    private final AutenticacaoService loginService;

    @PostMapping("/login")
    public PessoaAutenticacaoDTO login(@Valid @RequestBody PessoaRequestDTO dados) {
        return loginService.autenticar(dados);
    }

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

    @PostMapping("/sair")
    public ResponseEntity<Void> sair(Principal usuario) {
        contas.sair(usuario.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sessao")
    public ResponseEntity<Long> sessao() {
        return ResponseEntity.ok(autenticacao.getUsuarioAutenticado().getId());
    }
}
