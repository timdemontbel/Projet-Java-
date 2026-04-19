package javazic.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un groupe musical.
 */
public class Groupe extends MusicienBase {
    private static final long serialVersionUID = 1L;

    private List<Artiste> membres;

    public Groupe(String nom) {
        super(nom);
        this.membres = new ArrayList<>();
    }

    public List<Artiste> getMembres() { return membres; }

    public void ajouterMembre(Artiste artiste) {
        if (!membres.contains(artiste)) {
            membres.add(artiste);
            artiste.setGroupe(this);
        }
    }

    public boolean retirerMembre(Artiste artiste) {
        boolean removed = membres.remove(artiste);
        if (removed) artiste.setGroupe(null);
        return removed;
    }

    @Override
    public String getType() { return "Groupe"; }

    @Override
    public String toString() {
        return nom + " [Groupe, " + membres.size() + " membre(s)]";
    }
}
