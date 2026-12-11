package org.example.p2_persistencia.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "libro")
@Getter
@Setter
@NoArgsConstructor
public class Libro {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String titulo;

	@Column(nullable = false, unique = true, length = 20)
	private String isbn;

	private LocalDate fechaPublicacion;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EstadoLibro estado = EstadoLibro.DISPONIBLE;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "categoria_id", nullable = false)
	private Categoria categoria;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "libro_autor",
			joinColumns = @JoinColumn(name = "libro_id"),
			inverseJoinColumns = @JoinColumn(name = "autor_id")
	)
	private Set<Autor> autores = new HashSet<>();
}
