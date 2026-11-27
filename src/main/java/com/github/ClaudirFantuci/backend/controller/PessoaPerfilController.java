package com.github.ClaudirFantuci.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.github.ClaudirFantuci.backend.service.PessoaPerfilService;
import com.github.ClaudirFantuci.backend.model.PessoaPerfil;

@RestController
@RequestMapping("/pessoa-perfil")
@RequiredArgsConstructor
public class PessoaPerfilController {
    private final PessoaPerfilService service;

    @GetMapping
    public ResponseEntity<List<PessoaPerfil>> buscarTodos() {
        return ResponseEntity.ok(service.buscarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PessoaPerfil> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<PessoaPerfil> inserir(@Valid @RequestBody PessoaPerfil dados) {
        return ResponseEntity.status(201).body(service.inserir(dados));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PessoaPerfil> alterar(@PathVariable Long id, @Valid @RequestBody PessoaPerfil dados) {
        return ResponseEntity.ok(service.alterar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
