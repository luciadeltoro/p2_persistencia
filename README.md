# Biblioteca - P2 Persistencia

Aplicación web sencilla para mantener un catálogo de libros. Está hecha con Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA y MySQL. No incluye inicio de sesión ni Spring Security.

## Modelo de datos

| Entidad | Campos principales | Relaciones |
|---|---|---|
| `Categoria` | nombre, descripción | Una categoría tiene muchos libros (`1:N`). |
| `Libro` | título, ISBN, fecha de publicación, estado | Pertenece a una categoría (`N:1`) y puede tener varios autores. |
| `Autor` | nombre, país | Puede participar en varios libros (`N:M` con `Libro`). |

La relación categoría-libro guarda su clave foránea en `libro.categoria_id`. La relación libro-autor usa la tabla `libro_autor`. El estado del libro se guarda como texto y puede ser `DISPONIBLE` o `PRESTADO`.

## Base de datos y ejecución

Requisitos: Java 21 y Maven (se incluye Maven Wrapper), además de un servidor MySQL.

Crea una base de datos vacía:

```sql
CREATE DATABASE biblioteca
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

En mi ordenador uso el puerto `3307`; el predeterminado de MySQL es `3306`. La aplicación se conecta a `localhost:3307`, con el usuario `root` y contraseña vacía. Si necesito cambiarlo, puedo definir estas variables antes de iniciar la aplicación:

```sh
export DB_URL='jdbc:mysql://localhost:3307/biblioteca'
export DB_USERNAME='tu_usuario'
export DB_PASSWORD='tu_contraseña'
```

En Windows PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3307/biblioteca"
$env:DB_USERNAME = "tu_usuario"
$env:DB_PASSWORD = "tu_contraseña"
```

No guardes contraseñas reales en el proyecto.

Desde esta carpeta inicia la aplicación:

```sh
./mvnw spring-boot:run
```

En Windows puedes usar `mvnw.cmd spring-boot:run`. Abre <http://localhost:8080>. `spring.jpa.hibernate.ddl-auto=update` crea o actualiza las tablas sin borrar los datos al reiniciar. `spring.jpa.show-sql=true` muestra las consultas SQL en la consola.

La primera vez, `DatosInicialesRunner` comprueba que las tablas de categorías, autores y libros estén vacías y carga cinco categorías (una sin libros), cinco autores y 24 libros. En reinicios posteriores no vuelve a insertar los datos.

## Rutas principales

| Ruta | Uso |
|---|---|
| `/libros` | Buscar por título y categoría, ordenar y navegar por páginas. |
| `/libros/nuevo` | Formulario de alta de libro. |
| `/libros/{id}/editar` | Editar un libro. |
| `/libros/{id}/cambiar-estado` | Acción POST para prestar o devolver un libro. |
| `/libros/{id}/eliminar` | Borrar un libro mediante POST. |
| `/categorias` | Listar y crear categorías; muestra cuántos libros tiene cada una. |
| `/categorias/{id}/eliminar` | Borrar categoría mediante POST; si tiene libros, responde con HTTP 409. |

Las búsquedas, enlaces de páginas y cabeceras ordenables mantienen los parámetros de filtro, tamaño y ordenación en la URL.

## Capas principales

- `modelo`: entidades JPA `Libro`, `Categoria`, `Autor` y el enum `EstadoLibro`.
- `dto`: formularios de entrada validados y proyección de salida del listado.
- `repositorio`: interfaces `JpaRepository`, una consulta JPQL paginada con `countQuery` y consultas derivadas para comprobar ISBN y nombres repetidos.
- `servicio`: operaciones de negocio y transacciones. El estado se cambia dentro de `@Transactional`; el servicio de autores carga las opciones del formulario.
- `controlador`: rutas MVC, validación con `BindingResult`, recarga de opciones del formulario y patrón POST/Redirect/GET.
- `excepcion`: `RecursoNoEncontradoException` y `@ControllerAdvice` para páginas HTTP 404 y 409.
- `config`: precarga inicial idempotente.
- `templates` y `static/css`: vistas Thymeleaf, fragmentos compartidos y estilos adaptables a móvil.

El listado obtiene una página de `LibroListadoDto` desde JPQL para incluir el nombre de la categoría sin cargar asociaciones LAZY desde Thymeleaf. Así se mantiene `spring.jpa.open-in-view=false` y se evita una consulta por libro.

## Comprobaciones manuales de entrega

He comprobado manualmente la aplicación con MySQL, desde el navegador y con la consola SQL:

- [x] Arranque con base de datos vacía: tablas creadas y precarga de 24 libros.
- [x] Reinicio: no aparecen duplicados y los cambios permanecen.
- [x] Cambiar página y ordenar por título, fecha o estado manteniendo los filtros.
- [x] Enviar el formulario con errores y comprobar que conserva los valores y vuelve a cargar categorías, autores y estados.
- [x] Crear y editar un libro; cambiar su estado; comprobar que los cambios persisten tras reiniciar.
- [x] Visitar `/libros/9999/editar` y confirmar HTTP 404 y la vista propia.
- [x] Borrar la categoría vacía y confirmar el borrado; intentar borrar una categoría con libros y confirmar HTTP 409.
- [x] Revisar el SQL del listado paginado y confirmar una consulta de datos con JOIN más una consulta COUNT, sin N+1.
- [x] Introducir `<script>alert(1)</script>` en un texto y confirmar que Thymeleaf lo muestra escapado como texto.

He anotado los resultados en los comentarios de las clases y en esta lista.
