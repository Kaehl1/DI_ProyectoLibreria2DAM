package com.aula.biblioteca.controlador;

import com.aula.biblioteca.modelo.Biblioteca;
import com.aula.biblioteca.modelo.Libro;
import com.aula.biblioteca.vista.VistaNuevoLibro;
import java.time.Year;
import java.util.Optional;
import javafx.scene.control.Alert;

/**
 * Controlador del diálogo modal de creación de nuevos libros.
 * Valida los datos introducidos antes de construir la instancia de Libro.
 */
public class ControladorNuevoLibro {

    private final Biblioteca modelo;
    private final VistaNuevoLibro vista;
    private Libro resultado;

    /**
     * Construye el controlador del diálogo y registra los eventos de sus botones.
     *
     * @param modelo catálogo de la biblioteca para comprobar duplicados
     * @param vista vista modal del formulario de nuevo libro
     */
    public ControladorNuevoLibro(Biblioteca modelo, VistaNuevoLibro vista) {
        this.modelo = modelo;
        this.vista = vista;
        registrarEventos();
    }

    /**
     * Registra los manejadores de acción de los botones Guardar y Cancelar.
     */
    private void registrarEventos() {
        vista.getBtnGuardar().setOnAction(e -> guardar());
        vista.getBtnCancelar().setOnAction(e -> cancelar());
    }

    /**
     * Valida todos los campos del formulario y crea el nuevo libro si los datos son correctos.
     */
    private void guardar() {
        String titulo = vista.getTxtTitulo().getText() == null ? "" : vista.getTxtTitulo().getText().trim();
        if (titulo.isEmpty()) {
            mostrarAviso("Falta el título. Escríbelo para poder guardar.");
            vista.getTxtTitulo().requestFocus();
            return;
        }

        String autor = vista.getTxtAutor().getText() == null ? "" : vista.getTxtAutor().getText().trim();
        if (autor.isEmpty()) {
            mostrarAviso("Falta el autor. Escríbelo para poder guardar.");
            vista.getTxtAutor().requestFocus();
            return;
        }

        int anioActual = Year.now().getValue();
        int anio;
        try {
            anio = Integer.parseInt(vista.getSpnAnio().getEditor().getText().trim());
        } catch (NumberFormatException ex) {
            mostrarAviso("El año no es válido. Escribe un número entero igual o anterior a " + anioActual + ".");
            vista.getSpnAnio().requestFocus();
            return;
        }
        if (anio < 1 || anio > anioActual) {
            mostrarAviso("El año debe estar entre 1 y " + anioActual + ". Corrígelo para continuar.");
            vista.getSpnAnio().requestFocus();
            return;
        }

        int paginas;
        try {
            paginas = Integer.parseInt(vista.getSpnPaginas().getEditor().getText().trim());
        } catch (NumberFormatException ex) {
            mostrarAviso("El número de páginas no es válido. Escribe un número entero mayor que cero.");
            vista.getSpnPaginas().requestFocus();
            return;
        }
        if (paginas < 1) {
            mostrarAviso("El número de páginas debe ser mayor que cero. Corrígelo para continuar.");
            vista.getSpnPaginas().requestFocus();
            return;
        }

        String textoGenero = vista.getCmbGenero().getEditor().getText();
        if (textoGenero == null || textoGenero.trim().isEmpty()) {
            textoGenero = vista.getCmbGenero().getValue();
        }
        String genero = textoGenero == null ? "" : textoGenero.trim().toLowerCase();
        if (genero.isEmpty()) {
            mostrarAviso("Falta el género. Selecciona uno de la lista o escríbelo para poder guardar.");
            vista.getCmbGenero().requestFocus();
            return;
        }

        if (modelo.existe(titulo, autor)) {
            mostrarAviso("Ya existe un libro con ese título y autor en el catálogo. Modifica los datos o cancela.");
            vista.getTxtTitulo().requestFocus();
            return;
        }

        resultado = new Libro(titulo, autor, anio, paginas, genero, true);
        vista.getStage().close();
    }

    /**
     * Cancela el alta descartando el resultado y cerrando el diálogo modal.
     */
    private void cancelar() {
        resultado = null;
        vista.getStage().close();
    }

    /**
     * Muestra un diálogo de advertencia con el motivo por el que no se puede guardar el libro.
     *
     * @param mensaje explicación clara del error de validación para el usuario
     */
    private void mostrarAviso(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.initOwner(vista.getStage());
        alerta.setTitle("Guardar nuevo libro");
        alerta.setHeaderText("No se puede guardar el libro");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    /**
     * Devuelve el libro creado si el usuario completó y guardó el formulario.
     *
     * @return Optional con el nuevo Libro, o vacío si se canceló el diálogo
     */
    public Optional<Libro> getResultado() {
        return Optional.ofNullable(resultado);
    }
}