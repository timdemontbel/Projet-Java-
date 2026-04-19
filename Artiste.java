package javazic.model;

/**
 * Représente un artiste solo.
 */
public class Artiste extends MusicienBase {
    private static final long serialVersionUID = 1L;

    private String prenom;
    private Groupe groupe; // peut être null

    public Artiste(String prenom, String nom) {
        super(nom);
        this.prenom = prenom;
        this.groupe = null;
    }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public Groupe getGroupe() { return groupe; }
    public void setGroupe(Groupe groupe) { this.groupe = groupe; }

    /** @return prénom + nom */
    public String getNomComplet() { return prenom + " " + nom; }

    @Override
    public String getType() { return "Artiste"; }

    @Override
    public String toString() {
        String s = prenom + " " + nom;
        if (groupe != null) s += " (membre de " + groupe.getNom() + ")";
        return s;
    }
}
