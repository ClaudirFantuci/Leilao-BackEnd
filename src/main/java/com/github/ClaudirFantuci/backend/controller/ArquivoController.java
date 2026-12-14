package com.github.ClaudirFantuci.backend.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.prepost.PreAuthorize;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.service.ArquivoService;
import com.github.ClaudirFantuci.backend.dto.*;
@RestController @RequiredArgsConstructor
public class ArquivoController {
 private final ArquivoService service;
 public record ImagemUrl(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=2048) String url) {}
 @PostMapping("/leiloes/{id}/imagens/url")
 @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
 @ResponseStatus(HttpStatus.CREATED)
 public LeilaoResumo.Foto adicionarUrl(@PathVariable Long id, @jakarta.validation.Valid @RequestBody ImagemUrl dados) {
  return service.adicionarUrl(id, dados.url());
 }

 @GetMapping("/leiloes/{leilao}/imagens/{id}/arquivo") @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')") public ResponseEntity<Resource> privada(@PathVariable Long leilao,@PathVariable Long id){return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).header("Cache-Control","no-store").body(service.abrirPrivada(leilao,id));}
 @GetMapping("/arquivos/{id}") public ResponseEntity<Resource> arquivo(@PathVariable Long id){return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).header("Cache-Control","public, max-age=300").header("X-Content-Type-Options","nosniff").body(service.abrir(id));}
 @GetMapping("/leiloes/{id}/imagens") @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')") public Pagina<LeilaoResumo.Foto> listar(@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="12") int size){return service.listar(id,page,size);}
 @PostMapping(value="/leiloes/{id}/imagens",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')") @ResponseStatus(HttpStatus.CREATED) public LeilaoResumo.Foto enviar(@PathVariable Long id,@RequestPart MultipartFile arquivo) throws java.io.IOException{return service.enviar(id,arquivo);}
 @PutMapping(value="/leiloes/{leilao}/imagens/{id}/arquivo", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')")
 @ResponseStatus(HttpStatus.NO_CONTENT)
 public void restaurar(@PathVariable Long leilao, @PathVariable Long id, @RequestPart MultipartFile arquivo) {
  service.restaurar(leilao, id, arquivo);
 }

 @DeleteMapping("/leiloes/{leilao}/imagens/{id}") @PreAuthorize("hasAnyAuthority('ADMIN','VENDEDOR')") @ResponseStatus(HttpStatus.NO_CONTENT) public void remover(@PathVariable Long leilao,@PathVariable Long id){service.remover(leilao,id);}
}
