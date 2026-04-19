package javazic.model;

import java.io.Serializable;

/**
 * Avis (note + commentaire) d'un abonné sur un morceau.
 */
public class Avis implements Serializable {
    private static final long serialVersionUID = 1L;

    private String usernameAbonne;
    private int note; // 1 à 5
    private String commentaire;

    public Avis(String usernameAbonne, int note, String commentaire) {
        if (note < 1 || note > 5) throw new IllegalArgumentException("La note doit être entre 1 et 5.");
        this.usernameAbonne = usernameAbonne;
        this.note = note;
        this.commentaire = (commentaire == null) ? "" : commentaire;
    }

    public String getUsernameAbonne() { return usernameAbonne; }

    public int getNote() { return note; }
    public void setNote(int note) {
        if (note < 1 || note > 5) throw new IllegalArgumentException("La note doit être entre 1 et 5.");
        this.note = note;
    }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    @Override
    public String toString() {
        String stars = "*".repeat(note);
        String s = usernameAbonne + " : " + stars + " (" + note + "/5)";
        if (!commentaire.isEmpty()) s += "\n    \"" + commentaire + "\"";
        return s;
    }
}
