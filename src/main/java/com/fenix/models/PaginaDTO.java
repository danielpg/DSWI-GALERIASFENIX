package com.fenix.models;
import java.util.List;
import org.springframework.data.domain.Page;

public record PaginaDTO<T>(List<T> items, long total, int page, int pageSize) {
    public static <T> PaginaDTO<T> de(Page<T> datos) {
        return new PaginaDTO<>(datos.getContent(), datos.getTotalElements(), datos.getNumber()+1, datos.getSize());
    }
}
