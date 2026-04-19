package javazic.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente un morceau musical.
 */
public class Morceau implements Serializable {
    private static final long serialVersionUID = 1L;

    private String titre;
    private int duree; // en secondes
    private String genre;
    private int annee;
    private MusicienBase musicien;
    private List<Album> albums;
    private int nombreEcoutes;
    private List<Avis> avis;

    public Morceau(String titre, int duree, String genre, int annee, MusicienBase musicien) {
        this.titre = titre;
        this.duree = duree;
        this.genre = genre;
        this.annee = annee;
        this.musicien = musicien;
        this.albums = new ArrayList<>();
        this.nombreEcoutes = 0;
        this.avis = new ArrayList<>();
    }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public int getAnnee() { return annee; }
    public MusicienBase getMusicien() { return musicien; }
    public List<Album> getAlbums() { return albums; }
    public int getNombreEcoutes() { return nombreEcoutes; }
    public List<Avis> getAvis() { return avis; }

    public void incrementerEcoutes() { nombreEcoutes++; }

    public void ajouterAlbum(Album album) {
        if (!albums.contains(album)) albums.add(album);
    }

    /** Ajoute ou remplace l'avis de l'utilisateur donné. */
    public void ajouterAvis(Avis a) {
        avis.removeIf(av -> av.getUsernameAbonne().equals(a.getUsernameAbonne()));
        avis.add(a);
    }

    public boolean supprimerAvis(String username) {
        return avis.removeIf(av -> av.getUsernameAbonne().equals(username));
    }

    public Avis getAvisDe(String username) {
        return avis.stream()
            .filter(a -> a.getUsernameAbonne().equals(username))
            .findFirst().orElse(null);
    }

    public double getNoteMoyenne() {
        if (avis.isEmpty()) return 0;
        return avis.stream().mapToInt(Avis::getNote).average().orElse(0);
    }

    public String getDureeFormatee() {
        return String.format("%d:%02d", duree / 60, duree % 60);
    }

    @Override
    public String toString() {
        return "\"" + titre + "\" - " + musicien.getNom() + " [" + getDureeFormatee() + "]";
    }
}
