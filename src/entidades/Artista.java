package entidades;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa un artista con su nombre, tipo, país y lista de canciones.
 * Mapea directamente los campos del JSON Musiteca.json.
 */
public class Artista {

    @JsonProperty("Nombre")
    private String nombre;

    @JsonProperty("Tipo")
    private String tipo;

    @JsonProperty("Pais")
    private String pais;

    @JsonProperty("Canciones")
    private List<Cancion> canciones;

    public Artista() {
    }

    public Artista(String nombre, String tipo, String pais, List<Cancion> canciones) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.pais = pais;
        this.canciones = canciones;
    }

    // ── Getters y Setters ──────────────────────────────────

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public List<Cancion> getCanciones() {
        return canciones;
    }

    public void setCanciones(List<Cancion> canciones) {
        this.canciones = canciones;
    }

    /**
     * toString retorna el nombre para que el JTree muestre el nombre del artista.
     */
    @Override
    public String toString() {
        return nombre;
    }
}
