package com.github.ClaudirFantuci.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.github.ClaudirFantuci.backend.service.LeilaoService;
import com.github.ClaudirFantuci.backend.model.Leilao;

@RestController
@RequestMapping("/leilao")
@RequiredArgsConstructor
public class LeilaoController {
    private final LeilaoService service;

    @GetMapping
    public ResponseEntity<List<Leilao>> buscarTodos() {
        return ResponseEntity.ok(service.buscarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Leilao> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Leilao> inserir(@Valid @RequestBody Leilao dados) {
        return ResponseEntity.status(201).body(service.inserir(dados));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Leilao> alterar(@PathVariable Long id, @Valid @RequestBody Leilao dados) {
        return ResponseEntity.ok(service.alterar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
