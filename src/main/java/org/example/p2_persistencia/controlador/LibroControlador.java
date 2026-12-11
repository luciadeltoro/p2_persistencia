package org.example.p2_persistencia.controlador;

import org.example.p2_persistencia.dto.LibroFormulario;
import org.example.p2_persistencia.dto.LibroListadoDto;
import org.example.p2_persistencia.modelo.EstadoLibro;
import org.example.p2_persistencia.servicio.AutorServicio;
import org.example.p2_persistencia.servicio.CategoriaServicio;
import org.example.p2_persistencia.servicio.LibroServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LibroControlador {
	// [CHECKLIST DE DEPURACIÓN — Controlador] Probé el formulario con errores y comprobé que mantiene las opciones y redirige al guardar.
	// Aquí preparo los datos de las vistas; las operaciones y reglas las dejo en los servicios.

	private final LibroServicio libroServicio;
	private final CategoriaServicio categoriaServicio;
	private final AutorServicio autorServicio;

	public LibroControlador(
			LibroServicio libroServicio,
			CategoriaServicio categoriaServicio,
			AutorServicio autorServicio) {
		this.libroServicio = libroServicio;
		this.categoriaServicio = categoriaServicio;
		this.autorServicio = autorServicio;
	}

	@GetMapping("/")
	public String inicio() {
		return "redirect:/libros";
	}

	@GetMapping("/libros")
	public String listar(
			@RequestParam(required = false) String texto,
			@RequestParam(required = false) Long categoriaId,
			@RequestParam(defaultValue = "false") boolean creado,
			@RequestParam(defaultValue = "false") boolean actualizado,
			@RequestParam(defaultValue = "false") boolean eliminado,
			@RequestParam(defaultValue = "false") boolean estadoCambiado,
			@PageableDefault(size = 8, sort = "titulo", direction = Sort.Direction.ASC) Pageable pageable,
			Model model) {

		String textoLimpio = texto == null || texto.isBlank() ? null : texto.trim();
		Page<LibroListadoDto> pagina = libroServicio.buscarPaginado(textoLimpio, categoriaId, pageable);
		Sort.Order orden = pageable.getSort().stream().findFirst().orElse(Sort.Order.asc("titulo"));

		model.addAttribute("pagina", pagina);
		model.addAttribute("categorias", categoriaServicio.listarParaSelector());
		model.addAttribute("texto", textoLimpio);
		model.addAttribute("categoriaId", categoriaId);
		model.addAttribute("sortProp", orden.getProperty());
		model.addAttribute("sortDir", orden.getDirection().name().toLowerCase());
		model.addAttribute("sortParam", orden.getProperty() + "," + orden.getDirection().name().toLowerCase());
		if (creado) {
			model.addAttribute("mensajeExito", "Libro registrado correctamente.");
		} else if (actualizado) {
			model.addAttribute("mensajeExito", "Cambios guardados correctamente.");
		} else if (eliminado) {
			model.addAttribute("mensajeExito", "Libro eliminado correctamente.");
		} else if (estadoCambiado) {
			model.addAttribute("mensajeExito", "Estado del libro actualizado.");
		}
		return "libros/lista";
	}

	@GetMapping("/libros/nuevo")
	public String nuevo(Model model) {
		model.addAttribute("libroFormulario", new LibroFormulario());
		cargarOpciones(model, false, null);
		return "libros/formulario";
	}

	@PostMapping("/libros")
	public String crear(
			@Valid @ModelAttribute("libroFormulario") LibroFormulario formulario,
			BindingResult resultado,
			Model model) {
		if (!resultado.hasFieldErrors("isbn") && libroServicio.existeIsbn(formulario.getIsbn())) {
			resultado.rejectValue("isbn", "duplicado", "Ese ISBN ya está registrado.");
		}
		if (resultado.hasErrors()) {
			cargarOpciones(model, false, null);
			return "libros/formulario";
		}
		libroServicio.crear(formulario);
		return "redirect:/libros?creado=true";
	}

	@GetMapping("/libros/{id}/editar")
	public String editar(@PathVariable Long id, Model model) {
		model.addAttribute("libroFormulario", libroServicio.obtenerParaEditar(id));
		cargarOpciones(model, true, id);
		return "libros/formulario";
	}

	@PostMapping("/libros/{id}/editar")
	public String actualizar(
			@PathVariable Long id,
			@Valid @ModelAttribute("libroFormulario") LibroFormulario formulario,
			BindingResult resultado,
			Model model) {
		if (!resultado.hasFieldErrors("isbn") && libroServicio.existeIsbnEnOtroLibro(formulario.getIsbn(), id)) {
			resultado.rejectValue("isbn", "duplicado", "Ese ISBN ya pertenece a otro libro.");
		}
		if (resultado.hasErrors()) {
			cargarOpciones(model, true, id);
			return "libros/formulario";
		}
		libroServicio.actualizar(id, formulario);
		return "redirect:/libros?actualizado=true";
	}

	@PostMapping("/libros/{id}/cambiar-estado")
	public String cambiarEstado(@PathVariable Long id) {
		libroServicio.cambiarEstado(id);
		return "redirect:/libros?estadoCambiado=true";
	}

	@PostMapping("/libros/{id}/eliminar")
	public String eliminar(@PathVariable Long id) {
		libroServicio.eliminar(id);
		return "redirect:/libros?eliminado=true";
	}

	private void cargarOpciones(Model model, boolean modoEdicion, Long libroId) {
		// Vuelvo a cargar estas opciones si hay errores para que los selectores no queden vacíos.
		model.addAttribute("categorias", categoriaServicio.listarParaSelector());
		model.addAttribute("autores", autorServicio.listar());
		model.addAttribute("estados", EstadoLibro.values());
		model.addAttribute("modoEdicion", modoEdicion);
		model.addAttribute("libroId", libroId);
	}
}
