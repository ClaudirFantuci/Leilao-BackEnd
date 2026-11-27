package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.Lance;
import com.github.ClaudirFantuci.backend.repository.LanceRepository;
import com.github.ClaudirFantuci.backend.exception.NotFoundException;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;
import com.github.ClaudirFantuci.backend.repository.LeilaoRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class LanceService {
    private final LanceRepository repository;
    private final AuthPessoaProvider autenticacao;
    private final LeilaoRepository leiloes;

    public List<Lance> buscarTodos() {
        return repository.findAll();
    }

    public Lance buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Registro não encontrado"));
    }

    public Lance inserir(Lance dados) {
        dados.setId(null);
        dados.setPessoa(autenticacao.getUsuarioAutenticado());
        dados.setDataHora(java.time.LocalDateTime.now());
        validarLance(dados, null);
        return repository.save(dados);
    }

    public Lance alterar(Long id, Lance dados) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        dados.setLeilao(registro.getLeilao());
        validarLance(dados, id);
        registro.setValorLance(dados.getValorLance());
        return repository.save(registro);
    }

    public void remover(Long id) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        repository.delete(registro);
    }

    private void verificarDono(Lance registro) {
        var dono = registro.getPessoa();
        if (dono == null || !dono.getId().equals(autenticacao.getUsuarioAutenticado().getId())) {
            throw new BusinessException("Apenas o responsável pode modificar este registro");
        }
    }

    private void validarLance(Lance dados, Long idAtual) {
        var leilao = leiloes.bloquear(dados.getLeilao().getId())
                .orElseThrow(() -> new NotFoundException("Leilão não encontrado"));
        var agora = java.time.LocalDateTime.now();
        if (leilao.getStatus() != com.github.ClaudirFantuci.backend.enums.StatusLeilao.ABERTO
                || agora.isBefore(leilao.getDataHoraInicio()) || !agora.isBefore(leilao.getDataHoraFim())) {
            throw new BusinessException("O leilão está fechado para lances");
        }
        if (leilao.getPublicador().getId().equals(autenticacao.getUsuarioAutenticado().getId())) {
            throw new BusinessException("O publicador não pode dar lance no próprio carro");
        }
        Float maior = repository.maiorValor(leilao.getId(), idAtual);
        double minimo = maior == null ? leilao.getLanceMinimo() : Math.round((maior.doubleValue() + leilao.getValorIncremento()) * 100) / 100d;
        if (Math.round(dados.getValorLance().doubleValue() * 100) / 100d < minimo) {
            throw new BusinessException("O lance mínimo é " + minimo);
        }
        dados.setLeilao(leilao);
    }
}
