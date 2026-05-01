package entidades;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Clase wrapper que mapea el objeto raíz del JSON Musiteca.json.
 * Contiene la lista de todos los artistas de la musiteca.
 */
public class Artistas {

    @JsonProperty("Artistas")
    private List<Artista> artistas;

    public Artistas() {
    }

    public Artistas(List<Artista> artistas) {
        this.artistas = artistas;
    }

    public List<Artista> getArtistas() {
        return artistas;
    }

    public void setArtistas(List<Artista> artistas) {
        this.artistas = artistas;
    }
}
