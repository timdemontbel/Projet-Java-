package javazic.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Catalogue musical contenant tous les morceaux, albums, artistes et groupes.
 */
public class Catalogue implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Morceau> morceaux;
    private List<Album> albums;
    private List<Artiste> artistes;
    private List<Groupe> groupes;

    public Catalogue() {
        morceaux = new ArrayList<>();
        albums = new ArrayList<>();
        artistes = new ArrayList<>();
        groupes = new ArrayList<>();
    }

    // ===== GETTERS =====
    public List<Morceau> getMorceaux() { return morceaux; }
    public List<Album> getAlbums() { return albums; }
    public List<Artiste> getArtistes() { return artistes; }
    public List<Groupe> getGroupes() { return groupes; }

    // ===== AJOUT =====
    public void ajouterMorceau(Morceau m) {
        if (!morceaux.contains(m)) morceaux.add(m);
    }

    public void ajouterAlbum(Album a) {
        if (!albums.contains(a)) {
            albums.add(a);
            a.getMusicien().ajouterAlbum(a);
        }
    }

    public void ajouterArtiste(Artiste a) {
        if (!artistes.contains(a)) artistes.add(a);
    }

    public void ajouterGroupe(Groupe g) {
        if (!groupes.contains(g)) groupes.add(g);
    }

    // ===== SUPPRESSION =====
    public boolean supprimerMorceau(Morceau m) {
        for (Album a : m.getAlbums()) a.getMorceaux().remove(m);
        return morceaux.remove(m);
    }

    public boolean supprimerAlbum(Album a) {
        a.getMusicien().retirerAlbum(a);
        return albums.remove(a);
    }

    public boolean supprimerArtiste(Artiste a) {
        if (a.getGroupe() != null) a.getGroupe().retirerMembre(a);
        return artistes.remove(a);
    }

    public boolean supprimerGroupe(Groupe g) {
        for (Artiste a : new ArrayList<>(g.getMembres())) a.setGroupe(null);
        return groupes.remove(g);
    }

    // ===== RECHERCHE (contient, insensible à la casse) =====
    public List<Morceau> rechercherMorceaux(String query) {
        String q = query.toLowerCase().trim();
        return morceaux.stream()
            .filter(m -> m.getTitre().toLowerCase().contains(q))
            .collect(Collectors.toList());
    }

    public List<Album> rechercherAlbums(String query) {
        String q = query.toLowerCase().trim();
        return albums.stream()
            .filter(a -> a.getTitre().toLowerCase().contains(q))
            .collect(Collectors.toList());
    }

    public List<Artiste> rechercherArtistes(String query) {
        String q = query.toLowerCase().trim();
        return artistes.stream()
            .filter(a -> a.getNom().toLowerCase().contains(q)
                      || a.getPrenom().toLowerCase().contains(q))
            .collect(Collectors.toList());
    }

    public List<Groupe> rechercherGroupes(String query) {
        String q = query.toLowerCase().trim();
        return groupes.stream()
            .filter(g -> g.getNom().toLowerCase().contains(q))
            .collect(Collectors.toList());
    }

    public Morceau trouverMorceauParTitre(String titre) {
        return morceaux.stream()
            .filter(m -> m.getTitre().equalsIgnoreCase(titre))
            .findFirst().orElse(null);
    }

    public Album trouverAlbumParTitre(String titre) {
        return albums.stream()
            .filter(a -> a.getTitre().equalsIgnoreCase(titre))
            .findFirst().orElse(null);
    }

    // ===== STATISTIQUES =====
    public int getNombreMorceaux() { return morceaux.size(); }
    public int getNombreAlbums() { return albums.size(); }
    public int getNombreArtistes() { return artistes.size(); }
    public int getNombreGroupes() { return groupes.size(); }

    public int getNombreTotalEcoutes() {
        return morceaux.stream().mapToInt(Morceau::getNombreEcoutes).sum();
    }

    /** @return les n morceaux les plus écoutés, triés par ordre décroissant. */
    public List<Morceau> getMorceauxPlusEcoutes(int n) {
        return morceaux.stream()
            .filter(m -> m.getNombreEcoutes() > 0)
            .sorted(Comparator.comparingInt(Morceau::getNombreEcoutes).reversed())
            .limit(n)
            .collect(Collectors.toList());
    }

    public List<Morceau> getMorceauxParGenre(String genre) {
        String g = genre.toLowerCase();
        return morceaux.stream()
            .filter(m -> m.getGenre().toLowerCase().contains(g))
            .collect(Collectors.toList());
    }
}
