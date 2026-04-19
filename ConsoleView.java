package javazic.view;

import javazic.model.*;

import java.util.List;
import java.util.Scanner;

/**
 * Vue console : gère tout l'affichage et la lecture des entrées utilisateur.
 * Aucune logique métier ici — uniquement affichage et saisie.
 */
public class ConsoleView {

    private final Scanner scanner;

    public ConsoleView() {
        this.scanner = new Scanner(System.in);
    }

    // ======================================================
    // MENUS
    // ======================================================

    public void afficherMenuPrincipal() {
        sep();
        System.out.println("           ♪♫  JAVAZIC  ♫♪");
        sep();
        System.out.println("  1. Se connecter en tant qu'administrateur");
        System.out.println("  2. Se connecter en tant qu'abonné");
        System.out.println("  3. Créer un compte abonné");
        System.out.println("  4. Continuer en tant que visiteur");
        System.out.println("  5. Quitter");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuVisiteur(int ecoutesRestantes) {
        sep();
        System.out.println("  Menu Visiteur  [écoutes restantes : " + ecoutesRestantes + "/5]");
        sep();
        System.out.println("  1. Rechercher dans le catalogue");
        System.out.println("  2. Parcourir le catalogue");
        System.out.println("  3. Écouter un morceau");
        System.out.println("  4. Retour au menu principal");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuAbonne(String username) {
        sep();
        System.out.println("  Bienvenue, " + username + " !");
        sep();
        System.out.println("  1. Rechercher / Parcourir le catalogue");
        System.out.println("  2. Écouter un morceau");
        System.out.println("  3. Mes playlists");
        System.out.println("  4. Mon historique d'écoute");
        System.out.println("  5. Notes et avis");
        System.out.println("  6. Se déconnecter");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuAdmin() {
        sep();
        System.out.println("  Menu Administrateur");
        sep();
        System.out.println("  1. Gérer le catalogue");
        System.out.println("  2. Gérer les abonnés");
        System.out.println("  3. Statistiques");
        System.out.println("  4. Se déconnecter");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuRecherche() {
        sep();
        System.out.println("  Recherche dans le catalogue");
        sep();
        System.out.println("  1. Rechercher un morceau");
        System.out.println("  2. Rechercher un album");
        System.out.println("  3. Rechercher un artiste");
        System.out.println("  4. Rechercher un groupe");
        System.out.println("  5. Retour");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuParcourir() {
        sep();
        System.out.println("  Parcourir le catalogue");
        sep();
        System.out.println("  1. Tous les morceaux");
        System.out.println("  2. Tous les albums");
        System.out.println("  3. Tous les artistes");
        System.out.println("  4. Tous les groupes");
        System.out.println("  5. Morceaux par genre");
        System.out.println("  6. Retour");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuPlaylists() {
        sep();
        System.out.println("  Gestion des playlists");
        sep();
        System.out.println("  1. Voir mes playlists");
        System.out.println("  2. Créer une playlist");
        System.out.println("  3. Gérer une playlist");
        System.out.println("  4. Retour");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuGestionPlaylist(String nomPlaylist) {
        sep();
        System.out.println("  Playlist : " + nomPlaylist);
        sep();
        System.out.println("  1. Voir les morceaux");
        System.out.println("  2. Ajouter un morceau");
        System.out.println("  3. Retirer un morceau");
        System.out.println("  4. Renommer la playlist");
        System.out.println("  5. Supprimer la playlist");
        System.out.println("  6. Retour");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuGestionCatalogue() {
        sep();
        System.out.println("  Gestion du catalogue");
        sep();
        System.out.println("  -- Ajouter --");
        System.out.println("  1. Ajouter un morceau");
        System.out.println("  2. Ajouter un album");
        System.out.println("  3. Ajouter un artiste");
        System.out.println("  4. Ajouter un groupe");
        System.out.println("  -- Supprimer --");
        System.out.println("  5. Supprimer un morceau");
        System.out.println("  6. Supprimer un album");
        System.out.println("  7. Supprimer un artiste");
        System.out.println("  8. Supprimer un groupe");
        System.out.println("  9. Retour");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuGestionAbonnes() {
        sep();
        System.out.println("  Gestion des abonnés");
        sep();
        System.out.println("  1. Lister tous les abonnés");
        System.out.println("  2. Suspendre / Réactiver un compte");
        System.out.println("  3. Supprimer un compte");
        System.out.println("  4. Retour");
        sep();
        System.out.print("Votre choix : ");
    }

    public void afficherMenuAvis(String titreMorceau, boolean aDejaUnAvis) {
        sep();
        System.out.println("  Avis sur : " + titreMorceau);
        sep();
        System.out.println("  1. Voir tous les avis");
        System.out.println("  2. " + (aDejaUnAvis ? "Modifier mon avis" : "Ajouter un avis"));
        if (aDejaUnAvis) System.out.println("  3. Supprimer mon avis");
        System.out.println("  0. Retour");
        sep();
        System.out.print("Votre choix : ");
    }

    // ======================================================
    // AFFICHAGE D'OBJETS
    // ======================================================

    public void afficherMorceau(Morceau m) {
        sep();
        System.out.println("  Morceau : " + m.getTitre());
        sep();
        System.out.println("  Artiste/Groupe : " + m.getMusicien().getNom());
        System.out.println("  Durée          : " + m.getDureeFormatee());
        System.out.println("  Genre          : " + m.getGenre());
        System.out.println("  Année          : " + m.getAnnee());
        System.out.println("  Écoutes        : " + m.getNombreEcoutes());
        if (!m.getAvis().isEmpty()) {
            System.out.printf("  Note moyenne   : %.1f/5  (%d avis)%n",
                m.getNoteMoyenne(), m.getAvis().size());
        } else {
            System.out.println("  Note moyenne   : aucun avis");
        }
        if (!m.getAlbums().isEmpty()) {
            System.out.print("  Albums         : ");
            for (int i = 0; i < m.getAlbums().size(); i++) {
                System.out.print(m.getAlbums().get(i).getTitre());
                if (i < m.getAlbums().size() - 1) System.out.print(", ");
            }
            System.out.println();
        }
        sep();
    }

    public void afficherAlbum(Album a) {
        sep();
        System.out.println("  Album : " + a.getTitre() + "  (" + a.getAnnee() + ")");
        sep();
        System.out.println("  Artiste/Groupe : " + a.getMusicien().getNom());
        System.out.println("  Type           : " + a.getType());
        System.out.println("  Durée totale   : " + a.getDureeTotaleFormatee());
        System.out.println("  Morceaux (" + a.getMorceaux().size() + ") :");
        for (int i = 0; i < a.getMorceaux().size(); i++) {
            Morceau m = a.getMorceaux().get(i);
            System.out.printf("    %2d. %-30s [%s]%n", i + 1, m.getTitre(), m.getDureeFormatee());
        }
        sep();
    }

    public void afficherArtiste(Artiste a) {
        sep();
        System.out.println("  Artiste : " + a.getNomComplet());
        sep();
        if (!a.getBiographie().isEmpty())
            System.out.println("  Biographie : " + a.getBiographie());
        if (a.getGroupe() != null)
            System.out.println("  Groupe     : " + a.getGroupe().getNom());
        if (!a.getAlbums().isEmpty()) {
            System.out.println("  Albums (" + a.getAlbums().size() + ") :");
            a.getAlbums().forEach(al ->
                System.out.println("    - " + al.getTitre() + " (" + al.getAnnee() + ")"));
        }
        sep();
    }

    public void afficherGroupe(Groupe g) {
        sep();
        System.out.println("  Groupe : " + g.getNom());
        sep();
        if (!g.getBiographie().isEmpty())
            System.out.println("  Biographie : " + g.getBiographie());
        if (!g.getMembres().isEmpty()) {
            System.out.println("  Membres (" + g.getMembres().size() + ") :");
            g.getMembres().forEach(a ->
                System.out.println("    - " + a.getNomComplet()));
        }
        if (!g.getAlbums().isEmpty()) {
            System.out.println("  Albums (" + g.getAlbums().size() + ") :");
            g.getAlbums().forEach(al ->
                System.out.println("    - " + al.getTitre() + " (" + al.getAnnee() + ")"));
        }
        sep();
    }

    public void afficherPlaylist(Playlist p) {
        sep();
        System.out.println("  Playlist : " + p.getNom()
            + "  [" + p.getDureeTotaleFormatee() + "]");
        sep();
        if (p.getMorceaux().isEmpty()) {
            System.out.println("  (playlist vide)");
        } else {
            for (int i = 0; i < p.getMorceaux().size(); i++) {
                Morceau m = p.getMorceaux().get(i);
                System.out.printf("  %2d. %-28s - %-20s [%s]%n",
                    i + 1, m.getTitre(), m.getMusicien().getNom(), m.getDureeFormatee());
            }
        }
        sep();
    }

    // ======================================================
    // AFFICHAGE DE LISTES
    // ======================================================

    public void afficherListeMorceaux(List<Morceau> liste, String titre) {
        sep();
        System.out.println("  " + titre + "  (" + liste.size() + ")");
        sep();
        if (liste.isEmpty()) {
            System.out.println("  Aucun morceau trouvé.");
        } else {
            for (int i = 0; i < liste.size(); i++) {
                Morceau m = liste.get(i);
                System.out.printf("  %2d. %-28s - %-20s [%s]  (%d écoutes)%n",
                    i + 1, m.getTitre(), m.getMusicien().getNom(),
                    m.getDureeFormatee(), m.getNombreEcoutes());
            }
        }
        sep();
    }

    public void afficherListeAlbums(List<Album> liste, String titre) {
        sep();
        System.out.println("  " + titre + "  (" + liste.size() + ")");
        sep();
        if (liste.isEmpty()) {
            System.out.println("  Aucun album trouvé.");
        } else {
            for (int i = 0; i < liste.size(); i++) {
                Album a = liste.get(i);
                System.out.printf("  %2d. %-28s (%d)  - %-20s [%s]%n",
                    i + 1, a.getTitre(), a.getAnnee(), a.getMusicien().getNom(), a.getType());
            }
        }
        sep();
    }

    public void afficherListeArtistes(List<Artiste> liste, String titre) {
        sep();
        System.out.println("  " + titre + "  (" + liste.size() + ")");
        sep();
        if (liste.isEmpty()) {
            System.out.println("  Aucun artiste trouvé.");
        } else {
            for (int i = 0; i < liste.size(); i++) {
                System.out.printf("  %2d. %s%n", i + 1, liste.get(i).getNomComplet());
            }
        }
        sep();
    }

    public void afficherListeGroupes(List<Groupe> liste, String titre) {
        sep();
        System.out.println("  " + titre + "  (" + liste.size() + ")");
        sep();
        if (liste.isEmpty()) {
            System.out.println("  Aucun groupe trouvé.");
        } else {
            for (int i = 0; i < liste.size(); i++) {
                System.out.printf("  %2d. %s%n", i + 1, liste.get(i).getNom());
            }
        }
        sep();
    }

    public void afficherListeAbonnes(List<Abonne> liste) {
        sep();
        System.out.println("  Liste des abonnés  (" + liste.size() + ")");
        sep();
        if (liste.isEmpty()) {
            System.out.println("  Aucun abonné.");
        } else {
            for (int i = 0; i < liste.size(); i++) {
                Abonne a = liste.get(i);
                System.out.printf("  %2d. %-20s  %-30s  %s%n",
                    i + 1, a.getUsername(), a.getEmail(),
                    a.isSuspendu() ? "[SUSPENDU]" : "");
            }
        }
        sep();
    }

    public void afficherHistorique(List<String> historique) {
        sep();
        System.out.println("  Historique d'écoute");
        sep();
        if (historique.isEmpty()) {
            System.out.println("  Aucune écoute enregistrée.");
        } else {
            int max = Math.min(historique.size(), 20);
            for (int i = 0; i < max; i++) {
                System.out.println("  " + (i + 1) + ". " + historique.get(i));
            }
            if (historique.size() > 20)
                System.out.println("  ... et " + (historique.size() - 20) + " autres.");
        }
        sep();
    }

    public void afficherAvis(List<Avis> avisList) {
        sep();
        System.out.println("  Avis  (" + avisList.size() + ")");
        sep();
        if (avisList.isEmpty()) {
            System.out.println("  Aucun avis pour ce morceau.");
        } else {
            for (Avis a : avisList) {
                System.out.println("  " + a);
                System.out.println();
            }
        }
        sep();
    }

    public void afficherStatistiques(Catalogue catalogue, List<Abonne> abonnes) {
        sep();
        System.out.println("  Statistiques");
        sep();
        System.out.printf("  Abonnés enregistrés : %d%n", abonnes.size());
        System.out.printf("  Morceaux            : %d%n", catalogue.getNombreMorceaux());
        System.out.printf("  Albums              : %d%n", catalogue.getNombreAlbums());
        System.out.printf("  Artistes            : %d%n", catalogue.getNombreArtistes());
        System.out.printf("  Groupes             : %d%n", catalogue.getNombreGroupes());
        System.out.printf("  Total écoutes       : %d%n", catalogue.getNombreTotalEcoutes());
        System.out.println();

        List<Morceau> top = catalogue.getMorceauxPlusEcoutes(5);
        if (!top.isEmpty()) {
            System.out.println("  Top 5 morceaux les plus écoutés :");
            for (int i = 0; i < top.size(); i++) {
                Morceau m = top.get(i);
                System.out.printf("    %d. %-28s - %-20s (%d écoutes)%n",
                    i + 1, m.getTitre(), m.getMusicien().getNom(), m.getNombreEcoutes());
            }
        } else {
            System.out.println("  Aucune écoute enregistrée.");
        }
        sep();
    }

    // ======================================================
    // SIMULATION ÉCOUTE
    // ======================================================

    /** Simule la lecture d'un morceau avec une barre de progression. */
    public void simulerEcoute(Morceau m) {
        System.out.println("\n  ♪ Lecture : " + m.getTitre()
            + " - " + m.getMusicien().getNom()
            + "  [" + m.getDureeFormatee() + "]");
        System.out.print("  [");
        for (int i = 0; i < 25; i++) {
            System.out.print("=");
            try { Thread.sleep(80); } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("]  ♪ Fin\n");
    }

    // ======================================================
    // LECTURE DES ENTRÉES
    // ======================================================

    /** Lit un entier saisi par l'utilisateur. Retourne -1 si invalide. */
    public int lireChoix() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Affiche une invite et retourne la ligne saisie (sans espaces en bord). */
    public String lireLigne(String invite) {
        System.out.print(invite);
        return scanner.nextLine().trim();
    }

    /**
     * Lit un entier dans l'intervalle [min, max] en rebouclant jusqu'à valeur valide.
     */
    public int lireEntier(String invite, int min, int max) {
        while (true) {
            System.out.print(invite);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.println("  Veuillez entrer un nombre entre " + min + " et " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Entrée invalide.");
            }
        }
    }

    /**
     * Affiche "Sélectionnez (1-N) ou 0 pour annuler" et lit le choix.
     * Retourne -1 si la liste est vide.
     */
    public int lireChoixListe(int taille) {
        if (taille == 0) return -1;
        return lireEntier("  Sélectionnez (1-" + taille + ") ou 0 pour annuler : ", 0, taille);
    }

    // ======================================================
    // MESSAGES
    // ======================================================

    public void afficherMessage(String message) {
        System.out.println("  > " + message);
    }

    public void afficherErreur(String message) {
        System.out.println("  [ERREUR] " + message);
    }

    public void afficherSucces(String message) {
        System.out.println("  [OK] " + message);
    }

    public void fermer() {
        scanner.close();
    }

    // ======================================================
    // UTILITAIRE
    // ======================================================

    private void sep() {
        System.out.println("-".repeat(50));
    }
}
