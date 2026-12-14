package com.github.ClaudirFantuci.backend.controller;
import java.util.Set;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.dto.Pagina;
import com.github.ClaudirFantuci.backend.model.Categoria;
import com.github.ClaudirFantuci.backend.repository.CategoriaRepository;
import com.github.ClaudirFantuci.backend.service.*;
@RestController @RequestMapping("/painel/categorias") @RequiredArgsConstructor @PreAuthorize("hasAuthority('ADMIN')")
public class PainelCategoriaController {
 private final CategoriaService service;private final CategoriaRepository repository;
 public record Dados(@NotBlank @Size(max=255) String nome,@Size(max=255) String observacao) {Categoria entidade(){var c=new Categoria();c.setNome(nome.trim());c.setObservacao(observacao);return c;}}
 public record Resposta(Long id, String nome, String observacao) {
  static Resposta de(Categoria p) {return new Resposta(p.getId(), p.getNome(), p.getObservacao());}
 }
 @GetMapping public Pagina<Resposta> listar(@RequestParam(defaultValue="") String termo,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="12") int size,@RequestParam(defaultValue="nome,asc") String sort){return Pagina.of(repository.findAll((r,q,c)->c.like(c.lower(r.get("nome")),"%"+termo.toLowerCase(java.util.Locale.ROOT)+"%"),Paginacao.criar(page,size,sort,Set.of("id","nome")))).map(Resposta::de);}
 @PostMapping @ResponseStatus(org.springframework.http.HttpStatus.CREATED) public Resposta criar(@Valid @RequestBody Dados dados){return Resposta.de(service.inserir(dados.entidade()) );}
 @PutMapping("/{id}") public Resposta editar(@PathVariable Long id,@Valid @RequestBody Dados dados){return Resposta.de(service.alterar(id,dados.entidade()) );}
 @DeleteMapping("/{id}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id){service.remover(id);}
}
