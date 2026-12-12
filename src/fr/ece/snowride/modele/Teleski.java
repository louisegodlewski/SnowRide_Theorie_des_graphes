package fr.ece.snowride.modele;

/**
 * Teleski = spécialisation de RemonteeMecanique avec une contrainte du nb d'utilisateurs
 */
public class Teleski extends RemonteeMecanique { //herite de RemonteeMecanique
    private final int tailleUtilisateur; //nb d'utilisateurs possible

    public Teleski(String identifiant, String nom, int longueur, EtatArc etat,
                   double dureeTrajet, int tailleUtilisateur, int capaciteHoraire,
                   PointDomaine depart, PointDomaine arrivee) {
        super(identifiant, nom, longueur, etat, dureeTrajet, tailleUtilisateur, capaciteHoraire, depart, arrivee); //appelle constructeur RemonteeMecanique
        this.tailleUtilisateur = tailleUtilisateur; //taille utilisateur = specifique 
    }

    public int getTailleUtilisateur() {
        return tailleUtilisateur;
    } //lit taille utilisateur

    @Override //redefinit methode getType de RemonteeMecanique
    public TypeRemontee getType() {
        return TypeRemontee.TELESKI;
    } //remontee = teleski
}
