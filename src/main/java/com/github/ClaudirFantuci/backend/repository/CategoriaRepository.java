package com.github.ClaudirFantuci.backend.repository;

import com.github.ClaudirFantuci.backend.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Categoria> {

}
