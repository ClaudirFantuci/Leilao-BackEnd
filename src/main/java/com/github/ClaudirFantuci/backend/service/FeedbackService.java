package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.Feedback;
import com.github.ClaudirFantuci.backend.repository.FeedbackRepository;
import com.github.ClaudirFantuci.backend.exception.NotFoundException;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;

@Service
@Transactional
@RequiredArgsConstructor
public class FeedbackService {
    private final FeedbackRepository repository;
    private final AuthPessoaProvider autenticacao;

    public List<Feedback> buscarTodos() {
        return repository.findAll();
    }

    public Feedback buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Registro não encontrado"));
    }

    public Feedback inserir(Feedback dados) {
        dados.setId(null);
        dados.setAutor(autenticacao.getUsuarioAutenticado());
        dados.setDataHora(java.time.LocalDateTime.now());
        return repository.save(dados);
    }

    public Feedback alterar(Long id, Feedback dados) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        registro.setComentario(dados.getComentario());
        registro.setNota(dados.getNota());
        registro.setDestinatario(dados.getDestinatario());
        return repository.save(registro);
    }

    public void remover(Long id) {
        var registro = buscarPorId(id);
        verificarDono(registro);
        repository.delete(registro);
    }

    private void verificarDono(Feedback registro) {
        var dono = registro.getAutor();
        if (dono == null || !dono.getId().equals(autenticacao.getUsuarioAutenticado().getId())) {
            throw new BusinessException("Apenas o responsável pode modificar este registro");
        }
    }
}
