package javazic.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe abstraite représentant un musicien (artiste solo ou groupe).
 */
public abstract class MusicienBase implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nom;
    protected String biographie;
    protected List<Album> albums;

    public MusicienBase(String nom) {
        this.nom = nom;
        this.biographie = "";
        this.albums = new ArrayList<>();
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getBiographie() { return biographie; }
    public void setBiographie(String bio) { this.biographie = bio; }
    public List<Album> getAlbums() { return albums; }

    public void ajouterAlbum(Album album) {
        if (!albums.contains(album)) albums.add(album);
    }

    public boolean retirerAlbum(Album album) {
        return albums.remove(album);
    }

    /** @return "Artiste" ou "Groupe" */
    public abstract String getType();

    @Override
    public String toString() {
        return nom + " [" + getType() + "]";
    }
}
