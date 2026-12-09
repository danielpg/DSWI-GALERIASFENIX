package com.fenix.services;

import com.fenix.models.LibroDTO;

import java.util.List;

public interface ILibroService {
    List<LibroDTO> getAllLibros();

    LibroDTO saveLibro(LibroDTO libroDTO);

    LibroDTO getLibro(Long id);
}
