package com.github.ClaudirFantuci.backend.dto;

public record GestaoLeilao(LeilaoResposta leilao, LanceResposta maiorLance,
        Pagina<LanceResposta> lances, PagamentoResposta pagamento) {}
