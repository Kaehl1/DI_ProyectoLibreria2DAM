package com.aula.biblioteca.controlador;

import com.aula.biblioteca.modelo.Biblioteca;
import com.aula.biblioteca.modelo.Libro;
import com.aula.biblioteca.vista.VistaNuevoLibro;
import com.aula.biblioteca.vista.VistaPrincipal;
import java.util.Optional;
import java.util.Set;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/**
 * Controlador principal de la aplicación. Gestiona los filtros, la selección de libros,
 * el alta mediante diálogo modal y las acciones del menú principal y contextual.
 */
public class ControladorPrincipal {

    private final Biblioteca modelo;
    private final VistaPrincipal vista;
    private final Stage stage;
    private final FilteredList<Libro> filtrados;

    /**
     * Construye el controlador principal, conecta la lista filtrada con el modelo
     * y registra los manejadores de eventos de la interfaz.
     *
     * @param modelo catálogo de la biblioteca con los datos en memoria
     * @param vista vista principal de la aplicación
     * @param stage escenario principal de JavaFX
     */
    public ControladorPrincipal(Biblioteca modelo, VistaPrincipal vista, Stage stage) {
        this.modelo = modelo;
        this.vista = vista;
        this.stage = stage;

        this.filtrados = new FilteredList<>(modelo.getLibros());
        this.vista.getListaLibros().setItems(filtrados);
        this.vista.actualizarGeneros(modelo.generos());

        registrarEventosFiltros();
        registrarEventosAcciones();
        actualizarLista();
    }

    /**
     * Registra los listeners de cambio de estado en los controles de filtrado.
     */
    private void registrarEventosFiltros() {
        vista.getTxtBusqueda().textProperty().addListener((obs, anterior, nuevo) -> actualizarLista());
        vista.getCmbGenero().valueProperty().addListener((obs, anterior, nuevo) -> actualizarLista());
        vista.getGrupoDisponibilidad().selectedToggleProperty().addListener((obs, anterior, nuevo) -> actualizarLista());
    }

    /**
     * Registra los manejadores de eventos, enlaces de propiedades y el cierre de ventana.
     */
    private void registrarEventosAcciones() {
        vista.getListaLibros().getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> actualizarSeleccion(seleccionado));

        vista.getMiEliminar().disableProperty().bind(
                vista.getListaLibros().getSelectionModel().selectedItemProperty().isNull()
        );

        vista.getMiNuevoLibro().setOnAction(e -> abrirNuevoLibro());
        vista.getMiEstadisticas().setOnAction(e -> mostrarEstadisticas());
        vista.getMiSalir().setOnAction(e -> confirmarSalida());
        stage.setOnCloseRequest(this::manejarCierreVentana);

        vista.getMiPrestar().setOnAction(e -> prestarSeleccionado());
        vista.getMiDevolver().setOnAction(e -> devolverSeleccionado());
        vista.getMiEliminar().setOnAction(e -> eliminarSeleccionado());
        vista.getMiAcercaDe().setOnAction(e -> mostrarAcercaDe());
    }

    /**
     * Reaplica el predicado de filtrado sobre la lista observable y actualiza el contador visible.
     */
    private void actualizarLista() {
        filtrados.setPredicate(this::cumpleFiltros);
        vista.mostrarContador(filtrados.size(), modelo.getLibros().size());
    }

    /**
     * Evalúa si un libro cumple simultáneamente los filtros de búsqueda, género y disponibilidad.
     *
     * @param libro libro del catálogo que se desea evaluar
     * @return true si el libro cumple los criterios activos, false en caso contrario
     */
    private boolean cumpleFiltros(Libro libro) {
        if (libro == null) {
            return false;
        }

        String texto = vista.getTxtBusqueda().getText();
        if (texto != null && !texto.trim().isEmpty()) {
            String busqueda = texto.trim().toLowerCase();
            boolean coincideTitulo = libro.getTitulo().toLowerCase().contains(busqueda);
            boolean coincideAutor = libro.getAutor().toLowerCase().contains(busqueda);
            if (!coincideTitulo && !coincideAutor) {
                return false;
            }
        }

        String generoSeleccionado = vista.getCmbGenero().getValue();
        if (generoSeleccionado != null && !"Todos".equals(generoSeleccionado)) {
            if (!libro.getGenero().equalsIgnoreCase(generoSeleccionado)) {
                return false;
            }
        }

        if (vista.getRbDisponibles().isSelected() && !libro.isDisponible()) {
            return false;
        }
        if (vista.getRbPrestados().isSelected() && libro.isDisponible()) {
            return false;
        }

        return true;
    }

    /**
     * Actualiza la ficha lateral y el estado habilitado de las acciones según el libro seleccionado.
     *
     * @param libro libro actualmente seleccionado en la lista, o null si no hay selección
     */
    private void actualizarSeleccion(Libro libro) {
        vista.mostrarFicha(libro);
        actualizarAcciones(libro);
    }

    /**
     * Habilita o deshabilita las opciones de prestar y devolver según el libro seleccionado.
     *
     * @param libro libro seleccionado cuya disponibilidad determina las acciones permitidas
     */
    private void actualizarAcciones(Libro libro) {
        if (libro == null) {
            vista.getMiPrestar().setDisable(true);
            vista.getMiDevolver().setDisable(true);
        } else {
            vista.getMiPrestar().setDisable(!libro.isDisponible());
            vista.getMiDevolver().setDisable(libro.isDisponible());
        }
    }

    /**
     * Abre el diálogo modal de creación de libro y añade el resultado al catálogo si se confirma.
     */
    private void abrirNuevoLibro() {
        VistaNuevoLibro vistaDialogo = new VistaNuevoLibro(stage, modelo.generos());
        ControladorNuevoLibro controladorDialogo = new ControladorNuevoLibro(modelo, vistaDialogo);
        vistaDialogo.mostrarYEsperar();

        Optional<Libro> creado = controladorDialogo.getResultado();
        if (creado.isPresent()) {
            Libro nuevoLibro = creado.get();
            modelo.agregar(nuevoLibro);
            vista.actualizarGeneros(modelo.generos());
            actualizarLista();
            vista.getListaLibros().getSelectionModel().select(nuevoLibro);
            vista.getListaLibros().scrollTo(nuevoLibro);
            vista.mostrarMensaje("Libro añadido: «" + nuevoLibro.getTitulo() + "».");
        }
    }

    /**
     * Calcula y muestra en un diálogo informativo el resumen estadístico del catálogo.
     */
    private void mostrarEstadisticas() {
        int total = modelo.getLibros().size();
        long disponibles = modelo.getLibros().stream().filter(Libro::isDisponible).count();
        long prestados = total - disponibles;

        StringBuilder resumen = new StringBuilder();
        resumen.append("Total de libros: ").append(total).append("\n");
        resumen.append("Disponibles: ").append(disponibles).append("\n");
        resumen.append("Prestados: ").append(prestados).append("\n\n");
        resumen.append("Libros por género:\n");

        Set<String> generos = modelo.generos();
        if (generos.isEmpty()) {
            resumen.append("— No hay libros en el catálogo.");
        } else {
            for (String genero : generos) {
                long cantidad = modelo.getLibros().stream()
                        .filter(l -> l.getGenero().equalsIgnoreCase(genero))
                        .count();
                resumen.append("• ").append(genero).append(": ").append(cantidad).append("\n");
            }
        }

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.initOwner(stage);
        alerta.setTitle("Estadísticas del catálogo");
        alerta.setHeaderText("Resumen de la biblioteca");
        alerta.setContentText(resumen.toString().trim());
        alerta.showAndWait();
    }

    /**
     * Marca como prestado el libro seleccionado y actualiza la lista, la ficha y la barra de estado.
     */
    private void prestarSeleccionado() {
        Libro libro = vista.getListaLibros().getSelectionModel().getSelectedItem();
        if (libro == null || !libro.prestar()) {
            return;
        }
        vista.getListaLibros().refresh();
        actualizarLista();
        Libro actual = vista.getListaLibros().getSelectionModel().getSelectedItem();
        actualizarSeleccion(actual);
        vista.mostrarMensaje("Libro prestado: «" + libro.getTitulo() + "».");
    }

    /**
     * Marca como disponible el libro seleccionado y actualiza la lista, la ficha y la barra de estado.
     */
    private void devolverSeleccionado() {
        Libro libro = vista.getListaLibros().getSelectionModel().getSelectedItem();
        if (libro == null || !libro.devolver()) {
            return;
        }
        vista.getListaLibros().refresh();
        actualizarLista();
        Libro actual = vista.getListaLibros().getSelectionModel().getSelectedItem();
        actualizarSeleccion(actual);
        vista.mostrarMensaje("Libro devuelto: «" + libro.getTitulo() + "».");
    }

    /**
     * Solicita confirmación al usuario y elimina el libro seleccionado del catálogo si acepta.
     */
    private void eliminarSeleccionado() {
        Libro libro = vista.getListaLibros().getSelectionModel().getSelectedItem();
        if (libro == null) {
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.initOwner(stage);
        alerta.setTitle("Eliminar libro");
        alerta.setHeaderText("¿Eliminar «" + libro.getTitulo() + "»?");
        alerta.setContentText("Esta acción quitará el libro del catálogo de la biblioteca.");

        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            modelo.eliminar(libro);
            vista.actualizarGeneros(modelo.generos());
            actualizarLista();
            vista.mostrarMensaje("Libro eliminado: «" + libro.getTitulo() + "».");
        }
    }

    /**
     * Muestra el diálogo informativo Acerca de con la descripción de la aplicación.
     */
    private void mostrarAcercaDe() {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.initOwner(stage);
        alerta.setTitle("Acerca de Biblioteca");
        alerta.setHeaderText("Gestor de Biblioteca — 2.º DAM");
        alerta.setContentText("Aplicación de gestión de catálogo en JavaFX desarrollada con arquitectura Modelo-Vista-Controlador.");
        alerta.showAndWait();
    }

    /**
     * Intercepta el cierre nativo de la ventana para delegarlo en la confirmación de salida.
     *
     * @param evento evento de cierre de la ventana principal
     */
    private void manejarCierreVentana(WindowEvent evento) {
        evento.consume();
        confirmarSalida();
    }

    /**
     * Muestra un diálogo de confirmación advirtiendo de que los datos no se guardan antes de cerrar.
     */
    private void confirmarSalida() {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.initOwner(stage);
        alerta.setTitle("Salir de la aplicación");
        alerta.setHeaderText("¿Seguro que quieres salir?");
        alerta.setContentText("Los cambios realizados solo están en memoria y se perderán al cerrar.");

        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            stage.close();
        }
    }
}