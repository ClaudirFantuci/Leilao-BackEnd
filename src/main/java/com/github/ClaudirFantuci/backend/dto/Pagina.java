package com.github.ClaudirFantuci.backend.dto;
import java.util.List;
import org.springframework.data.domain.Page;
public record Pagina<T>(List<T> content, int number, int size, long totalElements, int totalPages) {
 public static <T> Pagina<T> of(Page<T> page) { return new Pagina<>(page.getContent(),page.getNumber(),page.getSize(),page.getTotalElements(),page.getTotalPages()); }
 public <R> Pagina<R> map(java.util.function.Function<T,R> converter) {
  return new Pagina<>(content.stream().map(converter).toList(), number, size, totalElements, totalPages);
 }
}
