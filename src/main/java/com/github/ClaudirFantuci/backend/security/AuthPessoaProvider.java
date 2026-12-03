package com.github.ClaudirFantuci.backend.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import com.github.ClaudirFantuci.backend.model.Pessoa;

@Component
public class AuthPessoaProvider {
    public Pessoa getUsuarioAutenticado() {
        return (Pessoa) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
