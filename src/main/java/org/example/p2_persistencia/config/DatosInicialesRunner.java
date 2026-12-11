package org.example.p2_persistencia.config;

import org.example.p2_persistencia.modelo.Autor;
import org.example.p2_persistencia.modelo.Categoria;
import org.example.p2_persistencia.modelo.EstadoLibro;
import org.example.p2_persistencia.modelo.Libro;
import org.example.p2_persistencia.repositorio.AutorRepositorio;
import org.example.p2_persistencia.repositorio.CategoriaRepositorio;
import org.example.p2_persistencia.repositorio.LibroRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class DatosInicialesRunner implements CommandLineRunner {

	private final CategoriaRepositorio categoriaRepositorio;
	private final AutorRepositorio autorRepositorio;
	private final LibroRepositorio libroRepositorio;

	public DatosInicialesRunner(
			CategoriaRepositorio categoriaRepositorio,
			AutorRepositorio autorRepositorio,
			LibroRepositorio libroRepositorio) {
		this.categoriaRepositorio = categoriaRepositorio;
		this.autorRepositorio = autorRepositorio;
		this.libroRepositorio = libroRepositorio;
	}

	@Override
	@Transactional
	public void run(String... args) {
		// Solo cargo los datos si las tres tablas están vacías, para no duplicarlos al reiniciar.
		if (categoriaRepositorio.count() > 0 || autorRepositorio.count() > 0 || libroRepositorio.count() > 0) {
			return;
		}

		Categoria fantasia = crearCategoria("Fantasía", "Relatos de mundos imaginarios.");
		Categoria ciencia = crearCategoria("Ciencia ficción", "Historias sobre ciencia y futuro.");
		Categoria misterio = crearCategoria("Misterio", "Investigaciones y enigmas.");
		Categoria historia = crearCategoria("Historia", "Novelas ambientadas en otras épocas.");
		crearCategoria("Sin clasificar", "Categoría vacía para probar el borrado.");

		Autor elena = crearAutor("Elena Mar", "España");
		Autor daniel = crearAutor("Daniel Robles", "México");
		Autor lucia = crearAutor("Lucía Campos", "Argentina");
		Autor mateo = crearAutor("Mateo Ríos", "Chile");
		Autor sara = crearAutor("Sara del Valle", "España");

		List<Libro> libros = List.of(
				crearLibro("El mapa de las luciérnagas", "9780000000001", LocalDate.of(2018, 4, 12), fantasia, elena),
				crearLibro("La torre de cristal verde", "9780000000002", LocalDate.of(2020, 6, 8), fantasia, daniel),
				crearLibro("Los guardianes del río", "9780000000003", LocalDate.of(2017, 9, 21), fantasia, lucia),
				crearLibro("Un invierno en Altaluna", "9780000000004", LocalDate.of(2022, 1, 15), fantasia, mateo),
				crearLibro("El jardín de los dragones", "9780000000005", LocalDate.of(2019, 11, 3), fantasia, sara),
				crearLibro("La ciudad bajo las nubes", "9780000000006", LocalDate.of(2021, 3, 27), fantasia, elena, daniel),
				crearLibro("Órbita de regreso", "9780000000007", LocalDate.of(2016, 2, 18), ciencia, daniel),
				crearLibro("La última estación lunar", "9780000000008", LocalDate.of(2019, 7, 5), ciencia, lucia),
				crearLibro("Mensajes desde Europa", "9780000000009", LocalDate.of(2023, 5, 14), ciencia, mateo),
				crearLibro("El archivo de Marte", "9780000000010", LocalDate.of(2015, 10, 30), ciencia, sara),
				crearLibro("Mañana de silicio", "9780000000011", LocalDate.of(2020, 8, 19), ciencia, elena),
				crearLibro("Navegantes del tiempo", "9780000000012", LocalDate.of(2024, 2, 2), ciencia, daniel, lucia),
				crearLibro("La llave del observatorio", "9780000000013", LocalDate.of(2014, 3, 11), misterio, lucia),
				crearLibro("Sombras en la estación", "9780000000014", LocalDate.of(2018, 12, 4), misterio, mateo),
				crearLibro("El cuaderno azul", "9780000000015", LocalDate.of(2021, 4, 26), misterio, sara),
				crearLibro("La última carta de invierno", "9780000000016", LocalDate.of(2017, 6, 17), misterio, elena),
				crearLibro("Un caso en Puerto Claro", "9780000000017", LocalDate.of(2022, 9, 9), misterio, daniel),
				crearLibro("El reloj detenido", "9780000000018", LocalDate.of(2016, 1, 23), misterio, lucia, mateo),
				crearLibro("Cartas desde el faro", "9780000000019", LocalDate.of(2013, 5, 6), historia, mateo),
				crearLibro("La casa de los mapas", "9780000000020", LocalDate.of(2019, 2, 14), historia, sara),
				crearLibro("El tren de la frontera", "9780000000021", LocalDate.of(2012, 8, 28), historia, elena),
				crearLibro("Invierno en la capital", "9780000000022", LocalDate.of(2020, 10, 10), historia, daniel),
				crearLibro("La imprenta del puerto", "9780000000023", LocalDate.of(2015, 4, 1), historia, lucia),
				crearLibro("Cuaderno de los días largos", "9780000000024", LocalDate.of(2023, 11, 12), historia, mateo, sara)
		);
		libroRepositorio.saveAll(libros);
	}

	private Categoria crearCategoria(String nombre, String descripcion) {
		Categoria categoria = new Categoria();
		categoria.setNombre(nombre);
		categoria.setDescripcion(descripcion);
		return categoriaRepositorio.save(categoria);
	}

	private Autor crearAutor(String nombre, String pais) {
		Autor autor = new Autor();
		autor.setNombre(nombre);
		autor.setPais(pais);
		return autorRepositorio.save(autor);
	}

	private Libro crearLibro(String titulo, String isbn, LocalDate fecha, Categoria categoria, Autor... autores) {
		Libro libro = new Libro();
		libro.setTitulo(titulo);
		libro.setIsbn(isbn);
		libro.setFechaPublicacion(fecha);
		libro.setEstado(EstadoLibro.DISPONIBLE);
		libro.setCategoria(categoria);
		for (Autor autor : autores) {
			libro.getAutores().add(autor);
			autor.getLibros().add(libro);
		}
		return libro;
	}
}
