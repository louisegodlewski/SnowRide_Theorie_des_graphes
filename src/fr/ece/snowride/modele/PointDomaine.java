package fr.ece.snowride.modele; //déclaration package

import java.util.Objects; //on importe bibliothèque pour utiliser hashCode

/**
 * Un sommet du graphe represente un lieu remarquable du domaine skiable
 * (depart/arrivee de remontee, croisement de pistes, point d'interet).
 */

public class PointDomaine {
    //attributs d'un sommet
    private final String identifiant;
    private final String nom;
    private final int altitude;
    private final boolean source; //0=pas source du domaine, 1=source du domaine
    private boolean accessible;//0=inaccessible  et 1=accessible
    private final TypePointInteret pointInteret;
    private final String libellePointInteret;

    //constructeur
    public PointDomaine(String identifiant, String nom, int altitude, boolean source, String libellePointInteret) {
        if (identifiant == null || identifiant.trim().isEmpty()) { //vérifie que identifiant n'est pas null
            throw new IllegalArgumentException("L'identifiant du point est obligatoire.");
        }
        if (nom == null || nom.trim().isEmpty()) { //vérifie que nom n'est pas null
            throw new IllegalArgumentException("Le nom du point est obligatoire.");
        }
        if (altitude < 0) { //vérifie que altitude strictement positive sinon lève exception
            throw new IllegalArgumentException("L'altitude doit etre positive : " + altitude);
        }
        this.identifiant = identifiant.trim();
        this.nom = nom.trim();
        this.altitude = altitude;
        this.source = source;
        this.accessible = source; //seul point source accessible au début
        this.libellePointInteret = libellePointInteret == null ? "" : libellePointInteret.trim(); //sauvegarde texte du point d'intérêt
        this.pointInteret = TypePointInteret.fromString(this.libellePointInteret); //déduit l'énumération TypePointInteret
    }

    //getters
    public String getIdentifiant() {
        return identifiant;
    }

    public String getNom() {
        return nom;
    }

    public int getAltitude() {
        return altitude;
    }

    public boolean isSource() {
        return source;
    }

    public boolean isAccessible() {
        return accessible;
    }

    public TypePointInteret getPointInteret() {
        return pointInteret;
    }

    public String getLibellePointInteret() {
        return libellePointInteret;
    }

    //setters
    public void setAccessible(boolean accessible) {
        this.accessible = accessible;
    }

    // redéfinit la méthode equals pour comparer deux PointDomaine selon leur identifiant
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PointDomaine)) return false;
        PointDomaine that = (PointDomaine) o;
        return identifiant.equals(that.identifiant);
    }

    // redéfinit méthode hashCode pour calculer un code de hachage à partir de son identifiant
    @Override
    public int hashCode() {
        return Objects.hash(identifiant);
    }


    // redéfinit la méthode toString pour retourner un affichage clair des informations du point
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(identifiant).append(" - ").append(nom).append(" (").append(altitude).append(" m)");
        //append : ajouter nouvel élément à la fin du texte
        if (source) { //si source=1, on ajoute ce texte
            sb.append(" [Source]");
        }
        if (pointInteret != TypePointInteret.AUCUN) { // si point possède un point d'intéret, on ajoute libelle
            sb.append(" [").append(libellePointInteret.isEmpty() ? pointInteret.getLibelle() : libellePointInteret).append("]");
        }
        return sb.toString(); //toString() => convertir le StringBuiler en chaine de caracteres classique
    }
}
