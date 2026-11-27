package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.Leilao;
import com.github.ClaudirFantuci.backend.repository.LeilaoRepository;
import com.github.ClaudirFantuci.backend.exception.NotFoundException;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;

@Service
@Transactional
@RequiredArgsConstructor
public class LeilaoService {
    private final LeilaoRepository repository;
    private final AuthPessoaProvider autenticacao;

    public List<Leilao> buscarTodos() {
        return repository.findAll();
    }

    public Leilao buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Registro não encontrado"));
    }

    public Leilao inserir(Leilao dados) {
        dados.setId(null);
        dados.setPublicador(autenticacao.getUsuarioAutenticado());
        validarPeriodo(dados);
        return repository.save(dados);
    }

    public Leilao alterar(Long id, Leilao dados) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        validarPeriodo(dados);
        registro.setTitulo(dados.getTitulo());
        registro.setDescricao(dados.getDescricao());
        registro.setDescricaoDetalhada(dados.getDescricaoDetalhada());
        registro.setObservacao(dados.getObservacao());
        registro.setDataHoraInicio(dados.getDataHoraInicio());
        registro.setDataHoraFim(dados.getDataHoraFim());
        registro.setCategoria(dados.getCategoria());
        registro.setStatus(dados.getStatus());
        registro.setValorIncremento(dados.getValorIncremento());
        registro.setLanceMinimo(dados.getLanceMinimo());
        return repository.save(registro);
    }

    public void remover(Long id) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        repository.delete(registro);
    }

    private void verificarDono(Leilao registro) {
        var dono = registro.getPublicador();
        if (dono == null || !dono.getId().equals(autenticacao.getUsuarioAutenticado().getId())) {
            throw new BusinessException("Apenas o responsável pode modificar este registro");
        }
    }

    private void validarPeriodo(Leilao dados) {
        if (!dados.getDataHoraFim().isAfter(dados.getDataHoraInicio())) {
            throw new BusinessException("O encerramento deve ser posterior à abertura");
        }
    }
}
