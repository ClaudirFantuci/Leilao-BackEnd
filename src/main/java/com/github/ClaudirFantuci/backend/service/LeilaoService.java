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
@Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
@RequiredArgsConstructor
public class LeilaoService {
    private final LeilaoRepository repository;
    private final com.github.ClaudirFantuci.backend.repository.LanceRepository lances;
    private final com.github.ClaudirFantuci.backend.repository.CategoriaRepository categorias;

    private Leilao buscarEditavel(Long id) {
        var registro = repository.bloquear(id).orElseThrow(() -> new NotFoundException("Leilão não encontrado"));
        verificarDono(registro);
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
        dados.setPublicador(autenticacao.getUsuarioAutenticado());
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
        registro.setStatus(dados.getStatus());
        registro.setValorIncremento(dados.getValorIncremento());
        registro.setLanceMinimo(dados.getLanceMinimo());
        return repository.save(registro);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public void remover(Long id) {
        var registro = buscarEditavel(id);
        repository.delete(registro);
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
