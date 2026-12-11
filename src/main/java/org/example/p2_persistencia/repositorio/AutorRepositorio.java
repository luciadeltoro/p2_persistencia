package org.example.p2_persistencia.repositorio;

import org.example.p2_persistencia.modelo.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AutorRepositorio extends JpaRepository<Autor, Long> {

	List<Autor> findAllByOrderByNombreAsc();
}
