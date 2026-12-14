package com.github.ClaudirFantuci.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record IdReferencia(@NotNull @Positive Long id) {}
