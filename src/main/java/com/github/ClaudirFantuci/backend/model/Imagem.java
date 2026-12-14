package com.github.ClaudirFantuci.backend.model;


import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Data
@Table(name = "imagem")
public class Imagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{validation.nomeImagem.notblank}")
    @jakarta.validation.constraints.Size(max = 255)
    private String nomeImagem;

    @Column(length = 2048)
    @jakarta.validation.constraints.Size(max = 2048)
    private String urlExterna;

    private LocalDateTime dataHoraCadastro;

    @ManyToOne
    @JoinColumn(name = "id_leilao")
    @jakarta.validation.constraints.NotNull
    private Leilao leilao;

    // O PNG normalizado pode ser maior que o arquivo original. Evita linhas grandes no TiDB.
    private static final int TAMANHO_BLOCO = 1024 * 1024;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "imagem_conteudo", joinColumns = @JoinColumn(name = "imagem_id"))
    @OrderColumn(name = "posicao")
    @JsonIgnore
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    @lombok.Getter(lombok.AccessLevel.NONE)
    @lombok.Setter(lombok.AccessLevel.NONE)
    private List<Bloco> blocos = new ArrayList<>();

    @Embeddable
    public static class Bloco {
        @Lob
        @Column(name = "dados", nullable = false, length = TAMANHO_BLOCO)
        private byte[] dados;

        protected Bloco() {}
        private Bloco(byte[] dados) { this.dados = dados; }
    }

    public boolean possuiConteudo() {
        return !blocos.isEmpty();
    }

    public void armazenar(byte[] png) {
        blocos.clear();
        for (int inicio = 0; inicio < png.length; inicio += TAMANHO_BLOCO) {
            blocos.add(new Bloco(Arrays.copyOfRange(png, inicio, Math.min(inicio + TAMANHO_BLOCO, png.length))));
        }
    }

    public byte[] lerConteudo() {
        if (blocos.size() == 1) return blocos.get(0).dados;
        byte[] png = new byte[blocos.stream().mapToInt(b -> b.dados.length).sum()];
        int posicao = 0;
        for (Bloco bloco : blocos) {
            System.arraycopy(bloco.dados, 0, png, posicao, bloco.dados.length);
            posicao += bloco.dados.length;
        }
        return png;
    }
}
