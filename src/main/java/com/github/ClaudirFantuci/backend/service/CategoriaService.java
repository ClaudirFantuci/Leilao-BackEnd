package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.Categoria;
import com.github.ClaudirFantuci.backend.repository.CategoriaRepository;
import com.github.ClaudirFantuci.backend.exception.NotFoundException;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoriaService {
    private final CategoriaRepository repository;
    private final com.github.ClaudirFantuci.backend.repository.LeilaoRepository leiloes;
    private final AuthPessoaProvider autenticacao;

    public List<Categoria> buscarTodos() {
        return repository.findAll();
    }

    public Categoria buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Registro não encontrado"));
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAuthority('ADMIN')")
    public Categoria inserir(Categoria dados) {
        dados.setId(null);
        dados.setCriador(autenticacao.getUsuarioAutenticado());
        return repository.save(dados);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAuthority('ADMIN')")
    public Categoria alterar(Long id, Categoria dados) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        registro.setNome(dados.getNome());
        registro.setObservacao(dados.getObservacao());
        return repository.save(registro);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAuthority('ADMIN')")
    public void remover(Long id) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        if (leiloes.existsByCategoriaId(id)) throw new BusinessException("A categoria possui carros vinculados");
        repository.delete(registro);
    }

    private void verificarDono(Categoria registro) {
        var dono = registro.getCriador();
        if (autenticacao.getUsuarioAutenticado().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"))) return;
        if (dono == null || !dono.getId().equals(autenticacao.getUsuarioAutenticado().getId())) {
            throw new BusinessException("Apenas o responsável pode modificar este registro");
        }
    }
}
