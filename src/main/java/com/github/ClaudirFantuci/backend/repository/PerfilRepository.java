package com.github.ClaudirFantuci.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.github.ClaudirFantuci.backend.model.Perfil;

public interface PerfilRepository extends JpaRepository<Perfil, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Perfil> {

    java.util.Optional<Perfil> findByTipo(com.github.ClaudirFantuci.backend.enums.TipoPerfil tipo);
}
