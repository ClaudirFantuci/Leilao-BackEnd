package com.github.ClaudirFantuci.backend.service;
import java.util.Set;
import org.springframework.data.domain.*;
import com.github.ClaudirFantuci.backend.exception.BusinessException;
public final class Paginacao {
 private Paginacao() {}
 public static Pageable criar(int page,int size,String sort,Set<String> campos) {
  if(page<0 || size<1 || size>100) throw new BusinessException("Informe page >= 0 e size entre 1 e 100");
  String[] partes=sort.split(",",-1);
  if(partes.length>2 || !campos.contains(partes[0]) || (partes.length==2 && !Set.of("asc","desc").contains(partes[1]))) throw new BusinessException("Ordenação inválida");
  Sort ordem=Sort.by(partes.length==2 && partes[1].equals("desc")?Sort.Direction.DESC:Sort.Direction.ASC,partes[0]);
  if(!partes[0].equals("id")) ordem=ordem.and(Sort.by("id"));
  return PageRequest.of(page,size,ordem);
 }
}
