package javazic.controller;

import javazic.model.*;
import javazic.view.ConsoleView;

import java.util.ArrayList;
import java.util.List;

/**
 * Contrôleur principal : orchestre la navigation entre les menus,
 * appelle les méthodes du modèle et demande à la vue d'afficher les résultats.
 */
public class Controller {

    // Identifiants admin codés en dur (compte unique non modifiable)
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private Catalogue catalogue;
    private List<Abonne> abonnes;
    private final ConsoleView vue;

    public Controller() {
        this.vue = new ConsoleView();
        chargerDonnees();
    }

    // ======================================================
    // DÉMARRAGE / ARRÊT
    // ======================================================

    private void chargerDonnees() {
        AppData data = DataManager.charger();
        if (data != null) {
            catalogue = data.catalogue;
            abonnes   = data.abonnes;
            vue.afficherSucces("Données chargées.");
        } else {
            catalogue = DataManager.creerCatalogueDemo();
            abonnes   = new ArrayList<>();
            vue.afficherMessage("Premier lancement — catalogue de démonstration chargé.");
        }
    }

    private void sauvegarderDonnees() {
        DataManager.sauvegarder(catalogue, abonnes);
        vue.afficherSucces("Données sauvegardées.");
    }

    /** Point d'entrée principal. */
    public void run() {
        boolean continuer = true;
        while (continuer) {
            vue.afficherMenuPrincipal();
            switch (vue.lireChoix()) {
                case 1: connecterAdmin();    break;
                case 2: connecterAbonne();   break;
                case 3: creerCompte();       break;
                case 4: modeVisiteur();      break;
                case 5: continuer = false;   break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
        sauvegarderDonnees();
        vue.afficherMessage("Au revoir !");
        vue.fermer();
    }

    // ======================================================
    // AUTHENTIFICATION
    // ======================================================

    private void connecterAdmin() {
        String user = vue.lireLigne("Nom d'utilisateur : ");
        String mdp  = vue.lireLigne("Mot de passe      : ");
        if (ADMIN_USERNAME.equals(user) && ADMIN_PASSWORD.equals(mdp)) {
            vue.afficherSucces("Connexion administrateur réussie.");
            menuAdmin();
        } else {
            vue.afficherErreur("Identifiants administrateur incorrects.");
        }
    }

    private void connecterAbonne() {
        String user = vue.lireLigne("Nom d'utilisateur : ");
        String mdp  = vue.lireLigne("Mot de passe      : ");
        Abonne abonne = trouverAbonne(user);
        if (abonne == null) {
            vue.afficherErreur("Compte introuvable.");
        } else if (!abonne.verifierMotDePasse(mdp)) {
            vue.afficherErreur("Mot de passe incorrect.");
        } else if (abonne.isSuspendu()) {
            vue.afficherErreur("Votre compte est suspendu. Contactez un administrateur.");
        } else {
            vue.afficherSucces("Connexion réussie !");
            menuAbonne(abonne);
        }
    }

    private void creerCompte() {
        String user = vue.lireLigne("Nom d'utilisateur : ");
        if (user.isEmpty()) { vue.afficherErreur("Nom vide."); return; }
        if (ADMIN_USERNAME.equalsIgnoreCase(user) || trouverAbonne(user) != null) {
            vue.afficherErreur("Ce nom d'utilisateur est déjà pris.");
            return;
        }
        String email = vue.lireLigne("Email             : ");
        if (email.isEmpty()) { vue.afficherErreur("Email vide."); return; }
        String mdp  = vue.lireLigne("Mot de passe      : ");
        if (mdp.isEmpty()) { vue.afficherErreur("Mot de passe vide."); return; }
        String conf = vue.lireLigne("Confirmer MDP     : ");
        if (!mdp.equals(conf)) { vue.afficherErreur("Les mots de passe ne correspondent pas."); return; }
        abonnes.add(new Abonne(user, mdp, email));
        vue.afficherSucces("Compte créé ! Vous pouvez maintenant vous connecter.");
    }

    // ======================================================
    // MODE VISITEUR (5 écoutes max par session)
    // ======================================================

    private void modeVisiteur() {
        int ecoutesFaites = 0;
        final int MAX = 5;
        boolean continuer = true;
        while (continuer) {
            vue.afficherMenuVisiteur(MAX - ecoutesFaites);
            switch (vue.lireChoix()) {
                case 1: menuRecherche(null); break;
                case 2: menuParcourir(null); break;
                case 3:
                    if (ecoutesFaites >= MAX) {
                        vue.afficherErreur("Limite de " + MAX
                            + " écoutes atteinte. Créez un compte pour écouter sans limite !");
                    } else {
                        boolean ok = menuEcoute(null);
                        if (ok) ecoutesFaites++;
                    }
                    break;
                case 4: continuer = false; break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    // ======================================================
    // MENU ABONNÉ
    // ======================================================

    private void menuAbonne(Abonne abonne) {
        boolean connecte = true;
        while (connecte) {
            vue.afficherMenuAbonne(abonne.getUsername());
            switch (vue.lireChoix()) {
                case 1: menuRechercheOuParcourir(abonne); break;
                case 2: menuEcoute(abonne); break;
                case 3: menuPlaylists(abonne); break;
                case 4: vue.afficherHistorique(abonne.getHistorique()); break;
                case 5: menuAvis(abonne); break;
                case 6: connecte = false; vue.afficherMessage("Déconnexion."); break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    // ======================================================
    // MENU ADMIN
    // ======================================================

    private void menuAdmin() {
        boolean connecte = true;
        while (connecte) {
            vue.afficherMenuAdmin();
            switch (vue.lireChoix()) {
                case 1: menuGestionCatalogue(); break;
                case 2: menuGestionAbonnes();   break;
                case 3: vue.afficherStatistiques(catalogue, abonnes); break;
                case 4: connecte = false; vue.afficherMessage("Déconnexion admin."); break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    // ======================================================
    // RECHERCHE & PARCOURIR
    // ======================================================

    private void menuRechercheOuParcourir(Abonne abonne) {
        boolean retour = false;
        while (!retour) {
            // Petit menu combiné
            System.out.println("--------------------------------------------------");
            System.out.println("  1. Rechercher   2. Parcourir   3. Retour");
            System.out.println("--------------------------------------------------");
            System.out.print("Votre choix : ");
            switch (vue.lireChoix()) {
                case 1: menuRecherche(abonne); break;
                case 2: menuParcourir(abonne); break;
                case 3: retour = true; break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    private void menuRecherche(Abonne abonne) {
        boolean retour = false;
        while (!retour) {
            vue.afficherMenuRecherche();
            switch (vue.lireChoix()) {
                case 1: rechercherEtSelectionnerMorceau(abonne); break;
                case 2: rechercherEtSelectionnerAlbum(abonne);   break;
                case 3: rechercherEtSelectionnerArtiste(abonne); break;
                case 4: rechercherEtSelectionnerGroupe(abonne);  break;
                case 5: retour = true; break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    private void rechercherEtSelectionnerMorceau(Abonne abonne) {
        String q = vue.lireLigne("Titre recherché : ");
        List<Morceau> res = catalogue.rechercherMorceaux(q);
        vue.afficherListeMorceaux(res, "Résultats");
        if (!res.isEmpty()) {
            int c = vue.lireChoixListe(res.size());
            if (c > 0) naviguermorceau(res.get(c - 1), abonne);
        }
    }

    private void rechercherEtSelectionnerAlbum(Abonne abonne) {
        String q = vue.lireLigne("Titre recherché : ");
        List<Album> res = catalogue.rechercherAlbums(q);
        vue.afficherListeAlbums(res, "Résultats");
        if (!res.isEmpty()) {
            int c = vue.lireChoixListe(res.size());
            if (c > 0) naviguerAlbum(res.get(c - 1), abonne);
        }
    }

    private void rechercherEtSelectionnerArtiste(Abonne abonne) {
        String q = vue.lireLigne("Nom recherché : ");
        List<Artiste> res = catalogue.rechercherArtistes(q);
        vue.afficherListeArtistes(res, "Résultats");
        if (!res.isEmpty()) {
            int c = vue.lireChoixListe(res.size());
            if (c > 0) naviguerArtiste(res.get(c - 1), abonne);
        }
    }

    private void rechercherEtSelectionnerGroupe(Abonne abonne) {
        String q = vue.lireLigne("Nom recherché : ");
        List<Groupe> res = catalogue.rechercherGroupes(q);
        vue.afficherListeGroupes(res, "Résultats");
        if (!res.isEmpty()) {
            int c = vue.lireChoixListe(res.size());
            if (c > 0) naviguerGroupe(res.get(c - 1), abonne);
        }
    }

    // --- Navigation ergonomique dans le catalogue ---

    private void naviguermorceau(Morceau m, Abonne abonne) {
        vue.afficherMorceau(m);
        System.out.println("  1. Voir l'artiste/groupe");
        if (!m.getAlbums().isEmpty()) System.out.println("  2. Voir les albums");
        System.out.println("  0. Retour");
        System.out.print("Votre choix : ");
        int c = vue.lireChoix();
        if (c == 1) {
            naviguerMusicien(m.getMusicien(), abonne);
        } else if (c == 2 && !m.getAlbums().isEmpty()) {
            vue.afficherListeAlbums(m.getAlbums(), "Albums contenant " + m.getTitre());
            int sel = vue.lireChoixListe(m.getAlbums().size());
            if (sel > 0) naviguerAlbum(m.getAlbums().get(sel - 1), abonne);
        }
    }

    private void naviguerAlbum(Album a, Abonne abonne) {
        vue.afficherAlbum(a);
        System.out.println("  1. Sélectionner un morceau");
        System.out.println("  2. Voir l'artiste/groupe");
        System.out.println("  0. Retour");
        System.out.print("Votre choix : ");
        int c = vue.lireChoix();
        if (c == 1 && !a.getMorceaux().isEmpty()) {
            int sel = vue.lireChoixListe(a.getMorceaux().size());
            if (sel > 0) naviguermorceau(a.getMorceaux().get(sel - 1), abonne);
        } else if (c == 2) {
            naviguerMusicien(a.getMusicien(), abonne);
        }
    }

    private void naviguerMusicien(MusicienBase mb, Abonne abonne) {
        if (mb instanceof Artiste) naviguerArtiste((Artiste) mb, abonne);
        else if (mb instanceof Groupe) naviguerGroupe((Groupe) mb, abonne);
    }

    private void naviguerArtiste(Artiste a, Abonne abonne) {
        vue.afficherArtiste(a);
        System.out.println("  1. Voir les albums");
        if (a.getGroupe() != null) System.out.println("  2. Voir le groupe");
        System.out.println("  0. Retour");
        System.out.print("Votre choix : ");
        int c = vue.lireChoix();
        if (c == 1 && !a.getAlbums().isEmpty()) {
            vue.afficherListeAlbums(a.getAlbums(), "Albums de " + a.getNomComplet());
            int sel = vue.lireChoixListe(a.getAlbums().size());
            if (sel > 0) naviguerAlbum(a.getAlbums().get(sel - 1), abonne);
        } else if (c == 2 && a.getGroupe() != null) {
            naviguerGroupe(a.getGroupe(), abonne);
        }
    }

    private void naviguerGroupe(Groupe g, Abonne abonne) {
        vue.afficherGroupe(g);
        System.out.println("  1. Voir les albums");
        System.out.println("  2. Voir les membres");
        System.out.println("  0. Retour");
        System.out.print("Votre choix : ");
        int c = vue.lireChoix();
        if (c == 1 && !g.getAlbums().isEmpty()) {
            vue.afficherListeAlbums(g.getAlbums(), "Albums de " + g.getNom());
            int sel = vue.lireChoixListe(g.getAlbums().size());
            if (sel > 0) naviguerAlbum(g.getAlbums().get(sel - 1), abonne);
        } else if (c == 2 && !g.getMembres().isEmpty()) {
            vue.afficherListeArtistes(g.getMembres(), "Membres de " + g.getNom());
            int sel = vue.lireChoixListe(g.getMembres().size());
            if (sel > 0) naviguerArtiste(g.getMembres().get(sel - 1), abonne);
        }
    }

    private void menuParcourir(Abonne abonne) {
        boolean retour = false;
        while (!retour) {
            vue.afficherMenuParcourir();
            switch (vue.lireChoix()) {
                case 1:
                    vue.afficherListeMorceaux(catalogue.getMorceaux(), "Tous les morceaux");
                    if (!catalogue.getMorceaux().isEmpty()) {
                        int c = vue.lireChoixListe(catalogue.getMorceaux().size());
                        if (c > 0) naviguermorceau(catalogue.getMorceaux().get(c - 1), abonne);
                    }
                    break;
                case 2:
                    vue.afficherListeAlbums(catalogue.getAlbums(), "Tous les albums");
                    if (!catalogue.getAlbums().isEmpty()) {
                        int c = vue.lireChoixListe(catalogue.getAlbums().size());
                        if (c > 0) naviguerAlbum(catalogue.getAlbums().get(c - 1), abonne);
                    }
                    break;
                case 3:
                    vue.afficherListeArtistes(catalogue.getArtistes(), "Tous les artistes");
                    if (!catalogue.getArtistes().isEmpty()) {
                        int c = vue.lireChoixListe(catalogue.getArtistes().size());
                        if (c > 0) naviguerArtiste(catalogue.getArtistes().get(c - 1), abonne);
                    }
                    break;
                case 4:
                    vue.afficherListeGroupes(catalogue.getGroupes(), "Tous les groupes");
                    if (!catalogue.getGroupes().isEmpty()) {
                        int c = vue.lireChoixListe(catalogue.getGroupes().size());
                        if (c > 0) naviguerGroupe(catalogue.getGroupes().get(c - 1), abonne);
                    }
                    break;
                case 5:
                    String genre = vue.lireLigne("Genre : ");
                    List<Morceau> parGenre = catalogue.getMorceauxParGenre(genre);
                    vue.afficherListeMorceaux(parGenre, "Morceaux - " + genre);
                    if (!parGenre.isEmpty()) {
                        int c = vue.lireChoixListe(parGenre.size());
                        if (c > 0) naviguermorceau(parGenre.get(c - 1), abonne);
                    }
                    break;
                case 6: retour = true; break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    // ======================================================
    // ÉCOUTE
    // ======================================================

    /** @return true si un morceau a été écouté. */
    private boolean menuEcoute(Abonne abonne) {
        if (catalogue.getMorceaux().isEmpty()) {
            vue.afficherErreur("Le catalogue est vide.");
            return false;
        }
        vue.afficherListeMorceaux(catalogue.getMorceaux(), "Choisissez un morceau");
        int c = vue.lireChoixListe(catalogue.getMorceaux().size());
        if (c <= 0) return false;
        Morceau m = catalogue.getMorceaux().get(c - 1);
        vue.simulerEcoute(m);
        m.incrementerEcoutes();
        if (abonne != null) abonne.ajouterAuHistorique(m);
        return true;
    }

    // ======================================================
    // PLAYLISTS
    // ======================================================

    private void menuPlaylists(Abonne abonne) {
        boolean retour = false;
        while (!retour) {
            vue.afficherMenuPlaylists();
            switch (vue.lireChoix()) {
                case 1: listerPlaylists(abonne);  break;
                case 2: creerPlaylist(abonne);    break;
                case 3: choisirEtGererPlaylist(abonne); break;
                case 4: retour = true; break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    private void listerPlaylists(Abonne abonne) {
        if (abonne.getPlaylists().isEmpty()) {
            vue.afficherMessage("Vous n'avez aucune playlist.");
            return;
        }
        for (int i = 0; i < abonne.getPlaylists().size(); i++) {
            System.out.printf("  %2d. %s%n", i + 1, abonne.getPlaylists().get(i));
        }
    }

    private void creerPlaylist(Abonne abonne) {
        String nom = vue.lireLigne("Nom de la playlist : ");
        if (nom.isEmpty()) { vue.afficherErreur("Nom vide."); return; }
        if (abonne.trouverPlaylist(nom) != null) {
            vue.afficherErreur("Une playlist avec ce nom existe déjà.");
            return;
        }
        abonne.ajouterPlaylist(new Playlist(nom, abonne.getUsername()));
        vue.afficherSucces("Playlist \"" + nom + "\" créée.");
    }

    private void choisirEtGererPlaylist(Abonne abonne) {
        if (abonne.getPlaylists().isEmpty()) {
            vue.afficherMessage("Aucune playlist.");
            return;
        }
        listerPlaylists(abonne);
        int idx = vue.lireChoixListe(abonne.getPlaylists().size());
        if (idx <= 0) return;
        gererPlaylist(abonne, abonne.getPlaylists().get(idx - 1));
    }

    private void gererPlaylist(Abonne abonne, Playlist p) {
        boolean retour = false;
        while (!retour) {
            vue.afficherMenuGestionPlaylist(p.getNom());
            switch (vue.lireChoix()) {
                case 1: vue.afficherPlaylist(p); break;
                case 2: ajouterMorceauAPlaylist(p); break;
                case 3: retirerMorceauDePlaylist(p); break;
                case 4:
                    String nv = vue.lireLigne("Nouveau nom : ");
                    if (!nv.isEmpty()) { p.setNom(nv); vue.afficherSucces("Playlist renommée."); }
                    break;
                case 5:
                    String conf = vue.lireLigne("Confirmer la suppression ? (oui) : ");
                    if ("oui".equalsIgnoreCase(conf)) {
                        abonne.supprimerPlaylist(p.getNom());
                        vue.afficherSucces("Playlist supprimée.");
                        retour = true;
                    }
                    break;
                case 6: retour = true; break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    private void ajouterMorceauAPlaylist(Playlist p) {
        String q = vue.lireLigne("Rechercher un morceau à ajouter : ");
        List<Morceau> res = catalogue.rechercherMorceaux(q);
        vue.afficherListeMorceaux(res, "Résultats");
        if (res.isEmpty()) return;
        int c = vue.lireChoixListe(res.size());
        if (c <= 0) return;
        try {
            p.ajouterMorceau(res.get(c - 1));
            vue.afficherSucces("Morceau ajouté à la playlist.");
        } catch (IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void retirerMorceauDePlaylist(Playlist p) {
        if (p.getMorceaux().isEmpty()) { vue.afficherMessage("Playlist vide."); return; }
        vue.afficherPlaylist(p);
        int c = vue.lireChoixListe(p.getMorceaux().size());
        if (c <= 0) return;
        Morceau m = p.getMorceaux().get(c - 1);
        p.retirerMorceau(m);
        vue.afficherSucces("\"" + m.getTitre() + "\" retiré de la playlist.");
    }

    // ======================================================
    // AVIS (fonctionnalité supplémentaire)
    // ======================================================

    private void menuAvis(Abonne abonne) {
        if (catalogue.getMorceaux().isEmpty()) { vue.afficherErreur("Catalogue vide."); return; }
        vue.afficherListeMorceaux(catalogue.getMorceaux(), "Choisissez un morceau");
        int c = vue.lireChoixListe(catalogue.getMorceaux().size());
        if (c <= 0) return;
        Morceau m = catalogue.getMorceaux().get(c - 1);

        boolean retour = false;
        while (!retour) {
            boolean aDejaUnAvis = m.getAvisDe(abonne.getUsername()) != null;
            vue.afficherMenuAvis(m.getTitre(), aDejaUnAvis);
            int choix = vue.lireChoix();
            switch (choix) {
                case 1:
                    vue.afficherAvis(m.getAvis());
                    break;
                case 2:
                    int note = vue.lireEntier("Note (1-5) : ", 1, 5);
                    String comm = vue.lireLigne("Commentaire (optionnel, Entrée pour passer) : ");
                    Avis existant = m.getAvisDe(abonne.getUsername());
                    if (existant != null) {
                        existant.setNote(note);
                        existant.setCommentaire(comm);
                        vue.afficherSucces("Avis modifié.");
                    } else {
                        m.ajouterAvis(new Avis(abonne.getUsername(), note, comm));
                        vue.afficherSucces("Avis ajouté.");
                    }
                    break;
                case 3:
                    if (aDejaUnAvis) {
                        m.supprimerAvis(abonne.getUsername());
                        vue.afficherSucces("Avis supprimé.");
                    } else {
                        vue.afficherErreur("Choix invalide.");
                    }
                    break;
                case 0: retour = true; break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    // ======================================================
    // GESTION CATALOGUE (ADMIN)
    // ======================================================

    private void menuGestionCatalogue() {
        boolean retour = false;
        while (!retour) {
            vue.afficherMenuGestionCatalogue();
            switch (vue.lireChoix()) {
                case 1: ajouterMorceau();   break;
                case 2: ajouterAlbum();     break;
                case 3: ajouterArtiste();   break;
                case 4: ajouterGroupe();    break;
                case 5: supprimerMorceau(); break;
                case 6: supprimerAlbum();   break;
                case 7: supprimerArtiste(); break;
                case 8: supprimerGroupe();  break;
                case 9: retour = true;      break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    private void ajouterMorceau() {
        String titre = vue.lireLigne("Titre : ");
        if (titre.isEmpty()) { vue.afficherErreur("Titre vide."); return; }
        if (catalogue.trouverMorceauParTitre(titre) != null) {
            vue.afficherErreur("Un morceau avec ce titre existe déjà.");
            return;
        }
        MusicienBase musicien = choisirMusicien();
        if (musicien == null) return;
        String dureeStr = vue.lireLigne("Durée (mm:ss, ex: 3:45) : ");
        int duree = parseDuree(dureeStr);
        String genre = vue.lireLigne("Genre : ");
        int annee = vue.lireEntier("Année : ", 1900, 2100);
        catalogue.ajouterMorceau(new Morceau(titre, duree, genre, annee, musicien));
        vue.afficherSucces("Morceau \"" + titre + "\" ajouté.");
    }

    private void ajouterAlbum() {
        String titre = vue.lireLigne("Titre de l'album : ");
        if (titre.isEmpty()) { vue.afficherErreur("Titre vide."); return; }
        if (catalogue.trouverAlbumParTitre(titre) != null) {
            vue.afficherErreur("Un album avec ce titre existe déjà.");
            return;
        }
        MusicienBase musicien = choisirMusicien();
        if (musicien == null) return;
        int annee = vue.lireEntier("Année : ", 1900, 2100);
        System.out.println("  Type : 1. Studio   2. Live   3. Compilation");
        int t = vue.lireEntier("  Choix : ", 1, 3);
        String type = t == 1 ? "Studio" : t == 2 ? "Live" : "Compilation";
        Album a = new Album(titre, annee, musicien, type);
        catalogue.ajouterAlbum(a);
        vue.afficherSucces("Album \"" + titre + "\" ajouté.");
        // Proposer d'ajouter des morceaux
        String rep = vue.lireLigne("Ajouter des morceaux à cet album maintenant ? (oui) : ");
        if ("oui".equalsIgnoreCase(rep)) {
            ajouterMorceauxAAlbum(a);
        }
    }

    private void ajouterMorceauxAAlbum(Album album) {
        boolean continuer = true;
        while (continuer) {
            if (catalogue.getMorceaux().isEmpty()) {
                vue.afficherMessage("Aucun morceau dans le catalogue.");
                return;
            }
            vue.afficherListeMorceaux(catalogue.getMorceaux(), "Morceaux disponibles");
            int c = vue.lireChoixListe(catalogue.getMorceaux().size());
            if (c <= 0) break;
            Morceau m = catalogue.getMorceaux().get(c - 1);
            album.ajouterMorceau(m);
            vue.afficherSucces("\"" + m.getTitre() + "\" ajouté à l'album.");
            String rep = vue.lireLigne("Ajouter un autre morceau ? (oui) : ");
            continuer = "oui".equalsIgnoreCase(rep);
        }
    }

    private void ajouterArtiste() {
        String prenom = vue.lireLigne("Prénom : ");
        String nom    = vue.lireLigne("Nom    : ");
        if (nom.isEmpty()) { vue.afficherErreur("Nom vide."); return; }
        Artiste a = new Artiste(prenom, nom);
        String bio = vue.lireLigne("Biographie (optionnel) : ");
        if (!bio.isEmpty()) a.setBiographie(bio);
        catalogue.ajouterArtiste(a);
        vue.afficherSucces("Artiste " + a.getNomComplet() + " ajouté.");
    }

    private void ajouterGroupe() {
        String nom = vue.lireLigne("Nom du groupe : ");
        if (nom.isEmpty()) { vue.afficherErreur("Nom vide."); return; }
        Groupe g = new Groupe(nom);
        String bio = vue.lireLigne("Biographie (optionnel) : ");
        if (!bio.isEmpty()) g.setBiographie(bio);
        catalogue.ajouterGroupe(g);
        vue.afficherSucces("Groupe \"" + nom + "\" ajouté.");
    }

    private void supprimerMorceau() {
        vue.afficherListeMorceaux(catalogue.getMorceaux(), "Morceaux");
        if (catalogue.getMorceaux().isEmpty()) return;
        int c = vue.lireChoixListe(catalogue.getMorceaux().size());
        if (c <= 0) return;
        Morceau m = catalogue.getMorceaux().get(c - 1);
        String conf = vue.lireLigne("Supprimer \"" + m.getTitre() + "\" ? (oui) : ");
        if ("oui".equalsIgnoreCase(conf)) {
            catalogue.supprimerMorceau(m);
            vue.afficherSucces("Morceau supprimé.");
        }
    }

    private void supprimerAlbum() {
        vue.afficherListeAlbums(catalogue.getAlbums(), "Albums");
        if (catalogue.getAlbums().isEmpty()) return;
        int c = vue.lireChoixListe(catalogue.getAlbums().size());
        if (c <= 0) return;
        Album a = catalogue.getAlbums().get(c - 1);
        String conf = vue.lireLigne("Supprimer \"" + a.getTitre() + "\" ? (oui) : ");
        if ("oui".equalsIgnoreCase(conf)) {
            catalogue.supprimerAlbum(a);
            vue.afficherSucces("Album supprimé.");
        }
    }

    private void supprimerArtiste() {
        vue.afficherListeArtistes(catalogue.getArtistes(), "Artistes");
        if (catalogue.getArtistes().isEmpty()) return;
        int c = vue.lireChoixListe(catalogue.getArtistes().size());
        if (c <= 0) return;
        Artiste a = catalogue.getArtistes().get(c - 1);
        String conf = vue.lireLigne("Supprimer " + a.getNomComplet() + " ? (oui) : ");
        if ("oui".equalsIgnoreCase(conf)) {
            catalogue.supprimerArtiste(a);
            vue.afficherSucces("Artiste supprimé.");
        }
    }

    private void supprimerGroupe() {
        vue.afficherListeGroupes(catalogue.getGroupes(), "Groupes");
        if (catalogue.getGroupes().isEmpty()) return;
        int c = vue.lireChoixListe(catalogue.getGroupes().size());
        if (c <= 0) return;
        Groupe g = catalogue.getGroupes().get(c - 1);
        String conf = vue.lireLigne("Supprimer \"" + g.getNom() + "\" ? (oui) : ");
        if ("oui".equalsIgnoreCase(conf)) {
            catalogue.supprimerGroupe(g);
            vue.afficherSucces("Groupe supprimé.");
        }
    }

    // ======================================================
    // GESTION ABONNÉS (ADMIN)
    // ======================================================

    private void menuGestionAbonnes() {
        boolean retour = false;
        while (!retour) {
            vue.afficherMenuGestionAbonnes();
            switch (vue.lireChoix()) {
                case 1: vue.afficherListeAbonnes(abonnes); break;
                case 2: suspendreOuReactiver(); break;
                case 3: supprimerCompte();      break;
                case 4: retour = true;          break;
                default: vue.afficherErreur("Choix invalide.");
            }
        }
    }

    private void suspendreOuReactiver() {
        if (abonnes.isEmpty()) { vue.afficherMessage("Aucun abonné."); return; }
        vue.afficherListeAbonnes(abonnes);
        int c = vue.lireChoixListe(abonnes.size());
        if (c <= 0) return;
        Abonne a = abonnes.get(c - 1);
        if (a.isSuspendu()) {
            a.setSuspendu(false);
            vue.afficherSucces("Compte de " + a.getUsername() + " réactivé.");
        } else {
            a.setSuspendu(true);
            vue.afficherSucces("Compte de " + a.getUsername() + " suspendu.");
        }
    }

    private void supprimerCompte() {
        if (abonnes.isEmpty()) { vue.afficherMessage("Aucun abonné."); return; }
        vue.afficherListeAbonnes(abonnes);
        int c = vue.lireChoixListe(abonnes.size());
        if (c <= 0) return;
        Abonne a = abonnes.get(c - 1);
        String conf = vue.lireLigne("Supprimer le compte de " + a.getUsername() + " ? (oui) : ");
        if ("oui".equalsIgnoreCase(conf)) {
            abonnes.remove(a);
            vue.afficherSucces("Compte supprimé.");
        }
    }

    // ======================================================
    // UTILITAIRES PRIVÉS
    // ======================================================

    private Abonne trouverAbonne(String username) {
        return abonnes.stream()
            .filter(a -> a.getUsername().equalsIgnoreCase(username))
            .findFirst().orElse(null);
    }

    /** Fait choisir entre un artiste ou un groupe du catalogue. */
    private MusicienBase choisirMusicien() {
        System.out.println("  Choisir un musicien :");
        System.out.println("  1. Artiste   2. Groupe   0. Annuler");
        System.out.print("  Votre choix : ");
        int c = vue.lireChoix();
        if (c == 1) {
            vue.afficherListeArtistes(catalogue.getArtistes(), "Artistes");
            if (catalogue.getArtistes().isEmpty()) return null;
            int sel = vue.lireChoixListe(catalogue.getArtistes().size());
            return sel > 0 ? catalogue.getArtistes().get(sel - 1) : null;
        } else if (c == 2) {
            vue.afficherListeGroupes(catalogue.getGroupes(), "Groupes");
            if (catalogue.getGroupes().isEmpty()) return null;
            int sel = vue.lireChoixListe(catalogue.getGroupes().size());
            return sel > 0 ? catalogue.getGroupes().get(sel - 1) : null;
        }
        return null;
    }

    /** Parse "mm:ss" ou un entier de secondes. Retourne 180 par défaut. */
    private int parseDuree(String s) {
        try {
            if (s.contains(":")) {
                String[] parts = s.split(":");
                return Integer.parseInt(parts[0].trim()) * 60
                     + Integer.parseInt(parts[1].trim());
            }
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 180;
        }
    }
}
