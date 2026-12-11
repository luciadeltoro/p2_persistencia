package org.example.p2_persistencia.controlador;

import org.example.p2_persistencia.dto.CategoriaFormulario;
import org.example.p2_persistencia.servicio.CategoriaServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/categorias")
public class CategoriaControlador {

	private final CategoriaServicio categoriaServicio;

	public CategoriaControlador(CategoriaServicio categoriaServicio) {
		this.categoriaServicio = categoriaServicio;
	}

	@GetMapping
	public String listar(
			@RequestParam(defaultValue = "false") boolean creada,
			@RequestParam(defaultValue = "false") boolean eliminada,
			Model model) {
		model.addAttribute("categorias", categoriaServicio.listarConRecuento());
		model.addAttribute("categoriaFormulario", new CategoriaFormulario());
		if (creada) {
			model.addAttribute("mensajeExito", "Categoría creada correctamente.");
		} else if (eliminada) {
			model.addAttribute("mensajeExito", "Categoría eliminada correctamente.");
		}
		return "categorias/lista";
	}

	@PostMapping
	public String crear(
			@Valid @ModelAttribute("categoriaFormulario") CategoriaFormulario formulario,
			BindingResult resultado,
			Model model) {
		if (!resultado.hasFieldErrors("nombre") && categoriaServicio.existePorNombre(formulario.getNombre())) {
			resultado.rejectValue("nombre", "duplicado", "Ya existe una categoría con ese nombre.");
		}
		if (resultado.hasErrors()) {
			model.addAttribute("categorias", categoriaServicio.listarConRecuento());
			return "categorias/lista";
		}
		categoriaServicio.crear(formulario);
		return "redirect:/categorias?creada=true";
	}

	@PostMapping("/{id}/eliminar")
	public String eliminar(@PathVariable Long id) {
		categoriaServicio.eliminar(id);
		return "redirect:/categorias?eliminada=true";
	}
}
