package com.aula.biblioteca.modelo;

import java.util.Set;
import java.util.TreeSet;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Catálogo de la biblioteca. Los datos solo existen en memoria.
 */
public class Biblioteca {
    private final ObservableList<Libro> libros = FXCollections.observableArrayList();

    /**
     * Devuelve la lista observable de libros del catálogo.
     *
     * @return la lista observable de libros: avisa cuando se añade o se quita uno
     */
    public ObservableList<Libro> getLibros() {
        return libros;
    }

    /**
     * Añade un libro al catálogo si no es nulo ni está duplicado.
     *
     * @param libro libro a añadir
     * @return false si es null o ya existe un libro con el mismo título y autor
     */
    public boolean agregar(Libro libro) {
        if (libro == null || existe(libro.getTitulo(), libro.getAutor())) {
            return false;
        }
        return libros.add(libro);
    }

    /**
     * Comprueba si existe un libro con el mismo título y autor.
     *
     * @param titulo título a comprobar
     * @param autor autor a comprobar
     * @return true si hay un libro con ese título y autor (sin distinguir mayúsculas)
     */
    public boolean existe(String titulo, String autor) {
        return libros.stream().anyMatch(l ->
                l.getTitulo().equalsIgnoreCase(titulo.trim())
                && l.getAutor().equalsIgnoreCase(autor.trim()));
    }

    /**
     * Elimina un libro del catálogo.
     *
     * @param libro libro a eliminar
     * @return true si el libro estaba en el catálogo y fue eliminado
     */
    public boolean eliminar(Libro libro) {
        return libros.remove(libro);
    }

    /**
     * Obtiene los géneros únicos presentes en el catálogo.
     *
     * @return géneros sin repetir, en orden alfabético
     */
    public Set<String> generos() {
        Set<String> generos = new TreeSet<>();
        for (Libro libro : libros) {
            generos.add(libro.getGenero());
        }
        return generos;
    }

    /**
     * Crea un catálogo inicial con datos de ejemplo.
     *
     * @return un catálogo de ejemplo para arrancar la aplicación
     */
    public static Biblioteca conDatosDeEjemplo() {
        Biblioteca b = new Biblioteca();
        b.agregar(new Libro("El Quijote", "Miguel de Cervantes", 1605, 1250, "novela", true));
        b.agregar(new Libro("Cien años de soledad", "Gabriel García Márquez", 1967, 471, "novela", true));
        b.agregar(new Libro("Don Juan Tenorio", "José Zorrilla", 1844, 192, "teatro", false));
        b.agregar(new Libro("Bodas de sangre", "Federico García Lorca", 1933, 128, "teatro", true));
        b.agregar(new Libro("Rimas y leyendas", "Gustavo Adolfo Bécquer", 1871, 320, "poesía", false));
        b.agregar(new Libro("La sombra del viento", "Carlos Ruiz Zafón", 2001, 576, "novela", true));
        b.agregar(new Libro("El alcalde de Zalamea", "Pedro Calderón de la Barca", 1651, 160, "teatro", true));
        b.agregar(new Libro("Romancero gitano", "Federico García Lorca", 1928, 152, "poesía", false));
        b.agregar(new Libro("1984", "George Orwell", 1949, 326, "novela", true));
        b.agregar(new Libro("Fahrenheit 451", "Ray Bradbury", 1953, 256, "ciencia ficción", true));
        b.agregar(new Libro("Los santos inocentes", "Miguel Delibes", 1981, 184, "novela", false));
        b.agregar(new Libro("Un mundo feliz", "Aldous Huxley", 1932, 256, "ciencia ficción", true));
        return b;
    }
}