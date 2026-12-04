package com.aula.biblioteca.vista;

import com.aula.biblioteca.modelo.Libro;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Vista principal de la aplicación de biblioteca organizada en cinco zonas mediante un BorderPane.
 */
public class VistaPrincipal {

    private final BorderPane raiz;

    private MenuItem miNuevoLibro;
    private MenuItem miEstadisticas;
    private MenuItem miSalir;
    private MenuItem miPrestar;
    private MenuItem miDevolver;
    private MenuItem miAcercaDe;

    private TextField txtBusqueda;
    private ComboBox<String> cmbGenero;
    private ToggleGroup grupoDisponibilidad;
    private RadioButton rbTodos;
    private RadioButton rbDisponibles;
    private RadioButton rbPrestados;

    private ListView<Libro> listaLibros;
    private MenuItem miEliminar;
    private Label lblContador;

    private Label lblSinSeleccion;
    private GridPane gridFicha;
    private Label lblValorTitulo;
    private Label lblValorAutor;
    private Label lblValorAnio;
    private Label lblValorPaginas;
    private Label lblValorGenero;
    private Label lblValorEstado;

    private Label lblEstado;

    /**
     * Construye la interfaz gráfica principal y organiza sus cinco zonas.
     */
    public VistaPrincipal() {
        raiz = new BorderPane();
        raiz.setTop(crearMenu());
        raiz.setLeft(crearFiltros());
        raiz.setCenter(crearLista());
        raiz.setRight(crearFicha());
        raiz.setBottom(crearBarraEstado());
    }

    /**
     * Crea y configura la barra de menú superior con las opciones Archivo, Libro y Ayuda.
     *
     * @return barra de menú principal de la aplicación
     */
    private MenuBar crearMenu() {
        Menu menuArchivo = new Menu("Archivo");
        miNuevoLibro = new MenuItem("Nuevo libro…");
        miNuevoLibro.setAccelerator(new KeyCodeCombination(KeyCode.N, KeyCombination.SHORTCUT_DOWN));

        miEstadisticas = new MenuItem("Estadísticas…");

        miSalir = new MenuItem("Salir");
        miSalir.setAccelerator(new KeyCodeCombination(KeyCode.Q, KeyCombination.SHORTCUT_DOWN));

        menuArchivo.getItems().addAll(miNuevoLibro, miEstadisticas, new SeparatorMenuItem(), miSalir);

        Menu menuLibro = new Menu("Libro");
        miPrestar = new MenuItem("Prestar");
        miPrestar.setDisable(true);

        miDevolver = new MenuItem("Devolver");
        miDevolver.setDisable(true);

        menuLibro.getItems().addAll(miPrestar, miDevolver);

        Menu menuAyuda = new Menu("Ayuda");
        miAcercaDe = new MenuItem("Acerca de");
        menuAyuda.getItems().add(miAcercaDe);

        MenuBar menuBar = new MenuBar();
        menuBar.getMenus().addAll(menuArchivo, menuLibro, menuAyuda);
        return menuBar;
    }

    /**
     * Crea el panel lateral izquierdo con los controles de búsqueda, género y disponibilidad.
     *
     * @return contenedor vertical con los filtros del catálogo
     */
    private VBox crearFiltros() {
        VBox panelFiltros = new VBox(10);
        panelFiltros.setPadding(new Insets(15));
        panelFiltros.setPrefWidth(210);

        Label lblBuscar = new Label("Buscar");
        lblBuscar.setFont(Font.font(null, FontWeight.BOLD, 13));

        txtBusqueda = new TextField();
        txtBusqueda.setPromptText("Título o autor");

        Label lblGenero = new Label("Género");
        lblGenero.setFont(Font.font(null, FontWeight.BOLD, 13));

        cmbGenero = new ComboBox<>();
        cmbGenero.setMaxWidth(Double.MAX_VALUE);
        cmbGenero.getItems().add("Todos");
        cmbGenero.getSelectionModel().selectFirst();

        Label lblDisponibilidad = new Label("Disponibilidad");
        lblDisponibilidad.setFont(Font.font(null, FontWeight.BOLD, 13));

        grupoDisponibilidad = new ToggleGroup();
        rbTodos = new RadioButton("Todos");
        rbTodos.setToggleGroup(grupoDisponibilidad);
        rbTodos.setSelected(true);

        rbDisponibles = new RadioButton("Disponibles");
        rbDisponibles.setToggleGroup(grupoDisponibilidad);

        rbPrestados = new RadioButton("Prestados");
        rbPrestados.setToggleGroup(grupoDisponibilidad);

        panelFiltros.getChildren().addAll(
                lblBuscar, txtBusqueda,
                lblGenero, cmbGenero,
                lblDisponibilidad, rbTodos, rbDisponibles, rbPrestados
        );
        return panelFiltros;
    }

    /**
     * Crea el panel central con la lista de libros, su menú contextual y el contador inferior.
     *
     * @return contenedor vertical con la lista del catálogo
     */
    private VBox crearLista() {
        VBox panelLista = new VBox(8);
        panelLista.setPadding(new Insets(15, 10, 15, 10));

        listaLibros = new ListView<>();
        listaLibros.setPlaceholder(new Label("No hay libros que cumplan los filtros"));
        VBox.setVgrow(listaLibros, Priority.ALWAYS);

        ContextMenu menuContextual = new ContextMenu();
        miEliminar = new MenuItem("Eliminar");
        menuContextual.getItems().add(miEliminar);
        listaLibros.setContextMenu(menuContextual);

        lblContador = new Label("Mostrando 0 de 0 libros");

        panelLista.getChildren().addAll(listaLibros, lblContador);
        return panelLista;
    }

    /**
     * Crea el panel lateral derecho con la ficha detallada del libro y el texto de ayuda.
     *
     * @return contenedor vertical de la ficha del libro
     */
    private VBox crearFicha() {
        VBox panelFicha = new VBox(12);
        panelFicha.setPadding(new Insets(15));
        panelFicha.setPrefWidth(270);

        Label lblTituloSeccion = new Label("Ficha");
        lblTituloSeccion.setFont(Font.font(null, FontWeight.BOLD, 15));

        lblSinSeleccion = new Label("Selecciona un libro");
        lblSinSeleccion.setTextFill(Color.DIMGRAY);

        gridFicha = new GridPane();
        gridFicha.setHgap(10);
        gridFicha.setVgap(8);

        ColumnConstraints colEtiquetas = new ColumnConstraints();
        colEtiquetas.setMinWidth(65);
        ColumnConstraints colValores = new ColumnConstraints();
        colValores.setHgrow(Priority.ALWAYS);
        gridFicha.getColumnConstraints().addAll(colEtiquetas, colValores);

        lblValorTitulo = crearEtiquetaValor(true);
        lblValorAutor = crearEtiquetaValor(false);
        lblValorAnio = crearEtiquetaValor(false);
        lblValorPaginas = crearEtiquetaValor(false);
        lblValorGenero = crearEtiquetaValor(false);
        lblValorEstado = crearEtiquetaValor(true);

        gridFicha.addRow(0, crearEtiquetaCampo("Título:"), lblValorTitulo);
        gridFicha.addRow(1, crearEtiquetaCampo("Autor:"), lblValorAutor);
        gridFicha.addRow(2, crearEtiquetaCampo("Año:"), lblValorAnio);
        gridFicha.addRow(3, crearEtiquetaCampo("Páginas:"), lblValorPaginas);
        gridFicha.addRow(4, crearEtiquetaCampo("Género:"), lblValorGenero);
        gridFicha.addRow(5, crearEtiquetaCampo("Estado:"), lblValorEstado);

        gridFicha.setVisible(false);
        gridFicha.setManaged(false);

        Separator separador = new Separator();

        Label lblAyudaAcciones = new Label(
                "Prestar y Devolver están en el menú Libro.\n"
                + "Para eliminar un libro, haz clic derecho sobre él en la lista."
        );
        lblAyudaAcciones.setWrapText(true);
        lblAyudaAcciones.setTextFill(Color.DIMGRAY);

        panelFicha.getChildren().addAll(
                lblTituloSeccion,
                lblSinSeleccion,
                gridFicha,
                separador,
                lblAyudaAcciones
        );
        return panelFicha;
    }

    /**
     * Crea la barra de estado inferior para mostrar los mensajes de las operaciones.
     *
     * @return contenedor horizontal de la barra de estado
     */
    private HBox crearBarraEstado() {
        HBox barra = new HBox();
        barra.setPadding(new Insets(6, 15, 6, 15));
        lblEstado = new Label("Listo");
        barra.getChildren().add(lblEstado);
        return barra;
    }

    /**
     * Crea una etiqueta en negrita para el nombre de un campo de la ficha.
     *
     * @param texto texto descriptivo del campo
     * @return etiqueta configurada en negrita
     */
    private Label crearEtiquetaCampo(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.setFont(Font.font(null, FontWeight.BOLD, 12));
        return etiqueta;
    }

    /**
     * Crea una etiqueta con ajuste de línea para mostrar el valor de un campo de la ficha.
     *
     * @param negrita true para aplicar estilo en negrita, false para estilo normal
     * @return etiqueta configurada para valores de la ficha
     */
    private Label crearEtiquetaValor(boolean negrita) {
        Label etiqueta = new Label();
        etiqueta.setWrapText(true);
        if (negrita) {
            etiqueta.setFont(Font.font(null, FontWeight.BOLD, 12));
        }
        return etiqueta;
    }

    /**
     * Muestra los datos detallados de un libro en la ficha lateral, o el aviso inicial si es null.
     *
     * @param libro libro seleccionado cuya ficha se desea mostrar, o null si no hay selección
     */
    public void mostrarFicha(Libro libro) {
        if (libro == null) {
            lblSinSeleccion.setVisible(true);
            lblSinSeleccion.setManaged(true);
            gridFicha.setVisible(false);
            gridFicha.setManaged(false);
            return;
        }

        lblValorTitulo.setText(libro.getTitulo());
        lblValorAutor.setText(libro.getAutor());
        lblValorAnio.setText(String.valueOf(libro.getAnio()));
        lblValorPaginas.setText(String.valueOf(libro.getPaginas()));
        lblValorGenero.setText(libro.getGenero());

        if (libro.isDisponible()) {
            lblValorEstado.setText("Disponible");
            lblValorEstado.setTextFill(Color.FORESTGREEN);
        } else {
            lblValorEstado.setText("Prestado");
            lblValorEstado.setTextFill(Color.CRIMSON);
        }

        lblSinSeleccion.setVisible(false);
        lblSinSeleccion.setManaged(false);
        gridFicha.setVisible(true);
        gridFicha.setManaged(true);
    }

    /**
     * Actualiza el contador inferior de libros visibles respecto al total del catálogo.
     *
     * @param mostrados número de libros visibles tras aplicar los filtros
     * @param total número total de libros registrados en la biblioteca
     */
    public void mostrarContador(int mostrados, int total) {
        lblContador.setText("Mostrando " + mostrados + " de " + total + " libros");
    }

    /**
     * Muestra un mensaje informativo de la última operación en la barra de estado inferior.
     *
     * @param texto mensaje que se mostrará en la barra de estado
     */
    public void mostrarMensaje(String texto) {
        lblEstado.setText(texto);
    }

    /**
     * Recarga los géneros disponibles en el desplegable manteniendo la opción «Todos» y la selección actual.
     *
     * @param generos colección de géneros únicos ordenados alfabéticamente
     */
    public void actualizarGeneros(Iterable<String> generos) {
        String seleccionado = cmbGenero.getValue();
        cmbGenero.getItems().clear();
        cmbGenero.getItems().add("Todos");
        for (String genero : generos) {
            cmbGenero.getItems().add(genero);
        }
        if (seleccionado != null && cmbGenero.getItems().contains(seleccionado)) {
            cmbGenero.setValue(seleccionado);
        } else {
            cmbGenero.getSelectionModel().selectFirst();
        }
    }

    /**
     * Devuelve el contenedor raíz de la ventana principal.
     *
     * @return nodo raíz BorderPane de la vista
     */
    public Parent getRaiz() {
        return raiz;
    }

    /**
     * Devuelve la opción de menú para crear un nuevo libro.
     *
     * @return MenuItem de Nuevo libro
     */
    public MenuItem getMiNuevoLibro() {
        return miNuevoLibro;
    }

    /**
     * Devuelve la opción de menú para consultar las estadísticas del catálogo.
     *
     * @return MenuItem de Estadísticas
     */
    public MenuItem getMiEstadisticas() {
        return miEstadisticas;
    }

    /**
     * Devuelve la opción de menú para salir de la aplicación.
     *
     * @return MenuItem de Salir
     */
    public MenuItem getMiSalir() {
        return miSalir;
    }

    /**
     * Devuelve la opción de menú para prestar el libro seleccionado.
     *
     * @return MenuItem de Prestar
     */
    public MenuItem getMiPrestar() {
        return miPrestar;
    }

    /**
     * Devuelve la opción de menú para devolver el libro seleccionado.
     *
     * @return MenuItem de Devolver
     */
    public MenuItem getMiDevolver() {
        return miDevolver;
    }

    /**
     * Devuelve la opción de menú Acerca de.
     *
     * @return MenuItem de Acerca de
     */
    public MenuItem getMiAcercaDe() {
        return miAcercaDe;
    }

    /**
     * Devuelve la opción del menú contextual para eliminar el libro seleccionado.
     *
     * @return MenuItem de Eliminar
     */
    public MenuItem getMiEliminar() {
        return miEliminar;
    }

    /**
     * Devuelve el campo de texto utilizado para filtrar por título o autor.
     *
     * @return TextField de búsqueda
     */
    public TextField getTxtBusqueda() {
        return txtBusqueda;
    }

    /**
     * Devuelve el desplegable para filtrar por género literario.
     *
     * @return ComboBox de géneros
     */
    public ComboBox<String> getCmbGenero() {
        return cmbGenero;
    }

    /**
     * Devuelve el grupo de botones de opción del filtro de disponibilidad.
     *
     * @return ToggleGroup de disponibilidad
     */
    public ToggleGroup getGrupoDisponibilidad() {
        return grupoDisponibilidad;
    }

    /**
     * Devuelve el botón de opción para mostrar todos los libros.
     *
     * @return RadioButton Todos
     */
    public RadioButton getRbTodos() {
        return rbTodos;
    }

    /**
     * Devuelve el botón de opción para mostrar solo los libros disponibles.
     *
     * @return RadioButton Disponibles
     */
    public RadioButton getRbDisponibles() {
        return rbDisponibles;
    }

    /**
     * Devuelve el botón de opción para mostrar solo los libros prestados.
     *
     * @return RadioButton Prestados
     */
    public RadioButton getRbPrestados() {
        return rbPrestados;
    }

    /**
     * Devuelve el componente visual de lista de libros del catálogo.
     *
     * @return ListView de objetos Libro
     */
    public ListView<Libro> getListaLibros() {
        return listaLibros;
    }
}