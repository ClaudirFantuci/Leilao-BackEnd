package com.github.ClaudirFantuci.backend.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class BrevoEmailService {
    private static final String ENDPOINT = "https://api.brevo.com/v3/smtp/email";

    private final RestClient client;
    private final String apiKey;
    private final String senderEmail;
    private final String senderName;

    public BrevoEmailService(
            RestClient.Builder builder,
            @Value("${brevo.api-key:}") String apiKey,
            @Value("${brevo.sender.email:}") String senderEmail,
            @Value("${brevo.sender.name:Leilao de Carros}") String senderName) {
        this.client = builder.build();
        this.apiKey = apiKey;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
    }

    public boolean configurado() {
        return !apiKey.isBlank() && !senderEmail.isBlank();
    }

    public void enviar(String destinatario, String assunto, String texto) {
        if (!configurado()) {
            throw new IllegalStateException("Configure a chave da API e o remetente verificado do Brevo.");
        }

        var payload = Map.of(
                "sender", Map.of("name", senderName, "email", senderEmail),
                "to", List.of(Map.of("email", destinatario)),
                "subject", assunto,
                "textContent", texto);

        client.post()
                .uri(ENDPOINT)
                .header("api-key", apiKey)
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }
}
