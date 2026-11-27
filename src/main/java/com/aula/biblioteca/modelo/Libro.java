package com.aula.biblioteca.modelo;

import java.time.Year;

/**
 * Un libro del catálogo.
 */
public class Libro {
    private final String titulo;
    private final String autor;
    private final int anio;
    private final int paginas;
    private final String genero;
    private boolean disponible;

    /**
     * Crea un nuevo libro del catálogo.
     *
     * @param titulo título del libro
     * @param autor autor del libro
     * @param anio año de publicación
     * @param paginas número de páginas
     * @param genero género literario
     * @param disponible true si está disponible, false si está prestado
     */
    public Libro(String titulo, String autor, int anio, int paginas,
                 String genero, boolean disponible) {
        this.titulo = titulo;
        this.autor = autor;
        this.anio = anio;
        this.paginas = paginas;
        this.genero = genero;
        this.disponible = disponible;
    }

    /**
     * Devuelve el título del libro.
     *
     * @return título del libro
     */
    public String getTitulo() { return titulo; }

    /**
     * Devuelve el autor del libro.
     *
     * @return autor del libro
     */
    public String getAutor() { return autor; }

    /**
     * Devuelve el año de publicación.
     *
     * @return año de publicación
     */
    public int getAnio() { return anio; }

    /**
     * Devuelve el número de páginas.
     *
     * @return número de páginas
     */
    public int getPaginas() { return paginas; }

    /**
     * Devuelve el género literario.
     *
     * @return género del libro
     */
    public String getGenero() { return genero; }

    /**
     * Indica si el libro está disponible para préstamo.
     *
     * @return true si está disponible, false si está prestado
     */
    public boolean isDisponible() { return disponible; }

    /**
     * Marca el libro como prestado si estaba disponible.
     *
     * @return false si el libro ya estaba prestado (no cambia nada)
     */
    public boolean prestar() {
        if (!disponible) return false;
        disponible = false;
        return true;
    }

    /**
     * Marca el libro como disponible si estaba prestado.
     *
     * @return false si el libro ya estaba disponible (no cambia nada)
     */
    public boolean devolver() {
        if (disponible) return false;
        disponible = true;
        return true;
    }

    /**
     * Calcula los años transcurridos desde la publicación del libro.
     *
     * @return años desde su publicación
     */
    public int antiguedad() {
        return Year.now().getValue() - anio;
    }

    /**
     * Devuelve una representación textual del libro para mostrar en la lista.
     *
     * @return cadena con el título, el autor y el año de publicación
     */
    @Override
    public String toString() {
        return titulo + " — " + autor + " (" + anio + ")";
    }
}