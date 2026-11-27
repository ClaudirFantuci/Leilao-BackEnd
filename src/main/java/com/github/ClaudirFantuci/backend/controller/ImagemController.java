package com.github.ClaudirFantuci.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.github.ClaudirFantuci.backend.service.ImagemService;
import com.github.ClaudirFantuci.backend.model.Imagem;

@RestController
@RequestMapping("/imagem")
@RequiredArgsConstructor
public class ImagemController {
    private final ImagemService service;

    @GetMapping
    public ResponseEntity<List<Imagem>> buscarTodos() {
        return ResponseEntity.ok(service.buscarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Imagem> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Imagem> inserir(@Valid @RequestBody Imagem dados) {
        return ResponseEntity.status(201).body(service.inserir(dados));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Imagem> alterar(@PathVariable Long id, @Valid @RequestBody Imagem dados) {
        return ResponseEntity.ok(service.alterar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
