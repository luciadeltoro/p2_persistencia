package org.example.p2_persistencia.dto;

import org.example.p2_persistencia.modelo.EstadoLibro;

import java.time.LocalDate;

public record LibroListadoDto(
		Long id,
		String titulo,
		String isbn,
		LocalDate fechaPublicacion,
		EstadoLibro estado,
		Long categoriaId,
		String categoriaNombre
) {
}
