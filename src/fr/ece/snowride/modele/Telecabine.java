package fr.ece.snowride.modele;

/**
 * Telecabine = specialisation de RemonteeMecanique avec contrainte de capacite de cabine
 */
public class Telecabine extends RemonteeMecanique { //herite de RemonteeMecanique
    private final int capaciteCabine; //nb de places max par cabine

    public Telecabine(String identifiant, String nom, int longueur, EtatArc etat,
                      double dureeTrajet, int capaciteCabine, int capaciteHoraire,
                      PointDomaine depart, PointDomaine arrivee) {
        super(identifiant, nom, longueur, etat, dureeTrajet, capaciteCabine, capaciteHoraire, depart, arrivee); //appelle constructeur RemonteeMecanique
        this.capaciteCabine = capaciteCabine; //capacite cabine = specifique
    }

    public int getCapaciteCabine() {
        return capaciteCabine;
    } //lit capacite cabine

    @Override //redefinit methode getType de RemonteeMecanique
    public TypeRemontee getType() {
        return TypeRemontee.TELECABINE;
    } //remontee = telecabine
}
