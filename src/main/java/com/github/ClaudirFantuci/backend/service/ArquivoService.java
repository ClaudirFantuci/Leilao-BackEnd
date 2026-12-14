package com.github.ClaudirFantuci.backend.service;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.*;
import org.springframework.security.access.AccessDeniedException;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.*;
import com.github.ClaudirFantuci.backend.repository.*;
import com.github.ClaudirFantuci.backend.dto.*;
import com.github.ClaudirFantuci.backend.exception.*;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;
@Service @RequiredArgsConstructor @Transactional
public class ArquivoService {
 private final ImagemRepository imagens;private final LeilaoRepository leiloes;private final AuthPessoaProvider auth;
 @Value("${leilao.upload-dir:uploads}") private String diretorio;
 private Path raiz(){return Path.of(diretorio).toAbsolutePath().normalize();}
 private Leilao dono(Long id){var l=leiloes.bloquear(id).orElseThrow(()->new NotFoundException("Leilão não encontrado"));var p=auth.getUsuarioAutenticado();if(p.getAuthorities().stream().noneMatch(a->a.getAuthority().equals("ADMIN"))&&!p.getId().equals(l.getPublicador().getId()))throw new AccessDeniedException("Acesso negado");return l;}
 public Pagina<LeilaoResumo.Foto> listar(Long leilao,int page,int size){dono(leilao);return Pagina.of(imagens.findAll((r,q,c)->c.equal(r.get("leilao").get("id"),leilao),Paginacao.criar(page,size,"id,asc",Set.of("id"))).map(i->new LeilaoResumo.Foto(i.getId(),i.getUrlExterna()==null?"/arquivos/"+i.getId():i.getUrlExterna())));}
 public LeilaoResumo.Foto enviar(Long id,MultipartFile arquivo) throws IOException {
  var l=dono(id);
  if(imagens.count((r,q,c)->c.equal(r.get("leilao").get("id"),id))>=12)throw new BusinessException("Limite de 12 imagens por leilão");
  var imagem = new Imagem();
  imagem.setLeilao(l);
  imagem.setNomeImagem(UUID.randomUUID() + ".png");
  imagem.setDataHoraCadastro(java.time.LocalDateTime.now());
  processar(imagem, arquivo);
  imagens.saveAndFlush(imagem);
  return new LeilaoResumo.Foto(imagem.getId(), "/arquivos/" + imagem.getId());
 }
 public void restaurar(Long leilao, Long id, MultipartFile arquivo) {
  var imagem = buscarDoLeilao(leilao, id);
  if (imagem.getUrlExterna() != null || imagem.possuiConteudo() || arquivoAntigo(imagem) != null)
   throw new BusinessException("Apenas arquivos ausentes podem ser restaurados");
  processar(imagem, arquivo);
 }

 private void processar(Imagem imagem, MultipartFile arquivo) {
  if(arquivo.isEmpty()||arquivo.getSize()>5*1024*1024||!Set.of("image/jpeg","image/png").contains(Objects.toString(arquivo.getContentType(),"")))throw new BusinessException("Envie uma imagem JPEG ou PNG de até 5 MB");
  try (var origem = arquivo.getInputStream();
       var input = ImageIO.createImageInputStream(origem)) {
   var readers = ImageIO.getImageReaders(input);
   if (!readers.hasNext()) throw new BusinessException("Arquivo de imagem inválido");
   var reader = readers.next();
   try {
    reader.setInput(input);
    String formato = reader.getFormatName();
    if (!formato.equalsIgnoreCase("PNG") && !formato.equalsIgnoreCase("JPEG"))
     throw new BusinessException("Formato de imagem não permitido");
    if ((long) reader.getWidth(0) * reader.getHeight(0) > 20_000_000)
     throw new BusinessException("A imagem excede 20 megapixels");
    var png = new ByteArrayOutputStream();
    if (!ImageIO.write(reader.read(0), "png", png)) throw new IOException("PNG indisponível");
    imagem.armazenar(png.toByteArray());
   } finally {
    reader.dispose();
   }
  } catch (BusinessException e) {
   throw e;
  } catch (IOException | RuntimeException e) {
   throw new BusinessException("Não foi possível processar a imagem");
  }
 }
 public LeilaoResumo.Foto adicionarUrl(Long id, String endereco) {
  var leilao = dono(id);
  if (imagens.count((r,q,c)->c.equal(r.get("leilao").get("id"),id)) >= 12) throw new BusinessException("Limite de 12 imagens por leilão");
  String url = endereco.trim();
  try {
   var uri = java.net.URI.create(url);
   String host = uri.getHost();
   String path = Objects.toString(uri.getPath(), "").toLowerCase(Locale.ROOT);
   if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null || !host.contains(".")
       || host.equalsIgnoreCase("localhost") || host.toLowerCase(Locale.ROOT).endsWith(".localhost")
       || host.toLowerCase(Locale.ROOT).endsWith(".local") || host.contains(":") || host.matches("[0-9.]+")
       || uri.getUserInfo() != null || uri.getFragment() != null || (uri.getPort() != -1 && uri.getPort() != 443)
       || !(path.endsWith(".png") || path.endsWith(".jpg") || path.endsWith(".jpeg") || path.endsWith(".webp"))) {
    throw new IllegalArgumentException();
   }
  } catch (IllegalArgumentException e) { throw new BusinessException("Informe uma URL pública HTTPS de imagem PNG, JPG ou WebP"); }
  // Apenas armazena o endereço. O servidor nunca baixa URLs fornecidas por usuários.
  var imagem = new Imagem();
  imagem.setLeilao(leilao);
  imagem.setNomeImagem("Imagem por URL");
  imagem.setUrlExterna(url);
  imagem.setDataHoraCadastro(java.time.LocalDateTime.now());
  imagens.saveAndFlush(imagem);
  return new LeilaoResumo.Foto(imagem.getId(), url);
 }
 private Imagem buscar(Long id) {
  return imagens.findById(id).orElseThrow(() -> new NotFoundException("Imagem não encontrada"));
 }

 private Imagem buscarDoLeilao(Long leilao, Long id) {
  dono(leilao);
  var imagem = buscar(id);
  if (!imagem.getLeilao().getId().equals(leilao)) throw new NotFoundException("Imagem não encontrada");
  return imagem;
 }

 private Path arquivoAntigo(Imagem imagem) {
  if (imagem.getUrlExterna() != null || !imagem.getNomeImagem().matches("[a-f0-9-]{36}\\.png")) return null;
  Path arquivo = raiz().resolve(imagem.getNomeImagem());
  return Files.isRegularFile(arquivo, LinkOption.NOFOLLOW_LINKS) ? arquivo : null;
 }

 public void remover(Long leilao, Long id) {
  var imagem = buscarDoLeilao(leilao, id);
  var antigo = arquivoAntigo(imagem);
  imagens.delete(imagem);
  if (antigo != null) {
   TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
    @Override public void afterCommit() {
     try { Files.deleteIfExists(antigo); }
     catch (IOException e) { org.slf4j.LoggerFactory.getLogger(ArquivoService.class).warn("Falha ao excluir PNG antigo {}", id); }
    }
   });
  }
 }

 private Resource conteudo(Imagem imagem) {
  if (imagem.possuiConteudo()) return new ByteArrayResource(imagem.lerConteudo());
  var antigo = arquivoAntigo(imagem);
  if (antigo == null) throw new NotFoundException("Imagem não encontrada");
  return new FileSystemResource(antigo);
 }

 public Resource abrirPrivada(Long leilao, Long id) {
  return conteudo(buscarDoLeilao(leilao, id));
 }

 @Transactional(readOnly = true)
 public Resource abrir(Long id) {
  var imagem = buscar(id);
  var status = imagem.getLeilao().getStatus().name();
  if (!Set.of("ABERTO", "ENCERRADO").contains(status)) throw new NotFoundException("Imagem não disponível");
  return conteudo(imagem);
 }
}
