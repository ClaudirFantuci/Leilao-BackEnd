package com.github.ClaudirFantuci.backend.dto;

import lombok.Data;

@Data
public class PessoaRequestDTO {
    @jakarta.validation.constraints.NotBlank
    @jakarta.validation.constraints.Email
    @jakarta.validation.constraints.Size(max = 254)
    private String email;
    @jakarta.validation.constraints.NotBlank
    @jakarta.validation.constraints.Size(max = 72)
    private String senha;

}
