package com.github.ClaudirFantuci.backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.repository.PerfilRepository;
import com.github.ClaudirFantuci.backend.enums.TipoPerfil;
import com.github.ClaudirFantuci.backend.model.Perfil;

@Component
@Order(0)
@RequiredArgsConstructor
public class PerfisIniciais implements CommandLineRunner {
    private final PerfilRepository repository;

    @Override
    @Transactional
    public void run(String... args) {
        for (var tipo : TipoPerfil.values()) {
            if (repository.findByTipo(tipo).isEmpty()) {
                var perfil = new Perfil();
                perfil.setTipo(tipo);
                repository.save(perfil);
            }
        }
    }
}
