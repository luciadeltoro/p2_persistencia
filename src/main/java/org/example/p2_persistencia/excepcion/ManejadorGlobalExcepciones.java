package org.example.p2_persistencia.excepcion;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class ManejadorGlobalExcepciones {
	// Aquí reúno los errores para no tener que repetir su tratamiento en cada controlador.

	// [CHECKLIST DE DEPURACIÓN — Excepciones] Probé un ID que no existe y comprobé que muestra el error 404.
	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ModelAndView manejarNoEncontrado(RecursoNoEncontradoException ex) {
		ModelAndView vista = new ModelAndView("error/404");
		vista.setStatus(HttpStatus.NOT_FOUND);
		vista.addObject("mensaje", ex.getMessage());
		return vista;
	}

	// [CHECKLIST DE DEPURACIÓN — Excepciones] Probé borrar una categoría con libros y comprobé que muestra el error 409.
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ModelAndView manejarIntegridad(DataIntegrityViolationException ex) {
		ModelAndView vista = new ModelAndView("error/integridad");
		vista.setStatus(HttpStatus.CONFLICT);
		vista.addObject("mensaje",
				"No se puede completar la operación porque hay libros asociados o el dato ya existe.");
		return vista;
	}
}
