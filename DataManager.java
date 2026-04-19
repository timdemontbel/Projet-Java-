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
     * Contient ~250 morceaux, 35+ albums, 15+ groupes, 25+ artistes.
     */
    public static Catalogue creerCatalogueDemo() {
        Catalogue c = new Catalogue();

        // ═══════════════════════════════════════════════════════════
        // GROUPES
        // ═══════════════════════════════════════════════════════════

        Groupe beatles = new Groupe("The Beatles");
        beatles.setBiographie("Groupe de rock britannique formé à Liverpool en 1960, dissous en 1970. L'un des groupes les plus influents de l'histoire de la musique.");
        Groupe radiohead = new Groupe("Radiohead");
        radiohead.setBiographie("Groupe de rock alternatif anglais formé à Abingdon en 1985, connu pour ses expérimentations sonores et ses textes introspectifs.");
        Groupe pinkFloyd = new Groupe("Pink Floyd");
        pinkFloyd.setBiographie("Groupe de rock progressif et psychédélique britannique formé à Londres en 1965, pionnier du rock conceptuel.");
        Groupe queen = new Groupe("Queen");
        queen.setBiographie("Groupe de rock britannique formé en 1970, célèbre pour ses performances scéniques épiques et la voix inimitable de Freddie Mercury.");
        Groupe ledZeppelin = new Groupe("Led Zeppelin");
        ledZeppelin.setBiographie("Groupe de hard rock et blues rock britannique formé à Londres en 1968, l'un des pères fondateurs du heavy metal.");
        Groupe daftPunk = new Groupe("Daft Punk");
        daftPunk.setBiographie("Duo de musique électronique français formé à Paris en 1993, dissous en 2021. Icônes de la French Touch.");
        Groupe nirvana = new Groupe("Nirvana");
        nirvana.setBiographie("Groupe de grunge américain formé à Aberdeen (Washington) en 1987, symbole d'une génération et du mouvement alternatif des années 90.");

        // — NOUVEAUX GROUPES —
        Groupe bts = new Groupe("BTS");
        bts.setBiographie("Groupe de K-pop sud-coréen formé à Séoul en 2013 (Bangtan Sonyeondan). Phénomène mondial ayant redéfini la pop coréenne avec plus de 30 milliards de streams.");
        Groupe blackpink = new Groupe("BLACKPINK");
        blackpink.setBiographie("Groupe féminin de K-pop sud-coréen formé en 2016 par YG Entertainment. Composé de Jisoo, Jennie, Rosé et Lisa.");
        Groupe pnl = new Groupe("PNL");
        pnl.setBiographie("Duo de rap français composé des frères Ademo et N.O.S, originaires de Corbeil-Essonnes. Pionniers du cloud rap en France.");
        Groupe iam = new Groupe("IAM");
        iam.setBiographie("Groupe de hip-hop français formé à Marseille en 1988. Piliers du rap français avec un style mêlant samples orientaux et textes engagés.");

        c.ajouterGroupe(beatles);
        c.ajouterGroupe(radiohead);
        c.ajouterGroupe(pinkFloyd);
        c.ajouterGroupe(queen);
        c.ajouterGroupe(ledZeppelin);
        c.ajouterGroupe(daftPunk);
        c.ajouterGroupe(nirvana);
        c.ajouterGroupe(bts);
        c.ajouterGroupe(blackpink);
        c.ajouterGroupe(pnl);
        c.ajouterGroupe(iam);

        // ═══════════════════════════════════════════════════════════
        // MEMBRES DES GROUPES
        // ═══════════════════════════════════════════════════════════

        Artiste lennon = new Artiste("John", "Lennon");
        lennon.setBiographie("Musicien, chanteur et pacifiste britannique (1940–1980), cofondateur des Beatles.");
        Artiste mccartney = new Artiste("Paul", "McCartney");
        mccartney.setBiographie("Musicien et chanteur britannique né en 1942, l'un des compositeurs les plus prolifiques du XXe siècle.");
        beatles.ajouterMembre(lennon);
        beatles.ajouterMembre(mccartney);
        c.ajouterArtiste(lennon);
        c.ajouterArtiste(mccartney);

        Artiste thom = new Artiste("Thom", "Yorke");
        thom.setBiographie("Chanteur et compositeur britannique né en 1968, voix et âme de Radiohead.");
        radiohead.ajouterMembre(thom);
        c.ajouterArtiste(thom);

        Artiste waters = new Artiste("Roger", "Waters");
        waters.setBiographie("Musicien, chanteur et compositeur britannique né en 1943, co-fondateur et parolier principal de Pink Floyd.");
        Artiste gilmour = new Artiste("David", "Gilmour");
        gilmour.setBiographie("Guitariste, chanteur et compositeur britannique né en 1946, dont le style lyrique est reconnaissable entre tous.");
        pinkFloyd.ajouterMembre(waters);
        pinkFloyd.ajouterMembre(gilmour);
        c.ajouterArtiste(waters);
        c.ajouterArtiste(gilmour);

        Artiste mercury = new Artiste("Freddie", "Mercury");
        mercury.setBiographie("Chanteur et compositeur britannico-tanzanien (1946–1991), considéré comme l'un des plus grands chanteurs de rock de tous les temps.");
        Artiste may = new Artiste("Brian", "May");
        may.setBiographie("Guitariste, compositeur et astrophysicien britannique né en 1947, célèbre pour son son unique et sa guitare « Red Special ».");
        queen.ajouterMembre(mercury);
        queen.ajouterMembre(may);
        c.ajouterArtiste(mercury);
        c.ajouterArtiste(may);

        Artiste plant = new Artiste("Robert", "Plant");
        plant.setBiographie("Chanteur britannique né en 1948, voix emblématique de Led Zeppelin, connu pour sa puissance vocale hors du commun.");
        Artiste page = new Artiste("Jimmy", "Page");
        page.setBiographie("Guitariste britannique né en 1944, fondateur de Led Zeppelin et l'un des guitaristes les plus influents du rock.");
        ledZeppelin.ajouterMembre(plant);
        ledZeppelin.ajouterMembre(page);
        c.ajouterArtiste(plant);
        c.ajouterArtiste(page);

        Artiste cobain = new Artiste("Kurt", "Cobain");
        cobain.setBiographie("Chanteur, guitariste et compositeur américain (1967–1994), figure de proue du mouvement grunge de Seattle.");
        nirvana.ajouterMembre(cobain);
        c.ajouterArtiste(cobain);

        // — Membres BTS —
        Artiste rmBts = new Artiste("", "RM");
        rmBts.setBiographie("Leader et rappeur principal de BTS, né Kim Nam-joon en 1994. Artiste solo accompli et ambassadeur culturel.");
        Artiste jungkook = new Artiste("", "Jungkook");
        jungkook.setBiographie("Chanteur principal de BTS, né Jeon Jeong-guk en 1997. Surnommé le « Golden Maknae » pour sa polyvalence.");
        bts.ajouterMembre(rmBts);
        bts.ajouterMembre(jungkook);
        c.ajouterArtiste(rmBts);
        c.ajouterArtiste(jungkook);

        // — Membres PNL —
        Artiste ademo = new Artiste("", "Ademo");
        ademo.setBiographie("Rappeur français né Tarik Andrieu en 1986, moitié du duo PNL.");
        Artiste nos = new Artiste("", "N.O.S");
        nos.setBiographie("Rappeur français né Nabil Andrieu en 1990, moitié du duo PNL.");
        pnl.ajouterMembre(ademo);
        pnl.ajouterMembre(nos);
        c.ajouterArtiste(ademo);
        c.ajouterArtiste(nos);

        // ═══════════════════════════════════════════════════════════
        // ARTISTES SOLO
        // ═══════════════════════════════════════════════════════════

        Artiste mj = new Artiste("Michael", "Jackson");
        mj.setBiographie("Roi de la Pop, artiste américain (1958–2009). L'artiste le plus vendu de tous les temps avec plus de 750 millions d'albums écoulés.");
        Artiste bowie = new Artiste("David", "Bowie");
        bowie.setBiographie("Musicien et acteur britannique (1947–2016), maître du changement d'identité artistique, de Ziggy Stardust à Aladdin Sane.");
        Artiste winehouse = new Artiste("Amy", "Winehouse");
        winehouse.setBiographie("Chanteuse britannique (1983–2011), dont la voix de soul unique et le style rétro ont marqué les années 2000.");
        Artiste stromae = new Artiste("", "Stromae");
        stromae.setBiographie("Artiste belge né en 1985 (de son vrai nom Paul Van Haver). Son style fusionne électro, pop et influences africaines.");
        Artiste marley = new Artiste("Bob", "Marley");
        marley.setBiographie("Chanteur et musicien jamaïcain (1945–1981), ambassadeur mondial du reggae et de la philosophie rastafari.");

        // — NOUVEAUX ARTISTES SOLO — Rap FR —
        Artiste gims = new Artiste("", "Gims");
        gims.setBiographie("Rappeur et chanteur congolais-français né Gandhi Djuna en 1986. Ex-membre de la Sexion d'Assaut, devenu l'un des artistes les plus populaires de France.");
        Artiste plk = new Artiste("", "PLK");
        plk.setBiographie("Rappeur français né Mathieu Pruski en 1997 à Cachan. Reconnu pour son flow technique, ses punchlines et sa régularité.");
        Artiste jul = new Artiste("", "JUL");
        jul.setBiographie("Rappeur et chanteur français né Julien Mari en 1990 à Marseille. Artiste le plus certifié de l'histoire de la musique française.");
        Artiste nekfeu = new Artiste("", "Nekfeu");
        nekfeu.setBiographie("Rappeur français né Ken Samaras en 1990 à Paris. Ancien champion de France de freestyle, reconnu pour ses textes littéraires.");
        Artiste damso = new Artiste("", "Damso");
        damso.setBiographie("Rappeur belge d'origine congolaise né William Kalubi en 1992. Connu pour ses textes introspectifs et son univers sombre.");
        Artiste booba = new Artiste("", "Booba");
        booba.setBiographie("Rappeur français né Élie Yaffa en 1976 à Boulogne-Billancourt. Pionnier du rap français moderne et figure incontournable du genre.");
        Artiste ninho = new Artiste("", "Ninho");
        ninho.setBiographie("Rappeur français né William Nzobazola en 1996 à Longjumeau. L'un des rappeurs les plus certifiés et écoutés en France.");

        // — NOUVEAUX ARTISTES SOLO — Variété française —
        Artiste aznavour = new Artiste("Charles", "Aznavour");
        aznavour.setBiographie("Auteur-compositeur-interprète et acteur franco-arménien (1924–2018). L'un des chanteurs francophones les plus célèbres au monde.");
        Artiste piaf = new Artiste("Édith", "Piaf");
        piaf.setBiographie("Chanteuse française (1915–1963), surnommée « la Môme Piaf ». Icône de la chanson française à la voix inoubliable.");
        Artiste brel = new Artiste("Jacques", "Brel");
        brel.setBiographie("Auteur-compositeur-interprète belge (1929–1978). Maître de la chanson française, connu pour l'intensité de ses interprétations.");
        Artiste gainsbourg = new Artiste("Serge", "Gainsbourg");
        gainsbourg.setBiographie("Auteur-compositeur-interprète français (1928–1991). Artiste provocateur et génie mélodique, figure majeure de la chanson française.");
        Artiste jjGoldman = new Artiste("Jean-Jacques", "Goldman");
        jjGoldman.setBiographie("Auteur-compositeur-interprète français né en 1951. L'un des artistes préférés des Français, auteur de tubes intemporels.");

        // — NOUVEAUX ARTISTES SOLO — Pop / R&B international —
        Artiste theWeeknd = new Artiste("", "The Weeknd");
        theWeeknd.setBiographie("Chanteur et producteur canadien né Abel Tesfaye en 1990. Star mondiale du R&B et de la pop alternative.");
        Artiste drake = new Artiste("", "Drake");
        drake.setBiographie("Rappeur et chanteur canadien né Aubrey Drake Graham en 1986. L'un des artistes les plus streamés de l'histoire de la musique.");
        Artiste taylorSwift = new Artiste("Taylor", "Swift");
        taylorSwift.setBiographie("Autrice-compositrice-interprète américaine née en 1989. Superstar mondiale passée de la country à la pop, recordwoman de ventes.");

        c.ajouterArtiste(mj);
        c.ajouterArtiste(bowie);
        c.ajouterArtiste(winehouse);
        c.ajouterArtiste(stromae);
        c.ajouterArtiste(marley);
        c.ajouterArtiste(gims);
        c.ajouterArtiste(plk);
        c.ajouterArtiste(jul);
        c.ajouterArtiste(nekfeu);
        c.ajouterArtiste(damso);
        c.ajouterArtiste(booba);
        c.ajouterArtiste(ninho);
        c.ajouterArtiste(aznavour);
        c.ajouterArtiste(piaf);
        c.ajouterArtiste(brel);
        c.ajouterArtiste(gainsbourg);
        c.ajouterArtiste(jjGoldman);
        c.ajouterArtiste(theWeeknd);
        c.ajouterArtiste(drake);
        c.ajouterArtiste(taylorSwift);

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — THE BEATLES
        // ═══════════════════════════════════════════════════════════

        Album abbeyRoad = new Album("Abbey Road", 1969, beatles, "Studio");
        c.ajouterAlbum(abbeyRoad);
        add(c, abbeyRoad, new Morceau("Come Together",          259, "Rock", 1969, beatles));
        add(c, abbeyRoad, new Morceau("Something",              182, "Rock", 1969, beatles));
        add(c, abbeyRoad, new Morceau("Maxwell's Silver Hammer",207, "Rock", 1969, beatles));
        add(c, abbeyRoad, new Morceau("Oh! Darling",            207, "Rock", 1969, beatles));
        add(c, abbeyRoad, new Morceau("Octopus's Garden",       170, "Rock", 1969, beatles));
        add(c, abbeyRoad, new Morceau("Here Comes The Sun",     185, "Rock", 1969, beatles));
        add(c, abbeyRoad, new Morceau("Because",                165, "Rock", 1969, beatles));
        add(c, abbeyRoad, new Morceau("The End",                139, "Rock", 1969, beatles));

        Album letItBe = new Album("Let It Be", 1970, beatles, "Studio");
        c.ajouterAlbum(letItBe);
        add(c, letItBe, new Morceau("Let It Be",                  243, "Rock", 1970, beatles));
        add(c, letItBe, new Morceau("Get Back",                   190, "Rock", 1970, beatles));
        add(c, letItBe, new Morceau("Don't Let Me Down",          224, "Rock", 1970, beatles));
        add(c, letItBe, new Morceau("The Long and Winding Road",  218, "Rock", 1970, beatles));
        add(c, letItBe, new Morceau("Two of Us",                  217, "Rock", 1970, beatles));
        add(c, letItBe, new Morceau("Across the Universe",        228, "Rock", 1970, beatles));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — RADIOHEAD
        // ═══════════════════════════════════════════════════════════

        Album pabloHoney = new Album("Pablo Honey", 1993, radiohead, "Studio");
        c.ajouterAlbum(pabloHoney);
        add(c, pabloHoney, new Morceau("Creep",             238, "Alternative Rock", 1993, radiohead));
        add(c, pabloHoney, new Morceau("Anyone Can Play Guitar", 217, "Alternative Rock", 1993, radiohead));
        add(c, pabloHoney, new Morceau("Stop Whispering",   305, "Alternative Rock", 1993, radiohead));

        Album theBends = new Album("The Bends", 1995, radiohead, "Studio");
        c.ajouterAlbum(theBends);
        add(c, theBends, new Morceau("Planet Telex",        256, "Alternative", 1995, radiohead));
        add(c, theBends, new Morceau("The Bends",           222, "Alternative", 1995, radiohead));
        add(c, theBends, new Morceau("High and Dry",        257, "Alternative", 1995, radiohead));
        add(c, theBends, new Morceau("Fake Plastic Trees",  286, "Alternative", 1995, radiohead));
        add(c, theBends, new Morceau("Just",                235, "Alternative", 1995, radiohead));
        add(c, theBends, new Morceau("Street Spirit",       270, "Alternative", 1995, radiohead));

        Album okComputer = new Album("OK Computer", 1997, radiohead, "Studio");
        c.ajouterAlbum(okComputer);
        add(c, okComputer, new Morceau("Paranoid Android",            383, "Alternative", 1997, radiohead));
        add(c, okComputer, new Morceau("Karma Police",                264, "Alternative", 1997, radiohead));
        add(c, okComputer, new Morceau("No Surprises",                228, "Alternative", 1997, radiohead));
        add(c, okComputer, new Morceau("Let Down",                    295, "Alternative", 1997, radiohead));
        add(c, okComputer, new Morceau("Exit Music (For a Film)",     255, "Alternative", 1997, radiohead));
        add(c, okComputer, new Morceau("Subterranean Homesick Alien", 274, "Alternative", 1997, radiohead));
        add(c, okComputer, new Morceau("Lucky",                       266, "Alternative", 1997, radiohead));
        add(c, okComputer, new Morceau("The Tourist",                 321, "Alternative", 1997, radiohead));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — MICHAEL JACKSON
        // ═══════════════════════════════════════════════════════════

        Album offTheWall = new Album("Off the Wall", 1979, mj, "Studio");
        c.ajouterAlbum(offTheWall);
        add(c, offTheWall, new Morceau("Don't Stop 'Til You Get Enough", 361, "Funk/Pop",  1979, mj));
        add(c, offTheWall, new Morceau("Rock With You",                  228, "Pop",       1979, mj));
        add(c, offTheWall, new Morceau("Off the Wall",                   245, "Funk/Pop",  1979, mj));
        add(c, offTheWall, new Morceau("She's Out of My Life",           221, "Pop",       1979, mj));
        add(c, offTheWall, new Morceau("Get on the Floor",               236, "Disco/Pop", 1979, mj));

        Album thriller = new Album("Thriller", 1982, mj, "Studio");
        c.ajouterAlbum(thriller);
        add(c, thriller, new Morceau("Billie Jean",                 294, "Pop",     1982, mj));
        add(c, thriller, new Morceau("Beat It",                     258, "Pop Rock",1982, mj));
        add(c, thriller, new Morceau("Thriller",                    358, "Pop",     1982, mj));
        add(c, thriller, new Morceau("Wanna Be Startin' Somethin'", 363, "Funk/Pop",1982, mj));
        add(c, thriller, new Morceau("Human Nature",                255, "Pop",     1982, mj));
        add(c, thriller, new Morceau("P.Y.T.",                      238, "Pop",     1982, mj));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — PINK FLOYD
        // ═══════════════════════════════════════════════════════════

        Album darkSide = new Album("The Dark Side of the Moon", 1973, pinkFloyd, "Studio");
        c.ajouterAlbum(darkSide);
        add(c, darkSide, new Morceau("Breathe",                    163, "Rock Progressif", 1973, pinkFloyd));
        add(c, darkSide, new Morceau("Time",                       421, "Rock Progressif", 1973, pinkFloyd));
        add(c, darkSide, new Morceau("The Great Gig in the Sky",   283, "Rock Progressif", 1973, pinkFloyd));
        add(c, darkSide, new Morceau("Money",                      382, "Rock Progressif", 1973, pinkFloyd));
        add(c, darkSide, new Morceau("Us and Them",                467, "Rock Progressif", 1973, pinkFloyd));
        add(c, darkSide, new Morceau("Brain Damage",               228, "Rock Progressif", 1973, pinkFloyd));
        add(c, darkSide, new Morceau("Eclipse",                    131, "Rock Progressif", 1973, pinkFloyd));

        Album theWall = new Album("The Wall", 1979, pinkFloyd, "Studio");
        c.ajouterAlbum(theWall);
        add(c, theWall, new Morceau("Another Brick in the Wall Pt. 2", 239, "Rock Progressif", 1979, pinkFloyd));
        add(c, theWall, new Morceau("Comfortably Numb",                382, "Rock Progressif", 1979, pinkFloyd));
        add(c, theWall, new Morceau("Hey You",                         280, "Rock Progressif", 1979, pinkFloyd));
        add(c, theWall, new Morceau("Run Like Hell",                   270, "Rock Progressif", 1979, pinkFloyd));
        add(c, theWall, new Morceau("Wish You Were Here",              335, "Rock Progressif", 1979, pinkFloyd));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — QUEEN
        // ═══════════════════════════════════════════════════════════

        Album nightAtOpera = new Album("A Night at the Opera", 1975, queen, "Studio");
        c.ajouterAlbum(nightAtOpera);
        add(c, nightAtOpera, new Morceau("Bohemian Rhapsody",   354, "Rock",      1975, queen));
        add(c, nightAtOpera, new Morceau("Love of My Life",     213, "Rock",      1975, queen));
        add(c, nightAtOpera, new Morceau("'39",                 204, "Folk Rock",  1975, queen));
        add(c, nightAtOpera, new Morceau("You're My Best Friend",170, "Pop Rock", 1975, queen));
        add(c, nightAtOpera, new Morceau("I'm in Love with My Car", 177, "Rock",  1975, queen));

        Album newsOfWorld = new Album("News of the World", 1977, queen, "Studio");
        c.ajouterAlbum(newsOfWorld);
        add(c, newsOfWorld, new Morceau("We Will Rock You",   122, "Rock", 1977, queen));
        add(c, newsOfWorld, new Morceau("We Are the Champions",179, "Rock", 1977, queen));
        add(c, newsOfWorld, new Morceau("Sheer Heart Attack",  212, "Hard Rock", 1977, queen));
        add(c, newsOfWorld, new Morceau("All Dead, All Dead",  194, "Rock", 1977, queen));
        add(c, newsOfWorld, new Morceau("Spread Your Wings",   268, "Rock", 1977, queen));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — LED ZEPPELIN
        // ═══════════════════════════════════════════════════════════

        Album lzIV = new Album("Led Zeppelin IV", 1971, ledZeppelin, "Studio");
        c.ajouterAlbum(lzIV);
        add(c, lzIV, new Morceau("Black Dog",               295, "Hard Rock",  1971, ledZeppelin));
        add(c, lzIV, new Morceau("Rock and Roll",           220, "Hard Rock",  1971, ledZeppelin));
        add(c, lzIV, new Morceau("The Battle of Evermore", 351, "Folk Rock",   1971, ledZeppelin));
        add(c, lzIV, new Morceau("Stairway to Heaven",     482, "Hard Rock",   1971, ledZeppelin));
        add(c, lzIV, new Morceau("Misty Mountain Hop",     278, "Hard Rock",   1971, ledZeppelin));
        add(c, lzIV, new Morceau("When the Levee Breaks",  427, "Blues Rock",  1971, ledZeppelin));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — DAVID BOWIE
        // ═══════════════════════════════════════════════════════════

        Album ziggy = new Album("The Rise and Fall of Ziggy Stardust", 1972, bowie, "Studio");
        c.ajouterAlbum(ziggy);
        add(c, ziggy, new Morceau("Five Years",            282, "Glam Rock", 1972, bowie));
        add(c, ziggy, new Morceau("Starman",               256, "Glam Rock", 1972, bowie));
        add(c, ziggy, new Morceau("Ziggy Stardust",        196, "Glam Rock", 1972, bowie));
        add(c, ziggy, new Morceau("Suffragette City",      213, "Glam Rock", 1972, bowie));
        add(c, ziggy, new Morceau("Rock 'n' Roll Suicide", 295, "Glam Rock", 1972, bowie));
        add(c, ziggy, new Morceau("Lady Stardust",         243, "Glam Rock", 1972, bowie));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — DAFT PUNK
        // ═══════════════════════════════════════════════════════════

        Album ram = new Album("Random Access Memories", 2013, daftPunk, "Studio");
        c.ajouterAlbum(ram);
        add(c, ram, new Morceau("Give Life Back to Music", 275, "Électro/Funk", 2013, daftPunk));
        add(c, ram, new Morceau("Giorgio by Moroder",      548, "Électro",      2013, daftPunk));
        add(c, ram, new Morceau("Within",                  226, "Électro",      2013, daftPunk));
        add(c, ram, new Morceau("Instant Crush",           337, "Électro Pop",  2013, daftPunk));
        add(c, ram, new Morceau("Lose Yourself to Dance",  351, "Électro/Funk", 2013, daftPunk));
        add(c, ram, new Morceau("Get Lucky",               369, "Électro/Funk", 2013, daftPunk));
        add(c, ram, new Morceau("Fragments of Time",       284, "Électro Pop",  2013, daftPunk));
        add(c, ram, new Morceau("Doin' It Right",          278, "Électro",      2013, daftPunk));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — AMY WINEHOUSE
        // ═══════════════════════════════════════════════════════════

        Album backToBlack = new Album("Back to Black", 2006, winehouse, "Studio");
        c.ajouterAlbum(backToBlack);
        add(c, backToBlack, new Morceau("Rehab",                  212, "Soul",      2006, winehouse));
        add(c, backToBlack, new Morceau("You Know I'm No Good",   256, "Soul/Jazz",  2006, winehouse));
        add(c, backToBlack, new Morceau("Me & Mr Jones",          150, "Jazz",       2006, winehouse));
        add(c, backToBlack, new Morceau("Just Friends",           185, "Jazz",       2006, winehouse));
        add(c, backToBlack, new Morceau("Back to Black",          243, "Soul",       2006, winehouse));
        add(c, backToBlack, new Morceau("Love Is a Losing Game",  207, "Jazz/Soul",  2006, winehouse));
        add(c, backToBlack, new Morceau("Tears Dry on Their Own", 218, "Soul/R&B",   2006, winehouse));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — STROMAE
        // ═══════════════════════════════════════════════════════════

        Album racineCarree = new Album("Racine Carrée", 2013, stromae, "Studio");
        c.ajouterAlbum(racineCarree);
        add(c, racineCarree, new Morceau("Papaoutai",       217, "Électro Pop",    2013, stromae));
        add(c, racineCarree, new Morceau("Formidable",      218, "Chanson/Électro",2013, stromae));
        add(c, racineCarree, new Morceau("Ave Cesaria",     258, "Afropop",         2013, stromae));
        add(c, racineCarree, new Morceau("Tous les mêmes",  237, "Électro Pop",    2013, stromae));
        add(c, racineCarree, new Morceau("Ta Fête",         193, "Électro",         2013, stromae));
        add(c, racineCarree, new Morceau("Carmen",          205, "Électro Pop",    2013, stromae));
        add(c, racineCarree, new Morceau("Moules Frites",   201, "Humour/Électro", 2013, stromae));
        add(c, racineCarree, new Morceau("Merci",           148, "Électro",         2013, stromae));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — BOB MARLEY
        // ═══════════════════════════════════════════════════════════

        Album legend = new Album("Legend", 1984, marley, "Compilation");
        c.ajouterAlbum(legend);
        add(c, legend, new Morceau("Is This Love",         234, "Reggae", 1978, marley));
        add(c, legend, new Morceau("No Woman No Cry",      374, "Reggae", 1975, marley));
        add(c, legend, new Morceau("Could You Be Loved",   239, "Reggae", 1980, marley));
        add(c, legend, new Morceau("Three Little Birds",   183, "Reggae", 1977, marley));
        add(c, legend, new Morceau("Buffalo Soldier",      258, "Reggae", 1983, marley));
        add(c, legend, new Morceau("Get Up, Stand Up",     202, "Reggae", 1973, marley));
        add(c, legend, new Morceau("Stir It Up",           218, "Reggae", 1973, marley));
        add(c, legend, new Morceau("Redemption Song",      228, "Acoustic/Reggae", 1980, marley));
        add(c, legend, new Morceau("One Love",             168, "Reggae", 1977, marley));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — NIRVANA
        // ═══════════════════════════════════════════════════════════

        Album nevermind = new Album("Nevermind", 1991, nirvana, "Studio");
        c.ajouterAlbum(nevermind);
        add(c, nevermind, new Morceau("Smells Like Teen Spirit", 301, "Grunge", 1991, nirvana));
        add(c, nevermind, new Morceau("In Bloom",                255, "Grunge", 1991, nirvana));
        add(c, nevermind, new Morceau("Come as You Are",         219, "Grunge", 1991, nirvana));
        add(c, nevermind, new Morceau("Breed",                   183, "Grunge", 1991, nirvana));
        add(c, nevermind, new Morceau("Lithium",                 256, "Grunge", 1991, nirvana));
        add(c, nevermind, new Morceau("Polly",                   178, "Grunge", 1991, nirvana));
        add(c, nevermind, new Morceau("Territorial Pissings",    142, "Grunge", 1991, nirvana));
        add(c, nevermind, new Morceau("Drain You",               222, "Grunge", 1991, nirvana));
        add(c, nevermind, new Morceau("Lounge Act",              154, "Grunge", 1991, nirvana));
        add(c, nevermind, new Morceau("Something in the Way",    232, "Grunge", 1991, nirvana));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — BTS (K-POP)
        // ═══════════════════════════════════════════════════════════

        Album mapOfSoul7 = new Album("Map of the Soul: 7", 2020, bts, "Studio");
        c.ajouterAlbum(mapOfSoul7);
        add(c, mapOfSoul7, new Morceau("ON",                    252, "K-Pop/Hip-Hop", 2020, bts));
        add(c, mapOfSoul7, new Morceau("Black Swan",            197, "K-Pop/R&B",     2020, bts));
        add(c, mapOfSoul7, new Morceau("Filter",                199, "K-Pop/Pop",     2020, bts));
        add(c, mapOfSoul7, new Morceau("My Time",               218, "K-Pop/R&B",     2020, bts));
        add(c, mapOfSoul7, new Morceau("Louder than bombs",     218, "K-Pop/Synth Pop",2020, bts));
        add(c, mapOfSoul7, new Morceau("Boy With Luv",          229, "K-Pop/Pop",     2019, bts));

        Album loveYourselfTear = new Album("Love Yourself: Tear", 2018, bts, "Studio");
        c.ajouterAlbum(loveYourselfTear);
        add(c, loveYourselfTear, new Morceau("Fake Love",       242, "K-Pop/Emo Hip-Hop", 2018, bts));
        add(c, loveYourselfTear, new Morceau("The Truth Untold",215, "K-Pop/Ballade",     2018, bts));
        add(c, loveYourselfTear, new Morceau("Singularity",     203, "K-Pop/Neo Soul",    2018, bts));
        add(c, loveYourselfTear, new Morceau("Airplane pt.2",   213, "K-Pop/Latin Pop",   2018, bts));
        add(c, loveYourselfTear, new Morceau("Anpanman",        211, "K-Pop/Hip-Hop",     2018, bts));
        add(c, loveYourselfTear, new Morceau("So What",         198, "K-Pop/Pop Rock",    2018, bts));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — BLACKPINK (K-POP)
        // ═══════════════════════════════════════════════════════════

        Album theAlbumBP = new Album("THE ALBUM", 2020, blackpink, "Studio");
        c.ajouterAlbum(theAlbumBP);
        add(c, theAlbumBP, new Morceau("How You Like That",     183, "K-Pop/EDM",     2020, blackpink));
        add(c, theAlbumBP, new Morceau("Ice Cream",             177, "K-Pop/Pop",     2020, blackpink));
        add(c, theAlbumBP, new Morceau("Lovesick Girls",        199, "K-Pop/Pop",     2020, blackpink));
        add(c, theAlbumBP, new Morceau("Pretty Savage",         198, "K-Pop/Trap",    2020, blackpink));
        add(c, theAlbumBP, new Morceau("Bet You Wanna",         184, "K-Pop/Pop",     2020, blackpink));
        add(c, theAlbumBP, new Morceau("Love To Hate Me",       204, "K-Pop/R&B",     2020, blackpink));
        add(c, theAlbumBP, new Morceau("You Never Know",        234, "K-Pop/Ballade",  2020, blackpink));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — GIMS (RAP FR)
        // ═══════════════════════════════════════════════════════════

        Album subliminal = new Album("Subliminal", 2013, gims, "Studio");
        c.ajouterAlbum(subliminal);
        add(c, subliminal, new Morceau("J'me tire",             226, "Rap/Pop",    2013, gims));
        add(c, subliminal, new Morceau("Bella",                 209, "Rap/Pop",    2013, gims));
        add(c, subliminal, new Morceau("Pas touché",            197, "Rap",        2013, gims));
        add(c, subliminal, new Morceau("Morceaux de vie",       232, "Rap",        2013, gims));
        add(c, subliminal, new Morceau("Changer",               211, "Rap/Pop",    2013, gims));

        Album monCoeur = new Album("Mon coeur avait raison", 2015, gims, "Studio");
        c.ajouterAlbum(monCoeur);
        add(c, monCoeur, new Morceau("Est-ce que tu m'aimes",   217, "Pop/R&B",    2015, gims));
        add(c, monCoeur, new Morceau("Sapés comme jamais",      209, "Rap/Pop",    2015, gims));
        add(c, monCoeur, new Morceau("Brisé",                   224, "Pop/R&B",    2015, gims));
        add(c, monCoeur, new Morceau("Laissez passer",          197, "Rap/Pop",    2015, gims));
        add(c, monCoeur, new Morceau("Tout donner",             218, "Pop",        2015, gims));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — PLK (RAP FR)
        // ═══════════════════════════════════════════════════════════

        Album platinumPlk = new Album("Platinum", 2018, plk, "Studio");
        c.ajouterAlbum(platinumPlk);
        add(c, platinumPlk, new Morceau("Ça va aller",          192, "Rap",        2018, plk));
        add(c, platinumPlk, new Morceau("Pilote",               212, "Rap",        2018, plk));
        add(c, platinumPlk, new Morceau("Polak",                205, "Rap",        2018, plk));
        add(c, platinumPlk, new Morceau("Hier encore",          199, "Rap",        2018, plk));
        add(c, platinumPlk, new Morceau("Pas les mêmes",        184, "Rap",        2018, plk));

        Album enna = new Album("Enna", 2019, plk, "Studio");
        c.ajouterAlbum(enna);
        add(c, enna, new Morceau("Mowgli",                      211, "Rap",        2019, plk));
        add(c, enna, new Morceau("Désolé",                      195, "Rap",        2019, plk));
        add(c, enna, new Morceau("Mona Lisa",                   188, "Rap/Pop",    2019, plk));
        add(c, enna, new Morceau("Langue",                      202, "Rap",        2019, plk));
        add(c, enna, new Morceau("Plus grandir",                217, "Rap",        2019, plk));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — JUL (RAP FR)
        // ═══════════════════════════════════════════════════════════

        Album myWorld = new Album("My World", 2014, jul, "Studio");
        c.ajouterAlbum(myWorld);
        add(c, myWorld, new Morceau("Tchikita",                 189, "Rap/Pop",    2014, jul));
        add(c, myWorld, new Morceau("Comme d'hab",              198, "Rap",        2014, jul));
        add(c, myWorld, new Morceau("Sort le cross volé",       183, "Rap",        2014, jul));
        add(c, myWorld, new Morceau("Mon bijou",                206, "Rap/Pop",    2014, jul));
        add(c, myWorld, new Morceau("Marseille",                212, "Rap",        2014, jul));

        Album laMachine = new Album("La machine", 2020, jul, "Studio");
        c.ajouterAlbum(laMachine);
        add(c, laMachine, new Morceau("Bande organisée",        282, "Rap",        2020, jul));
        add(c, laMachine, new Morceau("La bandite",             195, "Rap/Pop",    2020, jul));
        add(c, laMachine, new Morceau("Loin du monde",          209, "Rap",        2020, jul));
        add(c, laMachine, new Morceau("En Y",                   187, "Rap",        2020, jul));
        add(c, laMachine, new Morceau("Le temps passe",         224, "Rap/Mélancolique",2020, jul));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — NEKFEU (RAP FR)
        // ═══════════════════════════════════════════════════════════

        Album feuNekfeu = new Album("Feu", 2015, nekfeu, "Studio");
        c.ajouterAlbum(feuNekfeu);
        add(c, feuNekfeu, new Morceau("On verra",               222, "Rap",        2015, nekfeu));
        add(c, feuNekfeu, new Morceau("Nuit",                   213, "Rap",        2015, nekfeu));
        add(c, feuNekfeu, new Morceau("Tempête",                198, "Rap",        2015, nekfeu));
        add(c, feuNekfeu, new Morceau("Réalité augmentée",      205, "Rap",        2015, nekfeu));
        add(c, feuNekfeu, new Morceau("Risibles Amours",        247, "Rap",        2015, nekfeu));
        add(c, feuNekfeu, new Morceau("Avant tu riais",         192, "Rap",        2015, nekfeu));

        Album cyborg = new Album("Cyborg", 2016, nekfeu, "Studio");
        c.ajouterAlbum(cyborg);
        add(c, cyborg, new Morceau("Princesse",                 217, "Rap/Pop",    2016, nekfeu));
        add(c, cyborg, new Morceau("Saturne",                   209, "Rap",        2016, nekfeu));
        add(c, cyborg, new Morceau("Esquimaux",                 196, "Rap",        2016, nekfeu));
        add(c, cyborg, new Morceau("Mauvaise graine",           224, "Rap",        2016, nekfeu));
        add(c, cyborg, new Morceau("Galatée",                   187, "Rap",        2016, nekfeu));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — DAMSO (RAP FR/BE)
        // ═══════════════════════════════════════════════════════════

        Album ipseite = new Album("Ipséité", 2017, damso, "Studio");
        c.ajouterAlbum(ipseite);
        add(c, ipseite, new Morceau("Macarena",                 197, "Rap",        2017, damso));
        add(c, ipseite, new Morceau("Nwaar is the new black",   205, "Rap/Trap",   2017, damso));
        add(c, ipseite, new Morceau("Dieu ne ment jamais",      234, "Rap",        2017, damso));
        add(c, ipseite, new Morceau("Amnésie",                  211, "Rap/R&B",    2017, damso));
        add(c, ipseite, new Morceau("Bruxelles vie",            218, "Rap",        2017, damso));
        add(c, ipseite, new Morceau("Kietu",                    190, "Rap",        2017, damso));

        Album qalf = new Album("QALF", 2020, damso, "Studio");
        c.ajouterAlbum(qalf);
        add(c, qalf, new Morceau("911",                         217, "Rap/R&B",    2020, damso));
        add(c, qalf, new Morceau("Morose",                      189, "Rap",        2020, damso));
        add(c, qalf, new Morceau("Vantard",                     196, "Rap",        2020, damso));
        add(c, qalf, new Morceau("Deux toiles de maître",       225, "Rap",        2020, damso));
        add(c, qalf, new Morceau("Life Life",                   204, "Rap/Pop",    2020, damso));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — BOOBA (RAP FR)
        // ═══════════════════════════════════════════════════════════

        Album ultra = new Album("Ultra", 2021, booba, "Studio");
        c.ajouterAlbum(ultra);
        add(c, ultra, new Morceau("Ratpi World",                175, "Rap/Trap",   2021, booba));
        add(c, ultra, new Morceau("Mona Lisa",                  192, "Rap",        2021, booba));
        add(c, ultra, new Morceau("Jauné",                      185, "Rap/Trap",   2021, booba));
        add(c, ultra, new Morceau("GP",                          200, "Rap",        2021, booba));
        add(c, ultra, new Morceau("Variant",                    198, "Rap/Drill",   2021, booba));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — NINHO (RAP FR)
        // ═══════════════════════════════════════════════════════════

        Album jefe = new Album("Jefe", 2022, ninho, "Studio");
        c.ajouterAlbum(jefe);
        add(c, jefe, new Morceau("Fade up",                     205, "Rap",        2022, ninho));
        add(c, jefe, new Morceau("Filon",                       189, "Rap",        2022, ninho));
        add(c, jefe, new Morceau("Tout en Gucci",               197, "Rap/Trap",   2022, ninho));
        add(c, jefe, new Morceau("La vie qu'on mène",           218, "Rap",        2022, ninho));
        add(c, jefe, new Morceau("Zipette",                     192, "Rap",        2022, ninho));
        add(c, jefe, new Morceau("Lettre à une femme",          229, "Rap/R&B",    2022, ninho));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — PNL (RAP FR)
        // ═══════════════════════════════════════════════════════════

        Album deuxFreres = new Album("Deux Frères", 2019, pnl, "Studio");
        c.ajouterAlbum(deuxFreres);
        add(c, deuxFreres, new Morceau("Au DD",                 234, "Cloud Rap",  2019, pnl));
        add(c, deuxFreres, new Morceau("Blanka",                210, "Cloud Rap",  2019, pnl));
        add(c, deuxFreres, new Morceau("À l'ammoniaque",        225, "Cloud Rap",  2019, pnl));
        add(c, deuxFreres, new Morceau("Jusqu'au dernier gramme",218, "Cloud Rap", 2019, pnl));
        add(c, deuxFreres, new Morceau("91's",                  206, "Cloud Rap",  2019, pnl));
        add(c, deuxFreres, new Morceau("Chang",                 199, "Cloud Rap",  2019, pnl));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — IAM (RAP FR CLASSIQUE)
        // ═══════════════════════════════════════════════════════════

        Album lecole = new Album("L'école du micro d'argent", 1997, iam, "Studio");
        c.ajouterAlbum(lecole);
        add(c, lecole, new Morceau("L'école du micro d'argent", 287, "Hip-Hop",    1997, iam));
        add(c, lecole, new Morceau("Petit frère",               274, "Hip-Hop",    1997, iam));
        add(c, lecole, new Morceau("Demain c'est loin",         475, "Hip-Hop",    1997, iam));
        add(c, lecole, new Morceau("Nés sous la même étoile",   245, "Hip-Hop",    1997, iam));
        add(c, lecole, new Morceau("Chez le mac",               312, "Hip-Hop",    1997, iam));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — CHARLES AZNAVOUR (VARIÉTÉ FR)
        // ═══════════════════════════════════════════════════════════

        Album aznavourBest = new Album("Ses plus grands succès", 1995, aznavour, "Compilation");
        c.ajouterAlbum(aznavourBest);
        add(c, aznavourBest, new Morceau("La Bohème",                  241, "Chanson française", 1965, aznavour));
        add(c, aznavourBest, new Morceau("Emmenez-moi",               196, "Chanson française", 1967, aznavour));
        add(c, aznavourBest, new Morceau("For Me Formidable",         157, "Chanson française", 1963, aznavour));
        add(c, aznavourBest, new Morceau("Hier encore",               189, "Chanson française", 1964, aznavour));
        add(c, aznavourBest, new Morceau("Comme ils disent",          276, "Chanson française", 1972, aznavour));
        add(c, aznavourBest, new Morceau("Les Comédiens",             169, "Chanson française", 1962, aznavour));
        add(c, aznavourBest, new Morceau("Je m'voyais déjà",          223, "Chanson française", 1960, aznavour));
        add(c, aznavourBest, new Morceau("She",                       175, "Pop/Chanson",       1974, aznavour));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — ÉDITH PIAF (VARIÉTÉ FR)
        // ═══════════════════════════════════════════════════════════

        Album piafBest = new Album("Les 50 plus belles chansons", 2007, piaf, "Compilation");
        c.ajouterAlbum(piafBest);
        add(c, piafBest, new Morceau("La Vie en rose",                199, "Chanson française", 1947, piaf));
        add(c, piafBest, new Morceau("Non, je ne regrette rien",      137, "Chanson française", 1960, piaf));
        add(c, piafBest, new Morceau("Hymne à l'amour",              193, "Chanson française", 1949, piaf));
        add(c, piafBest, new Morceau("Milord",                        202, "Chanson française", 1959, piaf));
        add(c, piafBest, new Morceau("Padam Padam",                   183, "Chanson française", 1951, piaf));
        add(c, piafBest, new Morceau("La Foule",                      187, "Chanson française", 1957, piaf));
        add(c, piafBest, new Morceau("Mon Dieu",                      215, "Chanson française", 1960, piaf));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — JACQUES BREL (VARIÉTÉ FR/BE)
        // ═══════════════════════════════════════════════════════════

        Album brelBest = new Album("Master série", 1998, brel, "Compilation");
        c.ajouterAlbum(brelBest);
        add(c, brelBest, new Morceau("Ne me quitte pas",               218, "Chanson française", 1959, brel));
        add(c, brelBest, new Morceau("Amsterdam",                      216, "Chanson française", 1964, brel));
        add(c, brelBest, new Morceau("Quand on n'a que l'amour",       195, "Chanson française", 1956, brel));
        add(c, brelBest, new Morceau("Les Bourgeois",                  178, "Chanson française", 1962, brel));
        add(c, brelBest, new Morceau("La Chanson des vieux amants",    210, "Chanson française", 1967, brel));
        add(c, brelBest, new Morceau("Le Plat Pays",                   180, "Chanson française", 1962, brel));
        add(c, brelBest, new Morceau("Ces gens-là",                    247, "Chanson française", 1966, brel));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — SERGE GAINSBOURG (VARIÉTÉ FR)
        // ═══════════════════════════════════════════════════════════

        Album gainsbourgBest = new Album("Gainsbourg... Forever", 2001, gainsbourg, "Compilation");
        c.ajouterAlbum(gainsbourgBest);
        add(c, gainsbourgBest, new Morceau("La Javanaise",            183, "Chanson française", 1963, gainsbourg));
        add(c, gainsbourgBest, new Morceau("Le Poinçonneur des Lilas",175, "Chanson française", 1958, gainsbourg));
        add(c, gainsbourgBest, new Morceau("Bonnie and Clyde",        190, "Pop/Chanson",       1968, gainsbourg));
        add(c, gainsbourgBest, new Morceau("L'Eau à la bouche",       147, "Chanson française", 1960, gainsbourg));
        add(c, gainsbourgBest, new Morceau("Comic Strip",             160, "Pop/Chanson",       1968, gainsbourg));
        add(c, gainsbourgBest, new Morceau("Aux armes et cætera",     231, "Reggae/Chanson",    1979, gainsbourg));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — JEAN-JACQUES GOLDMAN (VARIÉTÉ FR)
        // ═══════════════════════════════════════════════════════════

        Album goldmanBest = new Album("Singulier", 1996, jjGoldman, "Compilation");
        c.ajouterAlbum(goldmanBest);
        add(c, goldmanBest, new Morceau("Je te donne",                  259, "Pop/Variété",      1985, jjGoldman));
        add(c, goldmanBest, new Morceau("Quand la musique est bonne",   237, "Rock/Variété",     1982, jjGoldman));
        add(c, goldmanBest, new Morceau("Envole-moi",                   238, "Pop/Variété",      1984, jjGoldman));
        add(c, goldmanBest, new Morceau("Au bout de mes rêves",         210, "Pop/Variété",      1982, jjGoldman));
        add(c, goldmanBest, new Morceau("Il suffira d'un signe",        281, "Pop/Rock",         1981, jjGoldman));
        add(c, goldmanBest, new Morceau("Là-bas",                       265, "Pop/Variété",      1987, jjGoldman));
        add(c, goldmanBest, new Morceau("Je marche seul",               267, "Rock/Variété",     1985, jjGoldman));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — THE WEEKND (POP/R&B)
        // ═══════════════════════════════════════════════════════════

        Album afterHours = new Album("After Hours", 2020, theWeeknd, "Studio");
        c.ajouterAlbum(afterHours);
        add(c, afterHours, new Morceau("Blinding Lights",        200, "Synth Pop/R&B", 2020, theWeeknd));
        add(c, afterHours, new Morceau("Save Your Tears",        215, "Pop",           2020, theWeeknd));
        add(c, afterHours, new Morceau("In Your Eyes",           237, "Synth Pop",     2020, theWeeknd));
        add(c, afterHours, new Morceau("Heartless",              198, "R&B/Trap",      2020, theWeeknd));
        add(c, afterHours, new Morceau("After Hours",            361, "R&B",           2020, theWeeknd));
        add(c, afterHours, new Morceau("Too Late",               239, "R&B/Pop",       2020, theWeeknd));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — DRAKE (RAP/R&B)
        // ═══════════════════════════════════════════════════════════

        Album scorpion = new Album("Scorpion", 2018, drake, "Studio");
        c.ajouterAlbum(scorpion);
        add(c, scorpion, new Morceau("God's Plan",              198, "Hip-Hop/Pop",   2018, drake));
        add(c, scorpion, new Morceau("Nice For What",           210, "Hip-Hop/Pop",   2018, drake));
        add(c, scorpion, new Morceau("In My Feelings",          217, "Hip-Hop/Pop",   2018, drake));
        add(c, scorpion, new Morceau("Nonstop",                 234, "Hip-Hop/Trap",  2018, drake));
        add(c, scorpion, new Morceau("Don't Matter to Me",      240, "R&B/Pop",       2018, drake));
        add(c, scorpion, new Morceau("Emotionless",             303, "R&B",           2018, drake));

        // ═══════════════════════════════════════════════════════════
        // ALBUMS & MORCEAUX — TAYLOR SWIFT (POP)
        // ═══════════════════════════════════════════════════════════

        Album ts1989 = new Album("1989", 2014, taylorSwift, "Studio");
        c.ajouterAlbum(ts1989);
        add(c, ts1989, new Morceau("Shake It Off",              219, "Pop",         2014, taylorSwift));
        add(c, ts1989, new Morceau("Blank Space",               231, "Synth Pop",   2014, taylorSwift));
        add(c, ts1989, new Morceau("Style",                     231, "Pop",         2014, taylorSwift));
        add(c, ts1989, new Morceau("Bad Blood",                 211, "Pop",         2014, taylorSwift));
        add(c, ts1989, new Morceau("Wildest Dreams",            220, "Dream Pop",   2014, taylorSwift));
        add(c, ts1989, new Morceau("Out of the Woods",          236, "Synth Pop",   2014, taylorSwift));

        return c;
    }

    /**
     * Ajoute un morceau à l'album et au catalogue en une seule opération.
     */
    private static void add(Catalogue c, Album album, Morceau morceau) {
        album.ajouterMorceau(morceau);
        c.ajouterMorceau(morceau);
    }
}
