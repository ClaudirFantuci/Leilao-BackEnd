package com.github.ClaudirFantuci.backend.service;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.github.ClaudirFantuci.backend.model.Perfil;
import com.github.ClaudirFantuci.backend.enums.TipoPerfil;
import com.github.ClaudirFantuci.backend.repository.*;
import com.github.ClaudirFantuci.backend.dto.Pagina;
import com.github.ClaudirFantuci.backend.exception.*;
@Service @Transactional @RequiredArgsConstructor
public class AdministracaoPerfilService {
 private final PerfilRepository perfis;private final PessoaPerfilRepository vinculos;
 public Pagina<Perfil> listar(String termo,int page,int size,String sort){return Pagina.of(perfis.findAll((r,q,c)->c.like(c.lower(r.get("tipo").as(String.class)),"%"+termo.toLowerCase(java.util.Locale.ROOT)+"%"),Paginacao.criar(page,size,sort,Set.of("id","tipo"))));}
 public Perfil salvar(Long id,TipoPerfil tipo){var p=id==null?new Perfil():perfis.findById(id).orElseThrow(()->new NotFoundException("Perfil não encontrado"));
 if(id!=null&&vinculos.existsByPerfilId(id)&&tipo!=p.getTipo())throw new BusinessException("Perfil em uso não pode ser alterado");
 perfis.findByTipo(tipo).filter(o->!o.getId().equals(id)).ifPresent(o->{throw new BusinessException("Perfil já existe");});p.setTipo(tipo);return perfis.save(p);}
 public void excluir(Long id){if(vinculos.existsByPerfilId(id))throw new BusinessException("Perfil vinculado a pessoas");perfis.delete(perfis.findById(id).orElseThrow(()->new NotFoundException("Perfil não encontrado")));}
}
