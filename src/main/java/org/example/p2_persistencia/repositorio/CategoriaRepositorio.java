package org.example.p2_persistencia.repositorio;

import org.example.p2_persistencia.dto.CategoriaListadoDto;
import org.example.p2_persistencia.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {

	List<Categoria> findAllByOrderByNombreAsc();

	boolean existsByNombreIgnoreCase(String nombre);

	@Query("""
			SELECT new org.example.p2_persistencia.dto.CategoriaListadoDto(
				c.id, c.nombre, c.descripcion, COUNT(l.id)
			)
			FROM Categoria c
			LEFT JOIN c.libros l
			GROUP BY c.id, c.nombre, c.descripcion
			ORDER BY c.nombre
			""")
	List<CategoriaListadoDto> listarConRecuento();
}
