package com.github.ClaudirFantuci.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;
import java.util.Map;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:atividades;MODE=MySQL;DB_CLOSE_DELAY=-1", "spring.datasource.driver-class-name=org.h2.Driver", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.config.import=optional:classpath:application-secrets.properties", "jwt.secret=chaveexclusivadetestecommaisde32bytes00000000", "jwt.expiration=300000", "leilao.upload-dir=${java.io.tmpdir}/leilao-test-uploads"})
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class AtividadesTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockBean JavaMailSender mail;
    @Autowired com.github.ClaudirFantuci.backend.repository.LanceRepository lances;
    @Autowired com.github.ClaudirFantuci.backend.repository.LeilaoRepository leiloes;
    @Autowired com.github.ClaudirFantuci.backend.repository.PessoaRepository pessoas;
    @Autowired com.github.ClaudirFantuci.backend.config.DadosDemonstracao demo;

    String login(String email) throws Exception {
        var r=mvc.perform(post("/autenticacao/login").contentType("application/json").content(json.writeValueAsString(Map.of("email",email,"senha","Carros#2026"))))
            .andExpect(status().isOk()).andReturn().getResponse();
        return "Bearer "+json.readTree(r.getContentAsString()).get("token").asText();
    }
    JsonNode ler(String url,String token) throws Exception {
        var req=get(url);if(token!=null)req.header("Authorization",token);
        return json.readTree(mvc.perform(req).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    @Test
    void catalogoCrudPermissoesUploadEFeedback() throws Exception {
        var primeira=ler("/leiloes?size=5",null);
        assertThat(primeira.get("content").size()).isEqualTo(5);
        assertThat(primeira.get("totalElements").asInt()).isEqualTo(18);
        var segunda=ler("/leiloes?size=5&page=1",null);
        assertThat(segunda.get("content").get(0).get("id")).isNotEqualTo(primeira.get("content").get(0).get("id"));
        assertThat(ler("/leiloes?termo=Corolla",null).get("totalElements").asInt()).isEqualTo(1);
        var encerrados=ler("/leiloes?anteriores=true",null);
        assertThat(encerrados.get("totalElements").asInt()).isEqualTo(4);
        mvc.perform(get("/leiloes/999999")).andExpect(status().isNotFound()).andExpect(jsonPath("$.codigo").value(404));
        mvc.perform(get("/leiloes?size=101")).andExpect(status().isUnprocessableEntity());
        mvc.perform(get("/leiloes?sort=senha,asc")).andExpect(status().isUnprocessableEntity());
        mvc.perform(get("/pessoas")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.mensagem").exists());

        String admin=login("admin@leilao.local"),vendedor=login("vendedor@leilao.local"),comprador=login("comprador@leilao.local");
        mvc.perform(get("/pessoas").header("Authorization",comprador)).andExpect(status().isForbidden()).andExpect(jsonPath("$.codigo").value(403));
        mvc.perform(post("/painel/categorias").header("Authorization",vendedor).contentType("application/json").content("{\"nome\":\"Inválida\"}")).andExpect(status().isForbidden());
        var catResp=mvc.perform(post("/painel/categorias").header("Authorization",admin).contentType("application/json").content("{\"nome\":\"Categoria de teste\"}")).andExpect(status().isCreated()).andReturn().getResponse();
        long cat=json.readTree(catResp.getContentAsString()).get("id").asLong();
        mvc.perform(post("/pessoas").header("Authorization",admin).contentType("application/json").content("{\"nome\":\"Teste\",\"email\":\"invalido\",\"senha\":\"Carros#2026\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos[0].campo").value("email")).andExpect(jsonPath("$.campos[0].codigo").value("Email"));
        mvc.perform(post("/pessoas").header("Authorization",admin).contentType("application/json").content("{\"nome\":\"Teste\",\"email\":\"admin@leilao.local\",\"senha\":\"Carros#2026\"}"))
            .andExpect(status().isUnprocessableEntity());
        var dados=Map.of("titulo","Carro para teste","descricao","Descrição do carro","categoria",Map.of("id",cat),"status","ABERTO","dataHoraInicio","2020-01-01T00:00:00","dataHoraFim","2090-01-01T00:00:00","lanceMinimo",20000,"valorIncremento",500);
        String corpo=json.writeValueAsString(dados);
        mvc.perform(post("/painel/leiloes").header("Authorization",comprador).contentType("application/json").content(corpo)).andExpect(status().isForbidden());
        var criado=mvc.perform(post("/painel/leiloes").header("Authorization",vendedor).contentType("application/json").content(corpo)).andExpect(status().isCreated()).andReturn().getResponse();
        long id=json.readTree(criado.getContentAsString()).get("id").asLong();
        var detalhe=ler("/leiloes/"+id,null);
        assertThat(detalhe.get("publicador").has("email")).isFalse();
        assertThat(detalhe.get("precoAtual").asInt()).isEqualTo(20000);
        mvc.perform(delete("/painel/categorias/"+cat).header("Authorization",admin)).andExpect(status().isUnprocessableEntity());
        var falsa=new MockMultipartFile("arquivo","carro.png","image/png","<script>alert(1)</script>".getBytes());
        mvc.perform(multipart("/leiloes/"+id+"/imagens").file(falsa).header("Authorization",vendedor)).andExpect(status().isUnprocessableEntity());
        var bytes=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(8,8,BufferedImage.TYPE_INT_RGB),"png",bytes);
        var foto=new MockMultipartFile("arquivo","../carro.png","image/png",bytes.toByteArray());
        mvc.perform(multipart("/leiloes/"+id+"/imagens").file(foto).header("Authorization",comprador)).andExpect(status().isForbidden());
        var enviada=mvc.perform(multipart("/leiloes/"+id+"/imagens").file(foto).header("Authorization",vendedor)).andExpect(status().isCreated()).andReturn().getResponse();
        long imagem=json.readTree(enviada.getContentAsString()).get("id").asLong();
        mvc.perform(get("/arquivos/"+imagem)).andExpect(status().isOk()).andExpect(content().contentType("image/png"));
        mvc.perform(delete("/leiloes/"+id+"/imagens/"+imagem).header("Authorization",vendedor)).andExpect(status().isNoContent());
        mvc.perform(get("/arquivos/"+imagem)).andExpect(status().isNotFound());
        mvc.perform(post("/feedbacks").header("Authorization",comprador).contentType("application/json").content(json.writeValueAsString(Map.of("leilaoId",id,"nota",5,"comentario","Teste")))).andExpect(status().isUnprocessableEntity());
        long fechado=encerrados.get("content").get(0).get("id").asLong();
        mvc.perform(post("/feedbacks").header("Authorization",comprador).contentType("application/json").content(json.writeValueAsString(Map.of("leilaoId",fechado,"nota",5,"comentario","Duplicado")))).andExpect(status().isUnprocessableEntity());
        mvc.perform(post("/feedbacks").header("Authorization",admin).contentType("application/json").content(json.writeValueAsString(Map.of("leilaoId",fechado,"nota",5,"comentario","Não participei")))).andExpect(status().isUnprocessableEntity());
        mvc.perform(delete("/painel/leiloes/"+id).header("Authorization",admin)).andExpect(status().isNoContent());
        mvc.perform(delete("/painel/categorias/"+cat).header("Authorization",admin)).andExpect(status().isNoContent());
        String marina=login("marina@leilao.local");
        var participacao=new com.github.ClaudirFantuci.backend.model.Lance();participacao.setLeilao(leiloes.findById(fechado).orElseThrow());participacao.setPessoa(pessoas.findByEmail("marina@leilao.local").orElseThrow());participacao.setValorLance(java.math.BigDecimal.valueOf(150000));participacao.setDataHora(java.time.LocalDateTime.now().minusDays(10));lances.saveAndFlush(participacao);
        String avaliacao=json.writeValueAsString(Map.of("leilaoId",fechado,"nota",4,"comentario","Bom atendimento"));
        var feedback=mvc.perform(post("/feedbacks").header("Authorization",marina).contentType("application/json").content(avaliacao)).andExpect(status().isCreated()).andReturn().getResponse();
        long feedbackId=json.readTree(feedback.getContentAsString()).get("id").asLong();
        mvc.perform(put("/feedbacks/"+feedbackId).header("Authorization",comprador).contentType("application/json").content(avaliacao)).andExpect(status().isForbidden());
        mvc.perform(put("/feedbacks/"+feedbackId).header("Authorization",marina).contentType("application/json").content(avaliacao)).andExpect(status().isOk());
        mvc.perform(delete("/feedbacks/"+feedbackId).header("Authorization",marina)).andExpect(status().isNoContent());
        long marinaId=ler("/conta",marina).get("id").asLong();
        for(boolean ativo:new boolean[]{false,true})mvc.perform(put("/pessoas/"+marinaId).header("Authorization",admin).contentType("application/json").content(json.writeValueAsString(Map.of("nome","Marina","email","marina@leilao.local","ativo",ativo)))).andExpect(status().isOk());
        mvc.perform(get("/conta").header("Authorization",marina)).andExpect(status().isUnauthorized());
        assertThat(login("marina@leilao.local")).startsWith("Bearer ");
        long quantidade=leiloes.count();demo.run();assertThat(leiloes.count()).isEqualTo(quantidade);
        long compradorId=ler("/conta",comprador).get("id").asLong();
        var perfil=ler("/perfis",admin).get("content");long adminPerfil=0;
        for(var p:perfil)if(p.get("tipo").asText().equals("ADMIN"))adminPerfil=p.get("id").asLong();
        mvc.perform(post("/pessoas/"+compradorId+"/perfis/"+adminPerfil).header("Authorization",comprador)).andExpect(status().isForbidden());
        mvc.perform(post("/perfis").header("Authorization",admin).contentType("application/json").content("{\"tipo\":\"ADMIN\"}")).andExpect(status().isUnprocessableEntity());
        long adminId=ler("/conta",admin).get("id").asLong();
        mvc.perform(post("/pessoas/"+adminId+"/perfis/"+adminPerfil).header("Authorization",admin)).andExpect(status().isUnprocessableEntity());
        mvc.perform(delete("/pessoas/"+adminId+"/perfis/"+adminPerfil).header("Authorization",admin)).andExpect(status().isUnprocessableEntity());
        mvc.perform(post("/autenticacao/sair").header("Authorization",comprador)).andExpect(status().isNoContent());
        mvc.perform(get("/conta").header("Authorization",comprador)).andExpect(status().isUnauthorized());
    }
}
