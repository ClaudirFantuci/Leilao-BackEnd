package com.github.ClaudirFantuci.backend.dto;
import jakarta.validation.constraints.*;
public record PessoaDados(@NotBlank @Size(max=120) String nome,@NotBlank @Email @Size(max=254) String email,@Size(max=72) String senha,Boolean ativo) {}
