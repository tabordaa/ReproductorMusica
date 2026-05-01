package entidades;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa una canción con su título, duración, año y género.
 * Mapea directamente los campos del JSON Musiteca.json.
 */
public class Cancion {

    @JsonProperty("Titulo")
    private String titulo;

    @JsonProperty("Duracion")
    private String duracion;

    @JsonProperty("Año")
    private String anio;

    @JsonProperty("Genero")
    private String genero;

    public Cancion() {
    }

    public Cancion(String titulo, String duracion, String anio, String genero) {
        this.titulo = titulo;
        this.duracion = duracion;
        this.anio = anio;
        this.genero = genero;
    }

    // ── Getters y Setters ──────────────────────────────────

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDuracion() {
        return duracion;
    }

    public void setDuracion(String duracion) {
        this.duracion = duracion;
    }

    public String getAnio() {
        return anio;
    }

    public void setAnio(String anio) {
        this.anio = anio;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    /**
     * toString retorna el título para que el JTree muestre el nombre de la canción.
     */
    @Override
    public String toString() {
        return titulo;
    }
}
