package com.aula.biblioteca.vista;

import java.time.Year;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Vista modal para dar de alta un nuevo libro en el catálogo de la biblioteca.
 */
public class VistaNuevoLibro {

    private final Stage stage;
    private TextField txtTitulo;
    private TextField txtAutor;
    private Spinner<Integer> spnAnio;
    private Spinner<Integer> spnPaginas;
    private ComboBox<String> cmbGenero;
    private Button btnGuardar;
    private Button btnCancelar;

    /**
     * Construye el diálogo modal de creación de libro vinculado a la ventana principal.
     *
     * @param owner ventana propietaria sobre la que se bloquea el diálogo modal
     * @param generosExistentes colección de géneros actuales del catálogo para el desplegable
     */
    public VistaNuevoLibro(Stage owner, Iterable<String> generosExistentes) {
        stage = new Stage();
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(owner);
        stage.setTitle("Nuevo libro");
        stage.setResizable(false);

        BorderPane raiz = new BorderPane();
        raiz.setPadding(new Insets(18));
        raiz.setCenter(crearFormulario(generosExistentes));
        raiz.setBottom(crearBotones());

        stage.setScene(new Scene(raiz, 400, 270));
    }

    /**
     * Crea el formulario en cuadrícula con los campos de entrada del nuevo libro.
     *
     * @param generosExistentes colección de géneros actuales del catálogo para precargar el desplegable
     * @return GridPane con las etiquetas y controles del formulario
     */
    private GridPane crearFormulario(Iterable<String> generosExistentes) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        ColumnConstraints colEtiquetas = new ColumnConstraints();
        colEtiquetas.setMinWidth(75);
        ColumnConstraints colCampos = new ColumnConstraints();
        colCampos.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(colEtiquetas, colCampos);

        txtTitulo = new TextField();
        txtTitulo.setPromptText("Título del libro");

        txtAutor = new TextField();
        txtAutor.setPromptText("Nombre del autor o autora");

        int anioActual = Year.now().getValue();
        spnAnio = new Spinner<>();
        spnAnio.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, anioActual, anioActual));
        spnAnio.setEditable(true);
        spnAnio.setMaxWidth(Double.MAX_VALUE);

        spnPaginas = new Spinner<>();
        spnPaginas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20000, 200));
        spnPaginas.setEditable(true);
        spnPaginas.setMaxWidth(Double.MAX_VALUE);

        cmbGenero = new ComboBox<>();
        cmbGenero.setEditable(true);
        cmbGenero.setPromptText("Selecciona o escribe un género");
        cmbGenero.setMaxWidth(Double.MAX_VALUE);
        for (String genero : generosExistentes) {
            cmbGenero.getItems().add(genero);
        }

        grid.addRow(0, crearEtiqueta("Título:"), txtTitulo);
        grid.addRow(1, crearEtiqueta("Autor:"), txtAutor);
        grid.addRow(2, crearEtiqueta("Año:"), spnAnio);
        grid.addRow(3, crearEtiqueta("Páginas:"), spnPaginas);
        grid.addRow(4, crearEtiqueta("Género:"), cmbGenero);

        return grid;
    }

    /**
     * Crea la barra inferior con los botones Cancelar y Guardar configurados con sus teclas rápidas.
     *
     * @return contenedor horizontal con los botones de acción del diálogo
     */
    private HBox crearBotones() {
        HBox barraBotones = new HBox(10);
        barraBotones.setAlignment(Pos.CENTER_RIGHT);
        barraBotones.setPadding(new Insets(16, 0, 0, 0));

        btnCancelar = new Button("Cancelar");
        btnCancelar.setCancelButton(true);

        btnGuardar = new Button("Guardar");
        btnGuardar.setDefaultButton(true);

        barraBotones.getChildren().addAll(btnCancelar, btnGuardar);
        return barraBotones;
    }

    /**
     * Crea una etiqueta en negrita para los campos del formulario.
     *
     * @param texto texto de la etiqueta
     * @return Label formateado en negrita
     */
    private Label crearEtiqueta(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.setFont(Font.font(null, FontWeight.BOLD, 12));
        return etiqueta;
    }

    /**
     * Muestra la ventana modal y detiene la ejecución hasta que el usuario la cierre.
     */
    public void mostrarYEsperar() {
        stage.showAndWait();
    }

    /**
     * Devuelve el escenario asociado al diálogo modal.
     *
     * @return Stage del diálogo de nuevo libro
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Devuelve el campo de texto del título del libro.
     *
     * @return TextField del título
     */
    public TextField getTxtTitulo() {
        return txtTitulo;
    }

    /**
     * Devuelve el campo de texto del autor del libro.
     *
     * @return TextField del autor
     */
    public TextField getTxtAutor() {
        return txtAutor;
    }

    /**
     * Devuelve el selector numérico del año de publicación.
     *
     * @return Spinner de enteros para el año
     */
    public Spinner<Integer> getSpnAnio() {
        return spnAnio;
    }

    /**
     * Devuelve el selector numérico del número de páginas.
     *
     * @return Spinner de enteros para las páginas
     */
    public Spinner<Integer> getSpnPaginas() {
        return spnPaginas;
    }

    /**
     * Devuelve el desplegable editable de género literario.
     *
     * @return ComboBox editable de género
     */
    public ComboBox<String> getCmbGenero() {
        return cmbGenero;
    }

    /**
     * Devuelve el botón de guardar el nuevo libro.
     *
     * @return Button Guardar
     */
    public Button getBtnGuardar() {
        return btnGuardar;
    }

    /**
     * Devuelve el botón de cancelar y cerrar el diálogo.
     *
     * @return Button Cancelar
     */
    public Button getBtnCancelar() {
        return btnCancelar;
    }
}