package org.example.p2_persistencia.repositorio;

import org.example.p2_persistencia.dto.LibroListadoDto;
import org.example.p2_persistencia.modelo.Libro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LibroRepositorio extends JpaRepository<Libro, Long> {

	// [CHECKLIST DE DEPURACIÓN — Repositorio] Comprobé que el listado usa JOIN y COUNT, sin consultar cada libro por separado.
	// Para comprobar ISBN uso consultas derivadas y para buscar libros uso JPQL con paginación.
	boolean existsByIsbnIgnoreCase(String isbn);

	boolean existsByIsbnIgnoreCaseAndIdNot(String isbn, Long id);

	// Proyecto los datos de la categoría junto al libro para no consultarlos uno por uno en la vista.
	@Query(
			value = """
					SELECT new org.example.p2_persistencia.dto.LibroListadoDto(
						l.id, l.titulo, l.isbn, l.fechaPublicacion, l.estado, c.id, c.nombre
					)
					FROM Libro l JOIN l.categoria c
					WHERE (:texto IS NULL OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', :texto, '%')))
					  AND (:categoriaId IS NULL OR c.id = :categoriaId)
					""",
			countQuery = """
					SELECT COUNT(l)
					FROM Libro l
					WHERE (:texto IS NULL OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', :texto, '%')))
					  AND (:categoriaId IS NULL OR l.categoria.id = :categoriaId)
					"""
	)
	Page<LibroListadoDto> buscarConFiltros(
			@Param("texto") String texto,
			@Param("categoriaId") Long categoriaId,
			Pageable pageable);
}
