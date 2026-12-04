# Gestor de Biblioteca — Desarrollo de Interfaces (2.º DAM)

Aplicación de escritorio desarrollada en **Java 21** y **JavaFX (OpenJFX)** bajo el patrón arquitectónico **Modelo-Vista-Controlador (MVC)** para gestionar el catálogo de una biblioteca en memoria.

Permite buscar y filtrar libros en tiempo real por título, autor, género y estado de disponibilidad, consultar su ficha detallada, gestionar préstamos y devoluciones, dar de alta nuevos ejemplares mediante un diálogo modal con validación, consultar estadísticas del catálogo y eliminar libros.

---

## Ejecución del proyecto

El proyecto está configurado con **Maven** y vistas construidas íntegramente por código Java (sin FXML ni hojas de estilo CSS).

Para compilar y ejecutar desde terminal o desde NetBeans:

```bash
mvn clean javafx:run
```

---

## Capturas de pantalla

### 1. Ventana principal con filtros aplicados

![Ventana principal con filtros aplicados](capturas/filtros_aplicados.png)

![Ventana principal con filtros aplicados 2](capturas/filtros_aplicados2.png)

![Ventana principal con filtros aplicados 3](capturas/filtros_aplicados3.png)

### 2. Menú contextual abierto sobre un libro prestado

![Menú contextual sobre libro prestado](capturas/menu_contextual_prestado.png)

### 3. Diálogo modal de nuevo libro con aviso de validación

![Diálogo nuevo libro con aviso](capturas/dialogo_nuevo_libro_aviso.png)

---

## Arquitectura MVC

La aplicación separa estrictamente la lógica de datos, la presentación visual y la gestión de eventos en tres paquetes independientes:

| Capa | Paquete y clases | Responsabilidad (qué hace) | Restricciones (qué no hace) |
| :--- | :--- | :--- | :--- |
| **Arranque** | `com.aula.biblioteca`<br>`BibliotecaApp` | Instancia el modelo, la vista principal y el controlador principal, los conecta y configura la ventana (`Stage`). | No contiene lógica de negocio ni construye controles de interfaz. |
| **Modelo** | `com.aula.biblioteca.modelo`<br>`Libro`, `Biblioteca` | Representa los datos del catálogo en memoria (`ObservableList<Libro>`) y encapsula sus reglas de negocio (`prestar()`, `devolver()`, `agregar()`, `existe()`, `eliminar()`, `generos()`). | No importa ninguna clase de `javafx.scene`; desconoce ventanas, botones o etiquetas. |
| **Vista** | `com.aula.biblioteca.vista`<br>`VistaPrincipal`, `VistaNuevoLibro` | Construye y organiza los contenedores y controles por código (`BorderPane`, `GridPane`, `VBox`, `HBox`, `ListView`, `MenuBar`, etc.) y expone getters y métodos de actualización (`mostrarFicha()`, `mostrarMensaje()`, `mostrarContador()`). | No registra manejadores de eventos ni listeners, ni accede directamente al modelo. |
| **Controlador** | `com.aula.biblioteca.controlador`<br>`ControladorPrincipal`, `ControladorNuevoLibro` | Registra todos los eventos, listeners y enlaces (`bind`) de las vistas, valida entradas, invoca operaciones en el modelo y actualiza la vista. | No instancia ni posiciona controles gráficos. |

### ¿Qué clases cambiarían si mañana los libros se guardaran en un fichero o base de datos?

Gracias al desacoplamiento del patrón **MVC**:
* **Cambiarían únicamente la capa Modelo (y el punto de inicialización):** Se añadiría una clase de persistencia en `com.aula.biblioteca.modelo` (por ejemplo, `RepositorioBiblioteca` o métodos de carga/guardado en `Biblioteca`) encargada de leer y escribir los libros en disco (JSON, CSV, XML o binario) o en base de datos, y se invocaría desde `BibliotecaApp` al arrancar y al confirmar el cierre.
* **No cambiarían las Vistas ni los Controladores:** `VistaPrincipal`, `VistaNuevoLibro`, `ControladorPrincipal` y `ControladorNuevoLibro` seguirían trabajando contra `Biblioteca` y su `ObservableList<Libro>` sin modificar ni una sola línea de interfaz o manejo de eventos.

---

## Eventos y cambios de estado (E1–E7)

En JavaFX diferenciamos entre **eventos discretos de acción** (atendidos con `EventHandler` mediante `setOnAction` o `setOnCloseRequest`, como pulsar un menú, un botón o cerrar la ventana) y **cambios continuos de estado** (atendidos con `ChangeListener` mediante `addListener` o enlaces reactivos `bind` sobre propiedades observables como `textProperty()`, `valueProperty()`, `selectedToggleProperty()` o `selectedItemProperty()`, que reaccionan automáticamente cada vez que cambia el valor).

| Req. | Control de la vista | Evento o propiedad (`EventHandler` / `ChangeListener` / `Binding`) | Método del controlador | Qué se actualiza en la vista |
| :--- | :--- | :--- | :--- | :--- |
| **E1** | `txtBusqueda` (`TextField`) | Cambio de estado (`addListener` en `textProperty()`) | `ControladorPrincipal.actualizarLista()` | Actualiza el predicado de `FilteredList` en tiempo real y refresca `lblContador` («Mostrando X de Y libros»). |
| **E2** | `cmbGenero` (`ComboBox`) y `grupoDisponibilidad` (`ToggleGroup`) | Cambio de estado (`addListener` en `valueProperty()` y `selectedToggleProperty()`) | `ControladorPrincipal.actualizarLista()` | Combina búsqueda, género y disponibilidad en `FilteredList` y actualiza `lblContador`. |
| **E3** | `listaLibros` (`ListView<Libro>`) | Cambio de estado (`addListener` y `disableProperty().bind(...)` en `selectedItemProperty()`) | `ControladorPrincipal.actualizarSeleccion(libro)` | Muestra los datos y el estado con color en la ficha lateral (`mostrarFicha`), habilita/deshabilita `Prestar` y `Devolver`, y enlaza automáticamente `Eliminar`. |
| **E4** | `miPrestar` y `miDevolver` (`MenuItem`) | Evento de acción (`setOnAction`) | `ControladorPrincipal.prestarSeleccionado()` / `devolverSeleccionado()` | Refresca el `ListView` (`refresh()`), reaplica filtros (`actualizarLista()`), actualiza la ficha y opciones del menú, y muestra el resultado en `lblEstado`. |
| **E5** | `miEliminar` (`MenuItem` en `ContextMenu`) | Evento de acción (`setOnAction`) | `ControladorPrincipal.eliminarSeleccionado()` | Muestra un `Alert` de confirmación; si se acepta, elimina el libro, actualiza géneros y lista, e informa en `lblEstado`. |
| **E6** | `miNuevoLibro` (`MenuItem`, `Ctrl+N`) y `btnGuardar` / `btnCancelar` (`Button`) | Evento de acción (`setOnAction`) | `ControladorPrincipal.abrirNuevoLibro()` y `ControladorNuevoLibro.guardar()` / `cancelar()` | Abre el diálogo modal; valida campos y muestra `Alert` de aviso si hay error, o añade el libro, recarga géneros, selecciona el nuevo libro y actualiza `lblEstado`. |
| **E7** | `miSalir` (`MenuItem`, `Ctrl+Q`) y `stage` (botón cerrar `X`) | Evento de acción (`setOnAction`) y evento de ventana (`setOnCloseRequest`) | `ControladorPrincipal.confirmarSalida()` y `manejarCierreVentana()` | Muestra un `Alert` de confirmación advirtiendo que los datos no se guardan; si el usuario cancela, mantiene la ventana abierta. |

---

## Usabilidad (U1–U4)

### Distribución de acciones (U1–U3)

* **Estándar de menú principal (U1):** La barra `MenuBar` coloca **Archivo** en primer lugar y **Ayuda** al final. Las opciones que requieren abrir un diálogo llevan puntos suspensivos (`Nuevo libro…`, `Estadísticas…`), `Salir` está precedido por un `SeparatorMenuItem`, los atajos `Ctrl+N` y `Ctrl+Q` están registrados con `KeyCombination.SHORTCUT_DOWN` y son visibles en el menú, y las acciones del menú **Libro** (`Prestar` y `Devolver`) permanecen visibles pero deshabilitadas cuando no proceden según el estado del libro seleccionado.
* **Menú contextual (U2):** El `ContextMenu` está asociado directamente al `ListView<Libro>` con la acción destructiva `Eliminar`, que permanece deshabilitada mediante *binding* cuando no hay ningún libro seleccionado.
* **Principio de acción única y guiado al usuario (U3):** Cada acción reside en un único lugar sin duplicidades (gestión general y estadísticas en *Archivo*, información en *Ayuda*, operaciones de circulación en *Libro*, y borrado aislado en el menú contextual). Además, la zona de *Ficha* incluye una nota permanente indicando al usuario dónde encontrar *Prestar*, *Devolver* y *Eliminar*.

### Catálogo de mensajes de la aplicación (U4)

Todos los mensajes se comunican mediante la interfaz gráfica (nunca por consola), indicando qué ha ocurrido o qué debe corregir el usuario en lenguaje claro:

| Situación | Texto exacto | Dónde aparece |
| :--- | :--- | :--- |
| Arranque inicial de la aplicación | `Listo` | Barra de estado inferior (`Label`) |
| Contador de resultados filtrados | `Mostrando X de Y libros` | Etiqueta inferior bajo la lista (`Label`) |
| Lista sin coincidencias con los filtros | `No hay libros que cumplan los filtros` | Placeholder central del `ListView` |
| Ficha sin libro seleccionado | `Selecciona un libro` | Panel derecho de ficha (`Label`) |
| Préstamo realizado con éxito | `Libro prestado: «<Título>».` | Barra de estado inferior (`Label`) |
| Devolución realizada con éxito | `Libro devuelto: «<Título>».` | Barra de estado inferior (`Label`) |
| Alta de nuevo libro completada | `Libro añadido: «<Título>».` | Barra de estado inferior (`Label`) |
| Eliminación de libro completada | `Libro eliminado: «<Título>».` | Barra de estado inferior (`Label`) |
| Consulta de estadísticas (*Archivo → Estadísticas…*) | Título: `Estadísticas del catálogo`<br>Cabecera: `Resumen de la biblioteca`<br>Contenido: Total de libros, disponibles, prestados y desglose por género | Diálogo modal `Alert` (`INFORMATION`) |
| Confirmación al eliminar un libro | Título: `Eliminar libro`<br>Cabecera: `¿Eliminar «<Título>»?`<br>Contenido: `Esta acción quitará el libro del catálogo de la biblioteca.` | Diálogo modal `Alert` (`CONFIRMATION`) |
| Confirmación al salir de la aplicación | Título: `Salir de la aplicación`<br>Cabecera: `¿Seguro que quieres salir?`<br>Contenido: `Los cambios realizados solo están en memoria y se perderán al cerrar.` | Diálogo modal `Alert` (`CONFIRMATION`) |
| Información de la aplicación (*Ayuda → Acerca de*) | Título: `Acerca de Biblioteca`<br>Cabecera: `Gestor de Biblioteca — 2.º DAM`<br>Contenido: `Aplicación de gestión de catálogo en JavaFX desarrollada con arquitectura Modelo-Vista-Controlador.` | Diálogo modal `Alert` (`INFORMATION`) |
| Error de validación: título vacío | Título: `Guardar nuevo libro`<br>Cabecera: `No se puede guardar el libro`<br>Contenido: `Falta el título. Escríbelo para poder guardar.` | Diálogo modal `Alert` (`WARNING`) |
| Error de validación: autor vacío | Título: `Guardar nuevo libro`<br>Cabecera: `No se puede guardar el libro`<br>Contenido: `Falta el autor. Escríbelo para poder guardar.` | Diálogo modal `Alert` (`WARNING`) |
| Error de validación: año no numérico | Título: `Guardar nuevo libro`<br>Cabecera: `No se puede guardar el libro`<br>Contenido: `El año no es válido. Escribe un número entero igual o anterior a <AñoActual>.` | Diálogo modal `Alert` (`WARNING`) |
| Error de validación: año fuera de rango | Título: `Guardar nuevo libro`<br>Cabecera: `No se puede guardar el libro`<br>Contenido: `El año debe estar entre 1 y <AñoActual>. Corrígelo para continuar.` | Diálogo modal `Alert` (`WARNING`) |
| Error de validación: páginas no numéricas | Título: `Guardar nuevo libro`<br>Cabecera: `No se puede guardar el libro`<br>Contenido: `El número de páginas no es válido. Escribe un número entero mayor que cero.` | Diálogo modal `Alert` (`WARNING`) |
| Error de validación: páginas menores que 1 | Título: `Guardar nuevo libro`<br>Cabecera: `No se puede guardar el libro`<br>Contenido: `El número de páginas debe ser mayor que cero. Corrígelo para continuar.` | Diálogo modal `Alert` (`WARNING`) |
| Error de validación: género vacío | Título: `Guardar nuevo libro`<br>Cabecera: `No se puede guardar el libro`<br>Contenido: `Falta el género. Selecciona uno de la lista o escríbelo para poder guardar.` | Diálogo modal `Alert` (`WARNING`) |
| Error de validación: libro duplicado | Título: `Guardar nuevo libro`<br>Cabecera: `No se puede guardar el libro`<br>Contenido: `Ya existe un libro con ese título y autor en el catálogo. Modifica los datos o cancela.` | Diálogo modal `Alert` (`WARNING`) |

---

## Plan y resultados de pruebas

| N.º | Req. | Acción | Resultado esperado | Resultado obtenido | Incidencia |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | E1 | Escribir «orwell» en el cuadro de búsqueda | La lista muestra únicamente *1984 — George Orwell (1949)* y el contador indica «Mostrando 1 de 12 libros». | Funciona según lo esperado. | Ninguna |
| 2 | E2 | Seleccionar género «teatro» y marcar el filtro «Prestados» | La lista muestra únicamente *Don Juan Tenorio — José Zorrilla (1844)* y el contador indica «Mostrando 1 de 12 libros». | Funciona según lo esperado. | Ninguna |
| 3 | E3 | Seleccionar un libro prestado en la lista y desplegar el menú *Libro* | La ficha muestra el estado «Prestado» en rojo; *Prestar* aparece deshabilitado y *Devolver* habilitado. | Funciona según lo esperado. | Ninguna |
| 4 | E4 | Pulsar *Libro → Prestar* sobre un libro disponible con el filtro «Disponibles» activo | El libro pasa a estado «Prestado», desaparece de la lista filtrada y la barra de estado muestra `Libro prestado: «<Título>».`. | Funciona según lo esperado. | Ninguna |
| 5 | E5 | Hacer clic derecho sobre un libro, pulsar *Eliminar* y aceptar en el diálogo de confirmación | Se muestra el diálogo `CONFIRMATION`; al aceptar, el libro se elimina de la lista, se actualiza el contador y aparece el mensaje en la barra de estado. | Funciona según lo esperado. | Ninguna |
| 6 | E6 *(Error 1)* | Abrir *Nuevo libro…* (`Ctrl+N`), escribir título, dejar el autor vacío y pulsar *Guardar* | Se muestra un `Alert` (`WARNING`) indicando `Falta el autor. Escríbelo para poder guardar.` y el diálogo modal sigue abierto. | Funciona según lo esperado. | Ninguna |
| 7 | E6 *(Error 2)* | En *Nuevo libro…*, introducir título y autor de un libro ya existente (*El Quijote* / *Miguel de Cervantes*) y guardar | Se muestra un `Alert` (`WARNING`) advirtiendo que ya existe un libro con ese título y autor, sin cerrar el diálogo. | Funciona según lo esperado. | Ninguna |
| 8 | E6 *(Error 3)* | En *Nuevo libro…*, introducir un año superior al actual (ej. `2030`) o dejar el género vacío y guardar | Se muestra un `Alert` (`WARNING`) explicando el error y manteniendo los datos introducidos en el formulario. | Funciona según lo esperado. | Ninguna |
| 9 | E6 | Completar todos los campos válidos con un género nuevo («ensayo») y pulsar *Guardar* (`Enter`) | El diálogo se cierra, el libro se añade y queda seleccionado en la lista, «ensayo» se incorpora al desplegable de géneros y la barra de estado confirma el alta. | Funciona según lo esperado. | Ninguna |
| 10 | E7 | Pulsar *Archivo → Salir* (`Ctrl+Q`) o el botón cerrar `X` de la ventana y pulsar *Cancelar* | Se muestra el `Alert` advirtiendo que los datos no se guardan; al cancelar, la aplicación permanece abierta sin perder datos. | Funciona según lo esperado. | Ninguna |

---

## Mejoras implementadas

Además de los requisitos obligatorios de la práctica, se han incorporado las siguientes ampliaciones funcionales y de arquitectura:

* **Acciones reactivas mediante *binding*:** La disponibilidad de la opción `Eliminar` del menú contextual (`miEliminar`) está enlazada directamente a `listaLibros.getSelectionModel().selectedItemProperty().isNull()` mediante `disableProperty().bind(...)` en `ControladorPrincipal`, eliminando la gestión imperativa manual al cambiar la selección.
* **Resumen estadístico del catálogo (`Archivo → Estadísticas…`):** Opción integrada en el menú *Archivo* que calcula dinámicamente y muestra en un diálogo `Alert` (`INFORMATION`) el número total de ejemplares registrados, el recuento de libros disponibles y prestados, y el desglose detallado de ejemplares agrupados por cada género literario presente en la biblioteca.