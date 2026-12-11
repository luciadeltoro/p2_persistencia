package org.example.p2_persistencia.servicio;

import org.example.p2_persistencia.modelo.Autor;
import org.example.p2_persistencia.repositorio.AutorRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AutorServicio {

	private final AutorRepositorio autorRepositorio;

	public AutorServicio(AutorRepositorio autorRepositorio) {
		this.autorRepositorio = autorRepositorio;
	}

	public List<Autor> listar() {
		return autorRepositorio.findAllByOrderByNombreAsc();
	}
}
