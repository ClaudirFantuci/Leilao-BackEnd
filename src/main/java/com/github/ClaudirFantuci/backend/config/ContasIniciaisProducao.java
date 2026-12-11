package com.github.ClaudirFantuci.backend.config;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.github.ClaudirFantuci.backend.enums.TipoPerfil;
import com.github.ClaudirFantuci.backend.model.Pessoa;
import com.github.ClaudirFantuci.backend.model.PessoaPerfil;
import com.github.ClaudirFantuci.backend.repository.PerfilRepository;
import com.github.ClaudirFantuci.backend.repository.PessoaRepository;

import lombok.RequiredArgsConstructor;

@Component
@Profile("prod")
@Order(10)
@RequiredArgsConstructor
public class ContasIniciaisProducao implements CommandLineRunner {
    private final PessoaRepository pessoas;
    private final PerfilRepository perfis;
    private final PasswordEncoder encoder;

    @Value("${BOOTSTRAP_ADMIN_EMAIL:}") private String adminEmail;
    @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") private String adminPassword;
    @Value("${BOOTSTRAP_ADMIN_NAME:Administrador}") private String adminName;
    @Value("${BOOTSTRAP_BUYER_EMAIL:}") private String buyerEmail;
    @Value("${BOOTSTRAP_BUYER_PASSWORD:}") private String buyerPassword;
    @Value("${BOOTSTRAP_BUYER_NAME:Comprador}") private String buyerName;

    @Override
    @Transactional
    public void run(String... args) {
        String emailAdmin = emailObrigatorio(adminEmail, "BOOTSTRAP_ADMIN_EMAIL");
        String emailComprador = emailObrigatorio(buyerEmail, "BOOTSTRAP_BUYER_EMAIL");
        if (emailAdmin.equals(emailComprador)) {
            throw new IllegalStateException("O e-mail do administrador e do comprador devem ser diferentes.");
        }

        criarSeAusente(emailAdmin, adminName, adminPassword, TipoPerfil.ADMIN);
        criarSeAusente(emailComprador, buyerName, buyerPassword, TipoPerfil.COMPRADOR);
    }

    private String emailObrigatorio(String valor, String variavel) {
        String email = valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
        if (email.isBlank() || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalStateException("Informe um e-mail válido em " + variavel + ".");
        }
        return email;
    }

    private void criarSeAusente(String email, String nome, String senha, TipoPerfil tipo) {
        var existente = pessoas.findByEmail(email);
        if (existente.isPresent()) {
            boolean possuiPerfil = existente.get().getPessoaPerfil() != null
                    && existente.get().getPessoaPerfil().stream()
                            .anyMatch(vinculo -> vinculo.getPerfil().getTipo() == tipo);
            if (!possuiPerfil) {
                throw new IllegalStateException("A conta " + email + " já existe sem o perfil " + tipo
                        + ". Use um e-mail exclusivo para a conta inicial.");
            }
            return;
        }

        if (senha == null || senha.length() < 12
                || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("A senha de " + tipo + " deve ter de 12 a 72 bytes.");
        }

        var pessoa = new Pessoa();
        pessoa.setNome(nome == null || nome.isBlank() ? tipo.name() : nome.trim());
        pessoa.setEmail(email);
        pessoa.setSenha(encoder.encode(senha));
        pessoa.setAtivo(true);

        var vinculo = new PessoaPerfil();
        vinculo.setPerfil(perfis.findByTipo(tipo).orElseThrow(
                () -> new IllegalStateException("O perfil " + tipo + " não foi inicializado.")));
        pessoa.setPessoaPerfil(new ArrayList<>(List.of(vinculo)));
        pessoas.saveAndFlush(pessoa);
    }
}
