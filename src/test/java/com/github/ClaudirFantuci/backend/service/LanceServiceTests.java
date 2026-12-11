package com.github.ClaudirFantuci.backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import com.github.ClaudirFantuci.backend.enums.StatusLeilao;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
import com.github.ClaudirFantuci.backend.model.*;
import com.github.ClaudirFantuci.backend.repository.*;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;

class LanceServiceTests {
    private final LanceRepository lances = mock(LanceRepository.class);
    private final LeilaoRepository leiloes = mock(LeilaoRepository.class);
    private final AuthPessoaProvider autenticacao = mock(AuthPessoaProvider.class);
    private final ApplicationEventPublisher eventos = mock(ApplicationEventPublisher.class);
    private final LanceService service = new LanceService(lances, autenticacao, leiloes, eventos);
    private final Leilao carro = new Leilao();
    private final Pessoa vendedor = new Pessoa();
    private final Lance proposta = new Lance();

    @BeforeEach
    void preparar() {
        Pessoa comprador = new Pessoa();
        comprador.setId(2L);
        vendedor.setId(1L);
        carro.setId(4L);
        carro.setPublicador(vendedor);
        carro.setStatus(StatusLeilao.ABERTO);
        carro.setDataHoraInicio(LocalDateTime.now().minusHours(1));
        carro.setDataHoraFim(LocalDateTime.now().plusHours(1));
        carro.setLanceMinimo(new BigDecimal("19000.00"));
        carro.setValorIncremento(new BigDecimal("100.10"));
        proposta.setLeilao(carro);
        proposta.setValorLance(carro.getLanceMinimo());
        when(leiloes.bloquear(4L)).thenReturn(Optional.of(carro));
        when(autenticacao.getUsuarioAutenticado()).thenReturn(comprador);
    }

    @Test
    void aceitaPrimeiroLanceNoMinimo() {
        service.inserir(proposta);
        assertEquals(2L, proposta.getPessoa().getId());
        verify(lances).save(proposta);
    }

    @Test
    void exigeIncrementoAteOUltimoCentavo() {
        when(lances.maiorValor(4L, null)).thenReturn(new BigDecimal("20000.01"));
        proposta.setValorLance(new BigDecimal("20100.10"));
        assertThrows(BusinessException.class, () -> service.inserir(proposta));
        proposta.setValorLance(new BigDecimal("20100.11"));
        service.inserir(proposta);
        verify(lances).save(proposta);
    }

    @Test
    void rejeitaLanceDoVendedor() {
        when(autenticacao.getUsuarioAutenticado()).thenReturn(vendedor);
        assertThrows(BusinessException.class, () -> service.inserir(proposta));
        verify(lances, never()).save(any());
    }

    @Test
    void rejeitaLanceDepoisDoEncerramento() {
        carro.setDataHoraFim(LocalDateTime.now().minusMinutes(1));
        assertThrows(BusinessException.class, () -> service.inserir(proposta));
        verify(lances, never()).save(any());
    }
}
