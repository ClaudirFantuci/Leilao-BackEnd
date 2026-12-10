package com.github.ClaudirFantuci.backend.dto;
import java.util.List;
import com.github.ClaudirFantuci.backend.model.Pessoa;
public record PessoaResposta(Long id,String nome,String email,Boolean ativo,List<String> perfis) {
 public static PessoaResposta of(Pessoa p) {return new PessoaResposta(p.getId(),p.getNome(),p.getEmail(),p.getAtivo(),p.getAuthorities().stream().map(a->a.getAuthority()).toList());}
}
