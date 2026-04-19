package javazic.model;

import java.io.Serializable;

/**
 * Classe abstraite représentant un utilisateur du système.
 */
public abstract class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String username;
    protected String motDePasse;

    public Utilisateur(String username, String motDePasse) {
        this.username = username;
        this.motDePasse = motDePasse;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public boolean verifierMotDePasse(String mdp) {
        return this.motDePasse.equals(mdp);
    }

    /** @return le rôle de l'utilisateur (ex: "Abonné", "Administrateur") */
    public abstract String getRole();

    @Override
    public String toString() {
        return username + " [" + getRole() + "]";
    }
}
