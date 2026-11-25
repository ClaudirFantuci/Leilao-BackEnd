package com.github.ClaudirFantuci.backend.service;

import java.util.Date;
import java.util.UUID;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
import com.github.ClaudirFantuci.backend.model.Pessoa;
import com.github.ClaudirFantuci.backend.repository.PessoaRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ContaService {
    private final PessoaRepository pessoas;
    private final PasswordEncoder encoder;
    private final JavaMailSender mail;
    private final SpringTemplateEngine templates;
    @Value("${spring.mail.username:}") private String remetente;

    public void cadastrar(String nome, String email, String senha) {
        if (pessoas.findByEmail(email).isPresent()) throw new BusinessException("E-mail já cadastrado");
        Pessoa pessoa = new Pessoa();
        pessoa.setNome(nome.trim());
        pessoa.setEmail(email);
        pessoa.setAtivo(true);
        pessoa.setSenha(encoder.encode(senha));
        pessoas.saveAndFlush(pessoa);
        enviar(email, "Cadastro confirmado", "Sua conta no leilão de carros está pronta.");
    }

    public void recuperar(String email) {
        pessoas.bloquearPorEmail(email).ifPresent(pessoa -> {
            String codigo = UUID.randomUUID().toString();
            pessoa.setCodigoValidacao(encoder.encode(codigo));
            pessoa.setValidadeCodigoValidacao(new Date(System.currentTimeMillis() + 900_000));
            enviar(email, "Recuperação de senha", "Use este código em até 15 minutos: " + codigo);
        });
    }

    public void redefinir(String email, String codigo, String senha) {
        Pessoa pessoa = pessoas.bloquearPorEmail(email).orElseThrow(this::codigoInvalido);
        if (pessoa.getValidadeCodigoValidacao() == null || !pessoa.getValidadeCodigoValidacao().after(new Date())
                || !encoder.matches(codigo, pessoa.getCodigoValidacao())) throw codigoInvalido();
        trocarSenha(pessoa, senha);
    }

    private BusinessException codigoInvalido() {
        return new BusinessException("Código inválido ou expirado");
    }

    public void alterar(String email, String atual, String senha) {
        Pessoa pessoa = pessoas.bloquearPorEmail(email).orElseThrow();
        if (!encoder.matches(atual, pessoa.getSenha())) throw new BusinessException("Senha atual incorreta");
        trocarSenha(pessoa, senha);
    }

    private void trocarSenha(Pessoa pessoa, String senha) {
        pessoa.setSenha(encoder.encode(senha));
        pessoa.setCodigoValidacao(null);
        pessoa.setValidadeCodigoValidacao(null);
    }

    private void enviar(String email, String assunto, String mensagem) {
        Context contexto = new Context();
        contexto.setVariable("mensagem", mensagem);
        mail.send(mime -> {
            MimeMessageHelper helper = new MimeMessageHelper(mime, "UTF-8");
            if (!remetente.isBlank()) helper.setFrom(remetente);
            helper.setTo(email);
            helper.setSubject(assunto);
            helper.setText(templates.process("conta", contexto), true);
        });
    }
}
