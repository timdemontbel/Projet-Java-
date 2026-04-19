package javazic.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente un album musical (studio, live ou compilation).
 */
public class Album implements Serializable {
    private static final long serialVersionUID = 1L;

    private String titre;
    private int annee;
    private MusicienBase musicien;
    private List<Morceau> morceaux;
    private String type; // "Studio", "Live", "Compilation"

    public Album(String titre, int annee, MusicienBase musicien, String type) {
        this.titre = titre;
        this.annee = annee;
        this.musicien = musicien;
        this.type = type;
        this.morceaux = new ArrayList<>();
    }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public int getAnnee() { return annee; }
    public MusicienBase getMusicien() { return musicien; }
    public List<Morceau> getMorceaux() { return morceaux; }
    public String getType() { return type; }

    /** Ajoute un morceau à l'album et lie l'album au morceau. */
    public void ajouterMorceau(Morceau m) {
        if (!morceaux.contains(m)) {
            morceaux.add(m);
            m.ajouterAlbum(this);
        }
    }

    public boolean retirerMorceau(Morceau m) {
        return morceaux.remove(m);
    }

    public int getDureeTotale() {
        return morceaux.stream().mapToInt(Morceau::getDuree).sum();
    }

    public String getDureeTotaleFormatee() {
        int total = getDureeTotale();
        int h = total / 3600;
        int min = (total % 3600) / 60;
        int sec = total % 60;
        if (h > 0) return String.format("%dh%02dm%02ds", h, min, sec);
        return String.format("%d:%02d", min, sec);
    }

    @Override
    public String toString() {
        return "\"" + titre + "\" (" + annee + ") - " + musicien.getNom()
            + " [" + type + "] - " + morceaux.size() + " morceaux";
    }
}
