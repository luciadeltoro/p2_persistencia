package org.example.p2_persistencia.dto;

import org.example.p2_persistencia.modelo.EstadoLibro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class LibroFormulario {
	// Uso este DTO para recibir el formulario sin enlazarlo directamente a la entidad Libro.

	@NotBlank(message = "Escribe el título del libro.")
	@Size(max = 120, message = "El título no puede superar los 120 caracteres.")
	private String titulo;

	@NotBlank(message = "Escribe el ISBN.")
	@Size(max = 20, message = "El ISBN no puede superar los 20 caracteres.")
	private String isbn;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@PastOrPresent(message = "La fecha de publicación no puede ser futura.")
	private LocalDate fechaPublicacion;

	@NotNull(message = "Selecciona un estado.")
	private EstadoLibro estado = EstadoLibro.DISPONIBLE;

	@NotNull(message = "Selecciona una categoría.")
	private Long categoriaId;

	private List<Long> autorIds = new ArrayList<>();
}
