package javazic.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Playlist appartenant à un abonné.
 */
public class Playlist implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nom;
    private String ownerUsername;
    private List<Morceau> morceaux;

    public Playlist(String nom, String ownerUsername) {
        this.nom = nom;
        this.ownerUsername = ownerUsername;
        this.morceaux = new ArrayList<>();
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getOwnerUsername() { return ownerUsername; }
    public List<Morceau> getMorceaux() { return morceaux; }

    /**
     * Ajoute un morceau à la playlist.
     * @throws IllegalArgumentException si le morceau est déjà présent.
     */
    public void ajouterMorceau(Morceau m) {
        if (morceaux.contains(m)) {
            throw new IllegalArgumentException("\"" + m.getTitre() + "\" est déjà dans la playlist.");
        }
        morceaux.add(m);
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
        return nom + " (" + morceaux.size() + " morceaux - " + getDureeTotaleFormatee() + ")";
    }
}
