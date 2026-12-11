package com.github.ClaudirFantuci.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.github.ClaudirFantuci.backend.service.LanceService;
import com.github.ClaudirFantuci.backend.model.Lance;

@RestController
@RequestMapping("/lance")
@RequiredArgsConstructor
public class LanceController {
    private final LanceService service;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<Lance>> buscarTodos(@RequestParam(required = false) Long leilao) {
        return ResponseEntity.ok(service.buscarTodos(leilao));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Lance> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Lance> inserir(@Valid @RequestBody Lance dados) {
        return ResponseEntity.status(201).body(service.inserir(dados));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Lance> alterar(@PathVariable Long id, @Valid @RequestBody Lance dados) {
        return ResponseEntity.ok(service.alterar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
