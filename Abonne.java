package javazic.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un abonné (utilisateur enregistré avec playlists et historique).
 */
public class Abonne extends Utilisateur {
    private static final long serialVersionUID = 1L;

    private String email;
    private List<Playlist> playlists;
    private List<String> historique; // entrées : "\"Titre\" - Artiste"
    private boolean suspendu;

    public Abonne(String username, String motDePasse, String email) {
        super(username, motDePasse);
        this.email = email;
        this.playlists = new ArrayList<>();
        this.historique = new ArrayList<>();
        this.suspendu = false;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<Playlist> getPlaylists() { return playlists; }
    public List<String> getHistorique() { return historique; }
    public boolean isSuspendu() { return suspendu; }
    public void setSuspendu(boolean suspendu) { this.suspendu = suspendu; }

    /** Ajoute un morceau en tête de l'historique (max 100 entrées). */
    public void ajouterAuHistorique(Morceau m) {
        historique.add(0, "\"" + m.getTitre() + "\" - " + m.getMusicien().getNom());
        if (historique.size() > 100) historique.remove(historique.size() - 1);
    }

    public Playlist trouverPlaylist(String nom) {
        return playlists.stream()
            .filter(p -> p.getNom().equalsIgnoreCase(nom))
            .findFirst().orElse(null);
    }

    public void ajouterPlaylist(Playlist p) {
        playlists.add(p);
    }

    public boolean supprimerPlaylist(String nom) {
        return playlists.removeIf(p -> p.getNom().equalsIgnoreCase(nom));
    }

    @Override
    public String getRole() {
        return suspendu ? "Abonné [SUSPENDU]" : "Abonné";
    }
}
