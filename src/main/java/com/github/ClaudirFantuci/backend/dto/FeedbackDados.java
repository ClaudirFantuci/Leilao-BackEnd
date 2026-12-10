package com.github.ClaudirFantuci.backend.dto;
import jakarta.validation.constraints.*;
public record FeedbackDados(@NotNull Long leilaoId,@NotNull @Min(1) @Max(5) Integer nota,@NotBlank @Size(max=255) String comentario) {}
