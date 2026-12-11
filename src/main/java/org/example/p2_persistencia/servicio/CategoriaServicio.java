package org.example.p2_persistencia.servicio;

import org.example.p2_persistencia.dto.CategoriaFormulario;
import org.example.p2_persistencia.dto.CategoriaListadoDto;
import org.example.p2_persistencia.excepcion.RecursoNoEncontradoException;
import org.example.p2_persistencia.modelo.Categoria;
import org.example.p2_persistencia.repositorio.CategoriaRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoriaServicio {

	private final CategoriaRepositorio categoriaRepositorio;

	public CategoriaServicio(CategoriaRepositorio categoriaRepositorio) {
		this.categoriaRepositorio = categoriaRepositorio;
	}

	public List<Categoria> listarParaSelector() {
		return categoriaRepositorio.findAllByOrderByNombreAsc();
	}

	public List<CategoriaListadoDto> listarConRecuento() {
		return categoriaRepositorio.listarConRecuento();
	}

	public boolean existePorNombre(String nombre) {
		return nombre != null && !nombre.isBlank()
				&& categoriaRepositorio.existsByNombreIgnoreCase(nombre.trim());
	}

	@Transactional
	public void crear(CategoriaFormulario formulario) {
		Categoria categoria = new Categoria();
		categoria.setNombre(formulario.getNombre().trim());
		categoria.setDescripcion(formulario.getDescripcion() == null || formulario.getDescripcion().isBlank()
				? null : formulario.getDescripcion().trim());
		categoriaRepositorio.save(categoria);
	}

	@Transactional
	public void eliminar(Long id) {
		Categoria categoria = categoriaRepositorio.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la categoría " + id + "."));
		categoriaRepositorio.delete(categoria);
		categoriaRepositorio.flush();
	}
}
