package com.github.ClaudirFantuci.backend.service;

import java.util.Date;
import java.util.UUID;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.MessageSource;
import java.util.Locale;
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
    private final com.github.ClaudirFantuci.backend.repository.PerfilRepository perfis;
    private final JavaMailSender mail;
    private final BrevoEmailService brevo;
    private final MessageSource mensagens;
    @Value("${spring.mail.username:}") private String remetente;

    public void cadastrar(String nome, String email, String senha) {
        if (pessoas.findByEmail(email).isPresent()) throw new BusinessException("E-mail jÃ¡ cadastrado");
        Pessoa pessoa = new Pessoa();
        pessoa.setNome(nome.trim());
        pessoa.setEmail(email);
        pessoa.setAtivo(true);
        pessoa.setSenha(encoder.encode(senha));
        var perfil=perfis.findByTipo(com.github.ClaudirFantuci.backend.enums.TipoPerfil.COMPRADOR).orElseThrow(()->new BusinessException("Perfil COMPRADOR não configurado"));
        var vinculo=new com.github.ClaudirFantuci.backend.model.PessoaPerfil();vinculo.setPessoa(pessoa);vinculo.setPerfil(perfil);
        pessoa.setPessoaPerfil(new java.util.ArrayList<>(java.util.List.of(vinculo)));
        validarTamanhoSenha(senha);
        pessoas.saveAndFlush(pessoa);
        enviar(email, "Cadastro confirmado", "conta.email.cadastro", null);
    }

    public void recuperar(String email) {
        pessoas.bloquearPorEmail(email).ifPresent(pessoa -> {
            String codigo = UUID.randomUUID().toString();
            pessoa.setCodigoValidacao(encoder.encode(codigo));
            pessoa.setValidadeCodigoValidacao(new Date(System.currentTimeMillis() + 900_000));
            enviar(email, "RecuperaÃ§Ã£o de senha", "conta.email.recuperacao", codigo);
        });
    }

    public void redefinir(String email, String codigo, String senha) {
        Pessoa pessoa = pessoas.bloquearPorEmail(email).orElseThrow(this::codigoInvalido);
        if (pessoa.getValidadeCodigoValidacao() == null || !pessoa.getValidadeCodigoValidacao().after(new Date())
                || !encoder.matches(codigo, pessoa.getCodigoValidacao())) throw codigoInvalido();
        trocarSenha(pessoa, senha);
    }

    public void sair(String email) {
        Pessoa pessoa = pessoas.bloquearPorEmail(email).orElseThrow();
        pessoa.setVersaoSessao(pessoa.getVersaoSessao() == null ? 1L : pessoa.getVersaoSessao() + 1);
    }

    private BusinessException codigoInvalido() {
        return new BusinessException("CÃ³digo invÃ¡lido ou expirado");
    }

    public void alterar(String email, String atual, String senha) {
        Pessoa pessoa = pessoas.bloquearPorEmail(email).orElseThrow();
        if (!encoder.matches(atual, pessoa.getSenha())) throw new BusinessException("Senha atual incorreta");
        trocarSenha(pessoa, senha);
    }

    private void trocarSenha(Pessoa pessoa, String senha) {
        validarTamanhoSenha(senha);
        pessoa.setSenha(encoder.encode(senha));
        pessoa.setVersaoSessao(pessoa.getVersaoSessao() == null ? 1L : pessoa.getVersaoSessao() + 1);
        pessoa.setCodigoValidacao(null);
        pessoa.setValidadeCodigoValidacao(null);
    }

    private void validarTamanhoSenha(String senha) {
        if (senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("A senha excede o limite de 72 bytes");
        }
    }

    private void enviar(String email, String assunto, String template, String codigo) {
        SimpleMailMessage mensagem = new SimpleMailMessage();
        if (!remetente.isBlank()) mensagem.setFrom(remetente);
        mensagem.setTo(email);
        mensagem.setSubject(assunto);
        String texto = mensagens.getMessage(template, new Object[] { codigo }, Locale.forLanguageTag("pt-BR"));
        if (brevo.configurado()) {
            brevo.enviar(email, assunto, texto);
            return;
        }
        mensagem.setText(texto);
        mail.send(mensagem);
    }
}
