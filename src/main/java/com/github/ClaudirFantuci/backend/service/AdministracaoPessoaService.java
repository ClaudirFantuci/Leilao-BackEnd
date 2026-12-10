package com.github.ClaudirFantuci.backend.service;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.AccessDeniedException;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.*;
import com.github.ClaudirFantuci.backend.repository.*;
import com.github.ClaudirFantuci.backend.dto.*;
import com.github.ClaudirFantuci.backend.security.AuthPessoaProvider;
import com.github.ClaudirFantuci.backend.exception.*;
@Service @RequiredArgsConstructor @Transactional
public class AdministracaoPessoaService {
 private final PessoaRepository pessoas;
 private final PerfilRepository perfis;
 private final PessoaPerfilRepository vinculos;
 private final PasswordEncoder encoder;
 private final AuthPessoaProvider auth;
 public boolean admin() {return auth.getUsuarioAutenticado().getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ADMIN"));}
 private Pessoa pessoa(Long id) {return pessoas.findById(id).orElseThrow(()->new NotFoundException("Pessoa não encontrada"));}
 private void autorizar(Long id) {if(!admin()&&!auth.getUsuarioAutenticado().getId().equals(id))throw new AccessDeniedException("Acesso negado");}
 public PessoaResposta buscar(Long id) {autorizar(id);return PessoaResposta.of(pessoa(id));}
 public Pagina<PessoaResposta> listar(String termo,int page,int size,String sort) {return Pagina.of(pessoas.findAll((r,q,c)->c.or(c.like(c.lower(r.get("nome")),"%"+termo.toLowerCase(Locale.ROOT)+"%"),c.like(c.lower(r.get("email")),"%"+termo.toLowerCase(Locale.ROOT)+"%")),Paginacao.criar(page,size,sort,Set.of("id","nome","email"))).map(PessoaResposta::of));}
 public PessoaResposta salvar(Long id,PessoaDados dados) {
  if(id!=null)autorizar(id);
  var p=id==null?new Pessoa():pessoa(id);
  var email=dados.email().trim().toLowerCase(Locale.ROOT);
  pessoas.findByEmail(email).filter(outro->!outro.getId().equals(id)).ifPresent(outro->{throw new BusinessException("E-mail já cadastrado");});
  if(id==null){String senha=dados.senha();if(senha==null||!senha.matches("(?s)(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,72}")||senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw new BusinessException("Senha precisa de 8 a 72 bytes, maiúscula, minúscula, número e símbolo");p.setSenha(encoder.encode(senha));p.setAtivo(true);}
  if(id!=null&&!email.equals(p.getEmail()))p.setVersaoSessao(p.getVersaoSessao()==null?1:p.getVersaoSessao()+1);
  p.setNome(dados.nome().trim());p.setEmail(email);
  if(admin()&&dados.ativo()!=null){if(id!=null&&id.equals(auth.getUsuarioAutenticado().getId())&&!dados.ativo())throw new BusinessException("Não desative sua própria conta");if(!java.util.Objects.equals(p.getAtivo(),dados.ativo()))p.setVersaoSessao(p.getVersaoSessao()==null?1:p.getVersaoSessao()+1);p.setAtivo(dados.ativo());}
  return PessoaResposta.of(pessoas.saveAndFlush(p));
 }
 public void excluir(Long id) {
  var p=pessoa(id);if(id.equals(auth.getUsuarioAutenticado().getId()))throw new BusinessException("Não exclua sua própria conta");
  if(!p.getLeiloes().isEmpty()||!p.getLances().isEmpty()||!p.getCategorias().isEmpty()||!p.getFeedbacks().isEmpty()||!p.getFeedbacksRecebidos().isEmpty())throw new BusinessException("Pessoa possui registros vinculados; desative a conta");
  pessoas.delete(p);
 }
 public PessoaResposta adicionarPerfil(Long id,Long perfilId) {
  var p=pessoa(id);var perfil=perfis.findById(perfilId).orElseThrow(()->new NotFoundException("Perfil não encontrado"));
  if(p.getPessoaPerfil()==null)p.setPessoaPerfil(new ArrayList<>());
  if(p.getPessoaPerfil().stream().anyMatch(v->v.getPerfil().getId().equals(perfilId)))throw new BusinessException("Perfil já vinculado");
  var v=new PessoaPerfil();v.setPessoa(p);v.setPerfil(perfil);p.getPessoaPerfil().add(v);pessoas.saveAndFlush(p);return PessoaResposta.of(p);
 }
 public PessoaResposta removerPerfil(Long id,Long perfilId) {
  var p=pessoa(id);var v=p.getPessoaPerfil().stream().filter(x->x.getPerfil().getId().equals(perfilId)).findFirst().orElseThrow(()->new NotFoundException("Vínculo não encontrado"));
  if(id.equals(auth.getUsuarioAutenticado().getId())&&v.getPerfil().getTipo().name().equals("ADMIN"))throw new BusinessException("Não remova seu próprio perfil ADMIN");
  p.getPessoaPerfil().remove(v);pessoas.saveAndFlush(p);return PessoaResposta.of(p);
 }
}
