package fr.ece.snowride.modele;

/**
 * Telesiege = specialisation de RemonteeMecanique avec une contrainte du nb de places
 */
public class Telesiege extends RemonteeMecanique { //herite de RemonteeMecanique
    private final int nbPlaces; //nb de place max

    public Telesiege(String identifiant, String nom, int longueur, EtatArc etat,
                     double dureeTrajet, int nbPlaces, int capaciteHoraire,
                     PointDomaine depart, PointDomaine arrivee) {
        super(identifiant, nom, longueur, etat, dureeTrajet, nbPlaces, capaciteHoraire, depart, arrivee); //appelle constructeur de RemonteeMecanique
        this.nbPlaces = nbPlaces; //nb de places max = specifique
    }

    public int getNbPlaces() {
        return nbPlaces;
    } //lit le lb de places

    @Override //redefinit methode getType de RemonteeMecanique
    public TypeRemontee getType() {
        return TypeRemontee.TELESIEGE;
    } // remontee = telesiege
}
