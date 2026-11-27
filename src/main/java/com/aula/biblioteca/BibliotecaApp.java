package com.aula.biblioteca;

import com.aula.biblioteca.controlador.ControladorPrincipal;
import com.aula.biblioteca.modelo.Biblioteca;
import com.aula.biblioteca.vista.VistaPrincipal;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal de arranque de la aplicación JavaFX de gestión de biblioteca.
 */
public class BibliotecaApp extends Application {

    /**
     * Inicia la interfaz gráfica principal de la aplicación conectando modelo, vista y controlador.
     *
     * @param stage escenario principal proporcionado por JavaFX
     */
    @Override
    public void start(Stage stage) {
        Biblioteca modelo = Biblioteca.conDatosDeEjemplo();
        VistaPrincipal vista = new VistaPrincipal();
        new ControladorPrincipal(modelo, vista, stage);

        stage.setTitle("Biblioteca");
        stage.setScene(new Scene(vista.getRaiz(), 900, 550));
        stage.setMinWidth(750);
        stage.setMinHeight(450);
        stage.show();
    }

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        launch(args);
    }
}