package javazic.model;

/**
 * Représente un administrateur du système.
 */
public class Administrateur extends Utilisateur {
    private static final long serialVersionUID = 1L;

    public Administrateur(String username, String motDePasse) {
        super(username, motDePasse);
    }

    @Override
    public String getRole() { return "Administrateur"; }
}
