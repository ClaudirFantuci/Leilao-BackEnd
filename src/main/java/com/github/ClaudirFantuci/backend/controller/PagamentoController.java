package com.github.ClaudirFantuci.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.github.ClaudirFantuci.backend.service.PagamentoService;
import com.github.ClaudirFantuci.backend.dto.*;

@RestController
@RequestMapping("/pagamento")
@RequiredArgsConstructor
public class PagamentoController {
    private final PagamentoService service;

    @GetMapping
    public ResponseEntity<List<PagamentoResposta>> buscarTodos() {
        return ResponseEntity.ok(service.buscarTodos().stream().map(PagamentoResposta::de).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagamentoResposta> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(PagamentoResposta.de(service.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<PagamentoResposta> inserir(@Valid @RequestBody PagamentoDados dados) {
        return ResponseEntity.status(201).body(PagamentoResposta.de(service.inserir(dados.entidade())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PagamentoResposta> alterar(@PathVariable Long id, @Valid @RequestBody PagamentoDados dados) {
        return ResponseEntity.ok(PagamentoResposta.de(service.alterar(id, dados.entidade())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
