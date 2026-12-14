package com.github.ClaudirFantuci.backend.dto;

import java.math.BigDecimal;

public record Participacao(LeilaoResumo leilao, BigDecimal meuLance, boolean venceu) {}
