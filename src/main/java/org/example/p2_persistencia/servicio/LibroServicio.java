package org.example.p2_persistencia.servicio;

import org.example.p2_persistencia.dto.LibroFormulario;
import org.example.p2_persistencia.dto.LibroListadoDto;
import org.example.p2_persistencia.excepcion.RecursoNoEncontradoException;
import org.example.p2_persistencia.modelo.Autor;
import org.example.p2_persistencia.modelo.Categoria;
import org.example.p2_persistencia.modelo.EstadoLibro;
import org.example.p2_persistencia.modelo.Libro;
import org.example.p2_persistencia.repositorio.AutorRepositorio;
import org.example.p2_persistencia.repositorio.CategoriaRepositorio;
import org.example.p2_persistencia.repositorio.LibroRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class LibroServicio {
	// [CHECKLIST DE DEPURACIÓN — Servicio] Comprobé que el estado se guarda y que las relaciones se cargan dentro del servicio.
	// Aquí dejo las operaciones y transacciones de libros, separadas de las rutas y las vistas.

	private final LibroRepositorio libroRepositorio;
	private final CategoriaRepositorio categoriaRepositorio;
	private final AutorRepositorio autorRepositorio;

	public LibroServicio(
			LibroRepositorio libroRepositorio,
			CategoriaRepositorio categoriaRepositorio,
			AutorRepositorio autorRepositorio) {
		this.libroRepositorio = libroRepositorio;
		this.categoriaRepositorio = categoriaRepositorio;
		this.autorRepositorio = autorRepositorio;
	}

	public Page<LibroListadoDto> buscarPaginado(String texto, Long categoriaId, Pageable pageable) {
		String textoLimpio = texto == null || texto.isBlank() ? null : texto.trim();
		return libroRepositorio.buscarConFiltros(textoLimpio, categoriaId, pageable);
	}

	public boolean existeIsbn(String isbn) {
		return isbn != null && !isbn.isBlank() && libroRepositorio.existsByIsbnIgnoreCase(isbn.trim());
	}

	public boolean existeIsbnEnOtroLibro(String isbn, Long id) {
		return isbn != null && !isbn.isBlank()
				&& libroRepositorio.existsByIsbnIgnoreCaseAndIdNot(isbn.trim(), id);
	}

	public LibroFormulario obtenerParaEditar(Long id) {
		Libro libro = buscarLibro(id);
		// Leo estas relaciones antes de terminar el servicio porque se cargan de forma LAZY.
		LibroFormulario formulario = new LibroFormulario();
		formulario.setTitulo(libro.getTitulo());
		formulario.setIsbn(libro.getIsbn());
		formulario.setFechaPublicacion(libro.getFechaPublicacion());
		formulario.setEstado(libro.getEstado());
		formulario.setCategoriaId(libro.getCategoria().getId());
		formulario.setAutorIds(libro.getAutores().stream().map(Autor::getId).toList());
		return formulario;
	}

	@Transactional
	public void crear(LibroFormulario formulario) {
		Libro libro = new Libro();
		aplicarFormulario(libro, formulario);
		libroRepositorio.save(libro);
	}

	@Transactional
	public void actualizar(Long id, LibroFormulario formulario) {
		Libro libro = buscarLibro(id);
		aplicarFormulario(libro, formulario);
	}

	@Transactional
	public void cambiarEstado(Long id) {
		Libro libro = buscarLibro(id);
		// El cambio se guarda al terminar la transacción.
		libro.setEstado(libro.getEstado() == EstadoLibro.DISPONIBLE
				? EstadoLibro.PRESTADO
				: EstadoLibro.DISPONIBLE);
	}

	@Transactional
	public void eliminar(Long id) {
		libroRepositorio.delete(buscarLibro(id));
	}

	private void aplicarFormulario(Libro libro, LibroFormulario formulario) {
		Categoria categoria = categoriaRepositorio.findById(formulario.getCategoriaId())
				.orElseThrow(() -> new RecursoNoEncontradoException("La categoría seleccionada ya no existe."));
		List<Long> idsAutores = formulario.getAutorIds() == null ? List.of() : formulario.getAutorIds();
		List<Autor> autores = autorRepositorio.findAllById(idsAutores);
		if (autores.size() != idsAutores.stream().distinct().count()) {
			throw new RecursoNoEncontradoException("Uno de los autores seleccionados ya no existe.");
		}

		libro.setTitulo(formulario.getTitulo().trim());
		libro.setIsbn(formulario.getIsbn().trim());
		libro.setFechaPublicacion(formulario.getFechaPublicacion());
		libro.setEstado(formulario.getEstado());
		libro.setCategoria(categoria);
		libro.getAutores().clear();
		libro.getAutores().addAll(new HashSet<>(autores));
	}

	private Libro buscarLibro(Long id) {
		return libroRepositorio.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el libro " + id + "."));
	}
}
