package javazic.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Gère la persistance des données par sérialisation Java.
 */
public class DataManager {

    private static final String DATA_FILE = "data/appdata.ser";

    /** Sauvegarde le catalogue et la liste des abonnés. */
    public static void sauvegarder(Catalogue catalogue, List<Abonne> abonnes) {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(DATA_FILE))) {
            oos.writeObject(new AppData(catalogue, abonnes));
        } catch (IOException e) {
            System.err.println("Erreur sauvegarde : " + e.getMessage());
        }
    }

    /**
     * Charge les données depuis le fichier.
     * @return AppData ou null si aucun fichier trouvé.
     */
    public static AppData charger() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(DATA_FILE))) {
            return (AppData) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erreur chargement : " + e.getMessage());
            return null;
        }
    }

    /**
     * Crée un catalogue de démonstration pour le premier lancement.
     */
    public static Catalogue creerCatalogueDemo() {
        Catalogue c = new Catalogue();

        // --- Groupes ---
        Groupe beatles = new Groupe("The Beatles");
        beatles.setBiographie("Groupe de rock britannique formé à Liverpool en 1960.");
        Groupe radiohead = new Groupe("Radiohead");
        radiohead.setBiographie("Groupe de rock alternatif anglais formé à Oxford en 1985.");
        c.ajouterGroupe(beatles);
        c.ajouterGroupe(radiohead);

        // --- Artistes membres ---
        Artiste lennon = new Artiste("John", "Lennon");
        Artiste mccartney = new Artiste("Paul", "McCartney");
        Artiste thom = new Artiste("Thom", "Yorke");
        beatles.ajouterMembre(lennon);
        beatles.ajouterMembre(mccartney);
        radiohead.ajouterMembre(thom);
        c.ajouterArtiste(lennon);
        c.ajouterArtiste(mccartney);
        c.ajouterArtiste(thom);

        // --- Artiste solo ---
        Artiste mj = new Artiste("Michael", "Jackson");
        mj.setBiographie("Roi de la pop, artiste américain (1958-2009).");
        c.ajouterArtiste(mj);

        // --- Albums ---
        Album abbey = new Album("Abbey Road", 1969, beatles, "Studio");
        Album okcomputer = new Album("OK Computer", 1997, radiohead, "Studio");
        Album thriller = new Album("Thriller", 1982, mj, "Studio");
        c.ajouterAlbum(abbey);
        c.ajouterAlbum(okcomputer);
        c.ajouterAlbum(thriller);

        // --- Morceaux Beatles ---
        Morceau comeTogether = new Morceau("Come Together", 259, "Rock", 1969, beatles);
        Morceau something = new Morceau("Something", 182, "Rock", 1969, beatles);
        Morceau hereComesTheSun = new Morceau("Here Comes The Sun", 185, "Rock", 1969, beatles);
        abbey.ajouterMorceau(comeTogether);
        abbey.ajouterMorceau(something);
        abbey.ajouterMorceau(hereComesTheSun);
        c.ajouterMorceau(comeTogether);
        c.ajouterMorceau(something);
        c.ajouterMorceau(hereComesTheSun);

        // --- Morceaux Radiohead ---
        Morceau karma = new Morceau("Karma Police", 264, "Alternative", 1997, radiohead);
        Morceau paranoid = new Morceau("Paranoid Android", 383, "Alternative", 1997, radiohead);
        Morceau creep = new Morceau("Creep", 238, "Alternative Rock", 1993, radiohead);
        okcomputer.ajouterMorceau(karma);
        okcomputer.ajouterMorceau(paranoid);
        c.ajouterMorceau(karma);
        c.ajouterMorceau(paranoid);
        c.ajouterMorceau(creep);

        // --- Morceaux Michael Jackson ---
        Morceau billieJean = new Morceau("Billie Jean", 294, "Pop", 1982, mj);
        Morceau beatIt = new Morceau("Beat It", 258, "Pop Rock", 1982, mj);
        thriller.ajouterMorceau(billieJean);
        thriller.ajouterMorceau(beatIt);
        c.ajouterMorceau(billieJean);
        c.ajouterMorceau(beatIt);

        return c;
    }
}
