package javazic.model;

import java.io.Serializable;
import java.util.List;

/**
 * Conteneur principal pour la sérialisation de toutes les données.
 * Regrouper Catalogue et abonnés dans un seul objet garantit la cohérence
 * des références (ex: un Morceau dans une Playlist est le même objet que
 * dans le Catalogue).
 */
public class AppData implements Serializable {
    private static final long serialVersionUID = 1L;

    public Catalogue catalogue;
    public List<Abonne> abonnes;

    public AppData(Catalogue catalogue, List<Abonne> abonnes) {
        this.catalogue = catalogue;
        this.abonnes = abonnes;
    }
}
