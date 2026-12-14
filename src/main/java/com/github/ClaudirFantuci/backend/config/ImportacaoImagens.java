package com.github.ClaudirFantuci.backend.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import com.github.ClaudirFantuci.backend.repository.ImagemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ImportacaoImagens implements CommandLineRunner {
    private final ImagemRepository imagens;
    private final TransactionTemplate transacao;

    @Value("${leilao.upload-dir:uploads}")
    private String diretorio;

    @Override
    public void run(String... args) {
        Path raiz = Path.of(diretorio);
        if (!Files.isDirectory(raiz)) return;
        try (var arquivos = Files.list(raiz)) {
            arquivos.filter(p -> p.getFileName().toString().matches("[a-f0-9-]{36}\\.png"))
                    .filter(p -> Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS))
                    .forEach(this::importar);
        } catch (IOException | UncheckedIOException e) {
            log.warn("Não foi possível percorrer os uploads antigos", e);
        }
    }

    private void importar(Path arquivo) {
        String nome = arquivo.getFileName().toString();
        try {
            transacao.executeWithoutResult(status -> imagens.pendenteDeImportacao(nome).ifPresent(imagem -> {
                try {
                    // PNGs gerados anteriormente pelo servidor, com até 20 megapixels.
                    if (Files.size(arquivo) > 85L * 1024 * 1024) throw new IOException("Arquivo grande demais");
                    byte[] png = Files.readAllBytes(arquivo);
                    byte[] assinatura = {(byte) 137, 80, 78, 71, 13, 10, 26, 10};
                    if (!Arrays.equals(assinatura, Arrays.copyOf(png, assinatura.length)))
                        throw new IOException("PNG inválido");
                    imagem.armazenar(png);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }));
        } catch (RuntimeException e) {
            log.warn("Não foi possível importar {}. O arquivo original foi preservado.", nome, e);
        }
    }
}
