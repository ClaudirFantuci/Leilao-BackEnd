package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.Imagem;
import com.github.ClaudirFantuci.backend.repository.ImagemRepository;
import com.github.ClaudirFantuci.backend.exception.NotFoundException;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;
import com.github.ClaudirFantuci.backend.repository.LeilaoRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class ImagemService {
    private final ImagemRepository repository;
    private final AuthPessoaProvider autenticacao;
    private final LeilaoRepository leiloes;

    public List<Imagem> buscarTodos() {
        return repository.findAll();
    }

    public Imagem buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Registro não encontrado"));
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public Imagem inserir(Imagem dados) {
        dados.setId(null);
        dados.setDataHoraCadastro(java.time.LocalDateTime.now());
        verificarDono(dados);
        return repository.save(dados);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public Imagem alterar(Long id, Imagem dados) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        verificarDono(dados);
        registro.setNomeImagem(dados.getNomeImagem());
        registro.setLeilao(dados.getLeilao());
        return repository.save(registro);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
    public void remover(Long id) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        repository.delete(registro);
    }

    private void verificarDono(Imagem registro) {
        var dono = leiloes.findById(registro.getLeilao().getId()).orElseThrow().getPublicador();
        if (autenticacao.getUsuarioAutenticado().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"))) return;
        if (dono == null || !dono.getId().equals(autenticacao.getUsuarioAutenticado().getId())) {
            throw new BusinessException("Apenas o responsável pode modificar este registro");
        }
    }
}
