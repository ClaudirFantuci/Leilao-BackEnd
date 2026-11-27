package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.Pagamento;
import com.github.ClaudirFantuci.backend.repository.PagamentoRepository;
import com.github.ClaudirFantuci.backend.exception.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class PagamentoService {
    private final PagamentoRepository repository;

    public List<Pagamento> buscarTodos() {
        return repository.findAll();
    }

    public Pagamento buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Registro não encontrado"));
    }

    public Pagamento inserir(Pagamento dados) {
        dados.setId(null);
        dados.setDataHora(java.time.LocalDateTime.now());
        return repository.save(dados);
    }

    public Pagamento alterar(Long id, Pagamento dados) {
        var registro = buscarPorId(id);
        registro.setStatus(dados.getStatus());
        registro.setValor(dados.getValor());
        registro.setLeilao(dados.getLeilao());
        return repository.save(registro);
    }

    public void remover(Long id) {
        var registro = buscarPorId(id);
        repository.delete(registro);
    }
}
