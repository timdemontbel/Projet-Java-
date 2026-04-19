package javazic.controller;

import javazic.model.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Contrôleur pour la vue graphique JavaFX.
 * Expose des méthodes atomiques que les scènes appellent
 * en réaction aux actions de l'utilisateur (clics, saisies).
 *
 * Contrairement au Controller console, il ne contient aucune boucle
 * de menu ni aucun appel d'affichage : la Vue JavaFX s'en charge.
 */
public class ControllerFX {

    // Identifiants admin (identiques à ceux du Controller console)
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private Catalogue catalogue;
    private List<Abonne> abonnes;

    // Session courante
    private Abonne abonneCourant;   // null si pas connecté
    private boolean estAdmin;
    private int ecoutesVisiteur;     // compteur pour mode visiteur
    public static final int MAX_ECOUTES_VISITEUR = 5;

    public ControllerFX() {
        chargerDonnees();
    }

    // ======================================================
    // PERSISTANCE
    // ======================================================

    private void chargerDonnees() {
        AppData data = DataManager.charger();
        if (data != null) {
            catalogue = data.catalogue;
            abonnes = data.abonnes;
        } else {
            catalogue = DataManager.creerCatalogueDemo();
            abonnes = new ArrayList<>();
        }
    }

    public void sauvegarderDonnees() {
        DataManager.sauvegarder(catalogue, abonnes);
    }

    // ======================================================
    // AUTHENTIFICATION
    // ======================================================

    /** @return true si les identifiants admin sont corrects. */
    public boolean connecterAdmin(String user, String mdp) {
        if (ADMIN_USERNAME.equals(user) && ADMIN_PASSWORD.equals(mdp)) {
            estAdmin = true;
            abonneCourant = null;
            return true;
        }
        return false;
    }

    /** @return l'Abonne connecté, ou null si échec (avec message d'erreur via exception). */
    public Abonne connecterAbonne(String user, String mdp) throws IllegalArgumentException {
        Abonne abonne = trouverAbonne(user);
        if (abonne == null) {
            throw new IllegalArgumentException("Compte introuvable.");
        }
        if (!abonne.verifierMotDePasse(mdp)) {
            throw new IllegalArgumentException("Mot de passe incorrect.");
        }
        if (abonne.isSuspendu()) {
            throw new IllegalArgumentException("Votre compte est suspendu.");
        }
        abonneCourant = abonne;
        estAdmin = false;
        return abonne;
    }

    public void creerCompte(String user, String email, String mdp, String confirmation)
            throws IllegalArgumentException {
        if (user == null || user.isEmpty())
            throw new IllegalArgumentException("Nom d'utilisateur vide.");
        if (ADMIN_USERNAME.equalsIgnoreCase(user) || trouverAbonne(user) != null)
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà pris.");
        if (email == null || email.isEmpty())
            throw new IllegalArgumentException("Email vide.");
        if (mdp == null || mdp.isEmpty())
            throw new IllegalArgumentException("Mot de passe vide.");
        if (!mdp.equals(confirmation))
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");

        abonnes.add(new Abonne(user, mdp, email));
    }

    public void deconnecter() {
        abonneCourant = null;
        estAdmin = false;
        ecoutesVisiteur = 0;
    }

    public void entrerModeVisiteur() {
        abonneCourant = null;
        estAdmin = false;
        ecoutesVisiteur = 0;
    }

    // ======================================================
    // RECHERCHE & CONSULTATION CATALOGUE
    // ======================================================

    public List<Morceau> rechercherMorceaux(String query) {
        return catalogue.rechercherMorceaux(query);
    }

    public List<Album> rechercherAlbums(String query) {
        return catalogue.rechercherAlbums(query);
    }

    public List<Artiste> rechercherArtistes(String query) {
        return catalogue.rechercherArtistes(query);
    }

    public List<Groupe> rechercherGroupes(String query) {
        return catalogue.rechercherGroupes(query);
    }

    public List<Morceau> getTousLesMorceaux()    { return catalogue.getMorceaux(); }
    public List<Album>   getTousLesAlbums()      { return catalogue.getAlbums(); }
    public List<Artiste> getTousLesArtistes()    { return catalogue.getArtistes(); }
    public List<Groupe>  getTousLesGroupes()     { return catalogue.getGroupes(); }

    public List<Morceau> getMorceauxParGenre(String genre) {
        return catalogue.getMorceauxParGenre(genre);
    }

    // ======================================================
    // ÉCOUTE
    // ======================================================

    /**
     * Tente de démarrer l'écoute d'un morceau.
     * @throws IllegalStateException si limite visiteur atteinte
     */
    public void ecouterMorceau(Morceau m) throws IllegalStateException {
        if (abonneCourant == null && !estAdmin) {
            // Mode visiteur
            if (ecoutesVisiteur >= MAX_ECOUTES_VISITEUR) {
                throw new IllegalStateException(
                        "Limite de " + MAX_ECOUTES_VISITEUR
                                + " écoutes atteinte. Créez un compte pour écouter sans limite !");
            }
            ecoutesVisiteur++;
        }
        m.incrementerEcoutes();
        if (abonneCourant != null) {
            abonneCourant.ajouterAuHistorique(m);
        }
    }

    public int getEcoutesRestantesVisiteur() {
        return MAX_ECOUTES_VISITEUR - ecoutesVisiteur;
    }

    // ======================================================
    // PLAYLISTS (ABONNÉ)
    // ======================================================

    public List<Playlist> getPlaylistsAbonne() {
        return abonneCourant != null ? abonneCourant.getPlaylists() : new ArrayList<>();
    }

    public void creerPlaylist(String nom) throws IllegalArgumentException {
        verifierAbonneConnecte();
        if (nom == null || nom.isEmpty())
            throw new IllegalArgumentException("Nom de playlist vide.");
        if (abonneCourant.trouverPlaylist(nom) != null)
            throw new IllegalArgumentException("Une playlist avec ce nom existe déjà.");
        abonneCourant.ajouterPlaylist(new Playlist(nom, abonneCourant.getUsername()));
    }

    public void renommerPlaylist(Playlist p, String nouveauNom)
            throws IllegalArgumentException {
        if (nouveauNom == null || nouveauNom.isEmpty())
            throw new IllegalArgumentException("Nouveau nom vide.");
        p.setNom(nouveauNom);
    }

    public void supprimerPlaylist(Playlist p) {
        verifierAbonneConnecte();
        abonneCourant.supprimerPlaylist(p.getNom());
    }

    public void ajouterMorceauAPlaylist(Playlist p, Morceau m)
            throws IllegalArgumentException {
        p.ajouterMorceau(m); // lève IllegalArgumentException si déjà présent
    }

    public void retirerMorceauDePlaylist(Playlist p, Morceau m) {
        p.retirerMorceau(m);
    }

    // ======================================================
    // HISTORIQUE
    // ======================================================

    public List<String> getHistorique() {
        return abonneCourant != null ? abonneCourant.getHistorique() : new ArrayList<>();
    }

    // ======================================================
    // AVIS
    // ======================================================

    public void ajouterOuModifierAvis(Morceau m, int note, String commentaire)
            throws IllegalArgumentException {
        verifierAbonneConnecte();
        if (note < 1 || note > 5)
            throw new IllegalArgumentException("La note doit être entre 1 et 5.");
        Avis existant = m.getAvisDe(abonneCourant.getUsername());
        if (existant != null) {
            existant.setNote(note);
            existant.setCommentaire(commentaire);
        } else {
            m.ajouterAvis(new Avis(abonneCourant.getUsername(), note, commentaire));
        }
    }

    public void supprimerMonAvis(Morceau m) {
        verifierAbonneConnecte();
        m.supprimerAvis(abonneCourant.getUsername());
    }

    // ======================================================
    // ADMIN - GESTION CATALOGUE
    // ======================================================

    public void ajouterMorceau(String titre, int dureeSecondes, String genre,
                               int annee, MusicienBase musicien)
            throws IllegalArgumentException {
        verifierAdmin();
        if (catalogue.trouverMorceauParTitre(titre) != null)
            throw new IllegalArgumentException("Un morceau avec ce titre existe déjà.");
        catalogue.ajouterMorceau(new Morceau(titre, dureeSecondes, genre, annee, musicien));
    }

    public void ajouterAlbum(String titre, int annee, MusicienBase musicien, String type)
            throws IllegalArgumentException {
        verifierAdmin();
        if (catalogue.trouverAlbumParTitre(titre) != null)
            throw new IllegalArgumentException("Un album avec ce titre existe déjà.");
        catalogue.ajouterAlbum(new Album(titre, annee, musicien, type));
    }

    public void ajouterArtiste(String prenom, String nom, String bio) {
        verifierAdmin();
        Artiste a = new Artiste(prenom, nom);
        if (bio != null && !bio.isEmpty()) a.setBiographie(bio);
        catalogue.ajouterArtiste(a);
    }

    public void ajouterGroupe(String nom, String bio) {
        verifierAdmin();
        Groupe g = new Groupe(nom);
        if (bio != null && !bio.isEmpty()) g.setBiographie(bio);
        catalogue.ajouterGroupe(g);
    }

    public void supprimerMorceau(Morceau m)   { verifierAdmin(); catalogue.supprimerMorceau(m); }
    public void supprimerAlbum(Album a)       { verifierAdmin(); catalogue.supprimerAlbum(a); }
    public void supprimerArtiste(Artiste a)   { verifierAdmin(); catalogue.supprimerArtiste(a); }
    public void supprimerGroupe(Groupe g)     { verifierAdmin(); catalogue.supprimerGroupe(g); }

    // ======================================================
    // ADMIN - GESTION ABONNÉS
    // ======================================================

    public List<Abonne> getTousLesAbonnes() {
        verifierAdmin();
        return abonnes;
    }

    public void suspendreAbonne(Abonne a) {
        verifierAdmin();
        a.setSuspendu(true);
    }

    public void reactiverAbonne(Abonne a) {
        verifierAdmin();
        a.setSuspendu(false);
    }

    public void supprimerAbonne(Abonne a) {
        verifierAdmin();
        abonnes.remove(a);
    }

    // ======================================================
    // STATISTIQUES
    // ======================================================

    public int getNombreAbonnes()  { return abonnes.size(); }
    public int getNombreMorceaux() { return catalogue.getMorceaux().size(); }
    public int getNombreAlbums()   { return catalogue.getAlbums().size(); }
    public int getNombreArtistes() { return catalogue.getArtistes().size(); }
    public int getNombreGroupes()  { return catalogue.getGroupes().size(); }

    public int getNombreTotalEcoutes() {
        return catalogue.getMorceaux().stream()
                .mapToInt(Morceau::getNombreEcoutes).sum();
    }

    // ======================================================
    // GETTERS SESSION
    // ======================================================

    public Abonne getAbonneCourant() { return abonneCourant; }
    public boolean estAdmin()        { return estAdmin; }
    public boolean estConnecte()     { return abonneCourant != null || estAdmin; }

    // ======================================================
    // UTILITAIRES PRIVÉS
    // ======================================================

    private Abonne trouverAbonne(String username) {
        return abonnes.stream()
                .filter(a -> a.getUsername().equalsIgnoreCase(username))
                .findFirst().orElse(null);
    }

    private void verifierAbonneConnecte() {
        if (abonneCourant == null)
            throw new IllegalStateException("Aucun abonné connecté.");
    }

    private void verifierAdmin() {
        if (!estAdmin)
            throw new IllegalStateException("Droits administrateur requis.");
    }
}
