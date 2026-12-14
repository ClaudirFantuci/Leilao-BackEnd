package com.github.ClaudirFantuci.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.github.ClaudirFantuci.backend.service.LanceService;
import com.github.ClaudirFantuci.backend.dto.*;

@RestController
@RequestMapping("/lance")
@RequiredArgsConstructor
public class LanceController {
    private final LanceService service;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<LanceResposta>> buscarTodos(@RequestParam(required = false) Long leilao) {
        return ResponseEntity.ok(service.buscarTodos(leilao).stream().map(LanceResposta::de).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<LanceResposta> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(LanceResposta.de(service.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<LanceResposta> inserir(@Valid @RequestBody LanceDados dados) {
        return ResponseEntity.status(201).body(LanceResposta.de(service.inserir(dados.entidade())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LanceResposta> alterar(@PathVariable Long id, @Valid @RequestBody LanceDados dados) {
        return ResponseEntity.ok(LanceResposta.de(service.alterar(id, dados.entidade())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
