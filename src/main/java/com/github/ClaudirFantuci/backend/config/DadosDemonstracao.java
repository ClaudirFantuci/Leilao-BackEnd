package com.github.ClaudirFantuci.backend.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.repository.*;
import com.github.ClaudirFantuci.backend.model.*;
import com.github.ClaudirFantuci.backend.enums.*;

/** Dados fictícios, habilitados exclusivamente com o perfil local demo. */
@Component
@Profile("demo")
@Order(10)
@RequiredArgsConstructor
public class DadosDemonstracao implements CommandLineRunner {
    private final PessoaRepository pessoas;
    private final PerfilRepository perfis;
    private final CategoriaRepository categorias;
    private final LeilaoRepository leiloes;
    private final LanceRepository lances;
    private final FeedbackRepository feedbacks;
    private final PasswordEncoder encoder;

    private Pessoa conta(String nome, String email, TipoPerfil tipo) {
        var existente = pessoas.findByEmail(email);
        if (existente.isPresent()) return existente.get();
        var p = new Pessoa();
        p.setNome(nome);
        p.setEmail(email);
        p.setSenha(encoder.encode("Carros#2026"));
        p.setAtivo(true);
        var vinculo = new PessoaPerfil();
        vinculo.setPerfil(perfis.findByTipo(tipo).orElseThrow());
        p.setPessoaPerfil(new ArrayList<>(List.of(vinculo)));
        return pessoas.saveAndFlush(p);
    }

    private void atribuirComprador(Pessoa pessoa) {
        var perfil=perfis.findByTipo(TipoPerfil.COMPRADOR).orElseThrow();
        if(pessoa.getPessoaPerfil()!=null && pessoa.getPessoaPerfil().stream().anyMatch(v->v.getPerfil().getTipo()==TipoPerfil.COMPRADOR))return;
        var vinculo=new PessoaPerfil();vinculo.setPessoa(pessoa);vinculo.setPerfil(perfil);
        if(pessoa.getPessoaPerfil()==null)pessoa.setPessoaPerfil(new ArrayList<>());
        pessoa.getPessoaPerfil().add(vinculo);pessoas.saveAndFlush(pessoa);
    }

    @Override
    @Transactional
    public void run(String... args) {
        var admin = conta("Administrador de demonstração", "admin@leilao.local", TipoPerfil.ADMIN);
        var vendedor = conta("Garagem Horizonte · Demonstração", "vendedor@leilao.local", TipoPerfil.VENDEDOR);
        var comprador = conta("Comprador de demonstração", "comprador@leilao.local", TipoPerfil.COMPRADOR);
        var outro = conta("Marina · Demonstração", "marina@leilao.local", TipoPerfil.COMPRADOR);
        // Migra a conta local de teste criada por versões anteriores, sem alterar credenciais.
        pessoas.findByEmail("teste@leilao.local").ifPresent(this::atribuirComprador);
        var tipos = new ArrayList<Categoria>();
        for (String nome : List.of("Sedãs", "SUVs", "Hatches", "Picapes", "Esportivos", "Clássicos")) {
            var encontrados = categorias.findAll((r,q,c) -> c.equal(r.get("nome"),nome));
            if (!encontrados.isEmpty()) { tipos.add(encontrados.get(0)); continue; }
            var categoria = new Categoria();
            categoria.setNome(nome);
            categoria.setObservacao("Categoria de veículos");
            categoria.setCriador(admin);
            tipos.add(categorias.save(categoria));
        }
        String[] carros = {"Toyota Corolla XEi 2022", "Jeep Compass Longitude 2021", "Volkswagen Polo TSI 2023", "Toyota Hilux SRV 2020", "Ford Mustang GT 2018", "Volkswagen Fusca 1974", "Honda Civic EXL 2020", "Hyundai Creta Limited 2022", "Chevrolet Onix LTZ 2023", "Fiat Toro Freedom 2021", "BMW 320i Sport 2019", "Chevrolet Opala 1988", "Nissan Sentra Advance 2023", "Volkswagen T-Cross 2022", "Hyundai HB20 Comfort 2021", "Ford Ranger XLS 2020", "Audi A3 Sedan 2018", "Chevrolet Chevette 1985", "Honda City EX 2022", "Renault Duster 2020", "Fiat Argo Drive 2022", "Chevrolet S10 LT 2019", "Mercedes-Benz C180 2017", "Ford Maverick 1976"};
        var agora = LocalDateTime.now();
        for (int n = 0; n < carros.length; n++) {
            String titulo = carros[n];
            // Reexecutar o perfil não duplica ou modifica anúncios já cadastrados.
            if (leiloes.count((r,q,c) -> c.and(c.equal(r.get("titulo"),titulo),c.equal(r.get("publicador").get("id"),vendedor.getId()))) > 0) continue;
            var l = new Leilao();
            l.setTitulo(titulo);
            l.setDescricao("Veículo de demonstração · " + (24000+n*3100) + " km · Documentação para consulta");
            l.setDescricaoDetalhada("Anúncio fictício para testar o sistema. Valores, quilometragem e condições são ilustrativos. Confira as informações do veículo e o regulamento antes de participar de um leilão real.");
            l.setObservacao("DADOS FICTÍCIOS — AMBIENTE DE DEMONSTRAÇÃO");
            l.setCategoria(tipos.get(n%tipos.size()));
            l.setPublicador(vendedor);
            l.setLanceMinimo(BigDecimal.valueOf(35000+n*4200));
            l.setValorIncremento(BigDecimal.valueOf(500));
            l.setStatus(n>=18 && n<22?StatusLeilao.ENCERRADO:n>=22?StatusLeilao.EM_ANALISE:StatusLeilao.ABERTO);
            l.setDataHoraInicio(agora.minusDays(8));
            l.setDataHoraFim(n>=18 && n<22?agora.minusDays(n-17):agora.plusDays(2+n));
            leiloes.saveAndFlush(l);
            if (n%3==0 || l.getStatus()==StatusLeilao.ENCERRADO) {
                var lance = new Lance();
                lance.setLeilao(l);
                lance.setPessoa(comprador);
                lance.setDataHora(l.getDataHoraInicio().plusHours(2));
                lance.setValorLance(l.getLanceMinimo().add(l.getValorIncremento()));
                lances.save(lance);
            }
            if (l.getStatus()==StatusLeilao.ENCERRADO) {
                var f = new Feedback();
                f.setAutor(comprador);
                f.setDestinatario(vendedor);
                f.setLeilao(l);
                f.setComentario("Avaliação fictícia: informações claras e atendimento atencioso.");
                f.setNota(n%2==0?5:4);
                f.setDataHora(l.getDataHoraFim().plusHours(1));
                feedbacks.save(f);
            }
        }
    }
}
