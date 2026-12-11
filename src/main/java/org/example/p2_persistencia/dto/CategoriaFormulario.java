package org.example.p2_persistencia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoriaFormulario {

	@NotBlank(message = "Escribe el nombre de la categoría.")
	@Size(max = 60, message = "El nombre no puede superar los 60 caracteres.")
	private String nombre;

	@Size(max = 300, message = "La descripción no puede superar los 300 caracteres.")
	private String descripcion;
}
