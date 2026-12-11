package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.github.ClaudirFantuci.backend.model.Lance;
import com.github.ClaudirFantuci.backend.repository.LanceRepository;
import com.github.ClaudirFantuci.backend.exception.NotFoundException;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;
import com.github.ClaudirFantuci.backend.repository.LeilaoRepository;

@Service
@Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
public class LanceService {
    private final LanceRepository repository;
    private final AuthPessoaProvider autenticacao;
    private final LeilaoRepository leiloes;
    private final org.springframework.context.ApplicationEventPublisher eventos;

    @org.springframework.beans.factory.annotation.Autowired
    public LanceService(LanceRepository repository, AuthPessoaProvider autenticacao, LeilaoRepository leiloes,
            org.springframework.context.ApplicationEventPublisher eventos) {
        this.repository = repository;
        this.autenticacao = autenticacao;
        this.leiloes = leiloes;
        this.eventos = eventos;
    }

    public List<Lance> buscarTodos(Long leilao) {
        return leilao == null ? repository.findAll() : repository.findByLeilaoIdOrderByValorLanceDesc(leilao);
    }

    public Lance buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Registro não encontrado"));
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','COMPRADOR')")
    public Lance inserir(Lance dados) {
        dados.setId(null);
        dados.setPessoa(autenticacao.getUsuarioAutenticado());
        dados.setDataHora(java.time.LocalDateTime.now());
        validarLance(dados, null);
        var salvo = repository.save(dados);
        eventos.publishEvent(new com.github.ClaudirFantuci.backend.websocket.LanceAtualizado(salvo.getLeilao().getId()));
        return salvo;
    }

    public Lance alterar(Long id, Lance dados) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        dados.setLeilao(registro.getLeilao());
        validarLance(dados, id);
        registro.setValorLance(dados.getValorLance());
        var salvo = repository.save(registro);
        eventos.publishEvent(new com.github.ClaudirFantuci.backend.websocket.LanceAtualizado(salvo.getLeilao().getId()));
        return salvo;
    }

    public void remover(Long id) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        validarRetirada(registro);
        repository.delete(registro);
        eventos.publishEvent(new com.github.ClaudirFantuci.backend.websocket.LanceAtualizado(registro.getLeilao().getId()));
    }

    private void validarRetirada(Lance registro) {
        var leilao = leiloes.bloquear(registro.getLeilao().getId()).orElseThrow();
        if (leilao.getStatus() != com.github.ClaudirFantuci.backend.enums.StatusLeilao.ABERTO
                || !java.time.LocalDateTime.now().isBefore(leilao.getDataHoraFim())) {
            throw new BusinessException("O leilão já foi encerrado");
        }
    }

    private void verificarDono(Lance registro) {
        var dono = registro.getPessoa();
        if (dono == null || !dono.getId().equals(autenticacao.getUsuarioAutenticado().getId())) {
            throw new BusinessException("Apenas o responsável pode modificar este registro");
        }
    }

    private void validarLance(Lance dados, Long idAtual) {
        if (dados.getLeilao().getId() == null) throw new BusinessException("Selecione um leilão");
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
        var maior = repository.maiorValor(leilao.getId(), idAtual);
        var minimo = maior == null ? leilao.getLanceMinimo() : maior.add(leilao.getValorIncremento());
        if (dados.getValorLance().compareTo(minimo) < 0) {
            throw new BusinessException("O lance mínimo é " + minimo);
        }
        dados.setLeilao(leilao);
    }
}
