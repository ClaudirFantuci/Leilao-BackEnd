package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import java.time.LocalDateTime;
import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
import com.github.ClaudirFantuci.backend.repository.PessoaRepository;
import com.github.ClaudirFantuci.backend.websocket.LanceAtualizado;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.Leilao;
import com.github.ClaudirFantuci.backend.repository.LeilaoRepository;
import com.github.ClaudirFantuci.backend.exception.NotFoundException;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;

@Service
@Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
@RequiredArgsConstructor
public class LeilaoService {
    private final LeilaoRepository repository;
    private final com.github.ClaudirFantuci.backend.repository.LanceRepository lances;
    private final com.github.ClaudirFantuci.backend.repository.CategoriaRepository categorias;

    private final PessoaRepository pessoas;
    private final ApplicationEventPublisher eventos;

    private Leilao bloquearProprio(Long id) {
        var registro = repository.bloquear(id).orElseThrow(() -> new NotFoundException("Leilão não encontrado"));
        verificarDono(registro);
        return registro;
    }

    private Leilao buscarEditavel(Long id) {
        var registro = bloquearProprio(id);
        if (registro.getStatus() != StatusLeilao.EM_ANALISE && !emAndamentoOuAgendado(registro)) {
            throw new BusinessException("O histórico deste leilão deve ser preservado");
        }
        if (lances.existsByLeilaoId(id)) throw new BusinessException("Este carro já recebeu lances");
        return registro;
    }
    private final AuthPessoaProvider autenticacao;

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public List<Leilao> buscarTodos() {
        var usuario = autenticacao.getUsuarioAutenticado();
        if (usuario.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"))) {
            return repository.findAll();
        }
        return repository.findAll((raiz, consulta, construtor) ->
                construtor.equal(raiz.get("publicador").get("id"), usuario.getId()));
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public Leilao buscarPorId(Long id) {
        var registro = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Registro não encontrado"));
        verificarDono(registro);
        return registro;
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public Leilao inserir(Leilao dados) {
        return inserir(dados, null);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public Leilao inserir(Leilao dados, Long vendedorId) {
        Leilao entrada = dados;
        dados = new Leilao();
        dados.setTitulo(entrada.getTitulo());
        dados.setDescricao(entrada.getDescricao());
        dados.setDescricaoDetalhada(entrada.getDescricaoDetalhada());
        dados.setObservacao(entrada.getObservacao());
        dados.setDataHoraInicio(entrada.getDataHoraInicio());
        dados.setDataHoraFim(entrada.getDataHoraFim());
        dados.setCategoria(entrada.getCategoria());
        dados.setStatus(entrada.getStatus());
        dados.setValorIncremento(entrada.getValorIncremento());
        dados.setLanceMinimo(entrada.getLanceMinimo());
        var publicador = autenticacao.getUsuarioAutenticado();
        if (vendedorId != null) {
            if (publicador.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ADMIN"))) {
                throw new AccessDeniedException("Somente administradores podem escolher o vendedor");
            }
            publicador = pessoas.vendedorAtivo(vendedorId)
                    .orElseThrow(() -> new BusinessException("Escolha um vendedor ativo"));
        }
        dados.setPublicador(publicador);
        if (dados.getStatus() != StatusLeilao.EM_ANALISE && dados.getStatus() != StatusLeilao.ABERTO)
            throw new BusinessException("Situação inicial inválida");
        if (dados.getStatus() == StatusLeilao.ABERTO && !emAndamentoOuAgendado(dados))
            throw new BusinessException("O término precisa estar no futuro");
        validarPeriodo(dados);
        return repository.save(dados);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public Leilao alterar(Long id, Leilao dados) {
        var registro = buscarEditavel(id);
        validarPeriodo(dados);
        registro.setTitulo(dados.getTitulo());
        registro.setDescricao(dados.getDescricao());
        registro.setDescricaoDetalhada(dados.getDescricaoDetalhada());
        registro.setObservacao(dados.getObservacao());
        registro.setDataHoraInicio(dados.getDataHoraInicio());
        registro.setDataHoraFim(dados.getDataHoraFim());
        registro.setCategoria(dados.getCategoria());
        if (dados.getStatus() != registro.getStatus())
            throw new BusinessException("Use a ação específica para alterar a situação do leilão");
        if (registro.getStatus() == StatusLeilao.ABERTO && !emAndamentoOuAgendado(registro))
            throw new BusinessException("Use Encerrar para finalizar o leilão");
        registro.setValorIncremento(dados.getValorIncremento());
        registro.setLanceMinimo(dados.getLanceMinimo());
        return repository.save(registro);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public void remover(Long id) {
        var registro = buscarEditavel(id);
        repository.delete(registro);
    }

    private boolean emAndamentoOuAgendado(Leilao lote) {
        return lote.getStatus() == StatusLeilao.ABERTO && lote.getDataHoraFim().isAfter(LocalDateTime.now());
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public void transicionar(Long id, StatusLeilao destino) {
        var lote = bloquearProprio(id);
        var agora = LocalDateTime.now();
        boolean analise = lote.getStatus() == StatusLeilao.EM_ANALISE;
        boolean aberto = emAndamentoOuAgendado(lote);
        switch (destino) {
            case ABERTO -> {
                if (!analise) throw new BusinessException("Somente leilões em análise podem ser abertos");
                if (agora.isBefore(lote.getDataHoraInicio()) || !agora.isBefore(lote.getDataHoraFim()))
                    throw new BusinessException("O horário atual deve estar dentro do período do leilão");
            }
            case ENCERRADO -> {
                if (!aberto || !agora.isAfter(lote.getDataHoraInicio()))
                    throw new BusinessException("Somente leilões em andamento podem ser encerrados");
                lote.setDataHoraFim(agora);
            }
            case CANCELADO -> {
                if (!analise && !aberto) throw new BusinessException("Este leilão não pode ser cancelado");
            }
            default -> throw new BusinessException("Situação inválida");
        }
        lote.setStatus(destino);
        eventos.publishEvent(new LanceAtualizado(id));
    }

    private void verificarDono(Leilao registro) {
        var dono = registro.getPublicador();
        if (autenticacao.getUsuarioAutenticado().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"))) return;
        if (dono == null || !dono.getId().equals(autenticacao.getUsuarioAutenticado().getId())) {
            throw new BusinessException("Apenas o responsável pode modificar este registro");
        }
    }

    private void validarPeriodo(Leilao dados) {
        Long categoria = dados.getCategoria().getId();
        if (categoria == null) throw new BusinessException("Selecione uma categoria");
        dados.setCategoria(categorias.findById(categoria).orElseThrow(() -> new NotFoundException("Categoria não encontrada")));
        if (!dados.getDataHoraFim().isAfter(dados.getDataHoraInicio())) {
            throw new BusinessException("O encerramento deve ser posterior à abertura");
        }
    }
}
