package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.PessoaPerfil;
import com.github.ClaudirFantuci.backend.repository.PessoaPerfilRepository;
import com.github.ClaudirFantuci.backend.exception.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class PessoaPerfilService {
    private final PessoaPerfilRepository repository;

    public List<PessoaPerfil> buscarTodos() {
        return repository.findAll();
    }

    public PessoaPerfil buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Registro não encontrado"));
    }

    public PessoaPerfil inserir(PessoaPerfil dados) {
        dados.setId(null);
        return repository.save(dados);
    }

    public PessoaPerfil alterar(Long id, PessoaPerfil dados) {
        var registro = buscarPorId(id);
        registro.setPerfil(dados.getPerfil());
        registro.setPessoa(dados.getPessoa());
        return repository.save(registro);
    }

    public void remover(Long id) {
        var registro = buscarPorId(id);
        repository.delete(registro);
    }
}
