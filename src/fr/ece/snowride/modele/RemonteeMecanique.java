package fr.ece.snowride.modele;

/**
 * Remontee mecanique : remontee qui relie un point bas a un point haut (durée de trajet, détail remontée, capacité horaire)
 */
public abstract class RemonteeMecanique extends Arc { //classe abstraite qui herite de Arc
    private final double dureeTrajet; //duree en min
    private final int detailRemontee; //taille utilisateur, nb places ou capacité cabine en fonction du type de remontee
    private int capaciteHoraire; //nb max de skieurs par heure

    /**
     * Construit une remontee mecanique.
     * Paramètres : identifiant, nom, longueur(m), etat, dureeTrajet(min), detailRemontee (taille utilisateur, nb places, capacite cabine), capaciteHoraire, depart, arrivee
     */
    protected RemonteeMecanique(String identifiant, String nom, int longueur, EtatArc etat,
                                double dureeTrajet, int detailRemontee, int capaciteHoraire,
                                PointDomaine depart, PointDomaine arrivee) {
        super(identifiant, nom, longueur, etat, depart, arrivee); //appelle constructeur de Arc
        if (dureeTrajet <= 0) { //si duree <0 lance exception
            throw new IllegalArgumentException("Valeur non strictement positive pour dureeTrajet : " + dureeTrajet);
        }
        if (detailRemontee <= 0) { //si valeur<0 lance exception
            throw new IllegalArgumentException("Valeur non strictement positive pour detailRemontee : " + detailRemontee);
        }
        if (capaciteHoraire <= 0) { //si valeur<0 lance exception
            throw new IllegalArgumentException("Valeur non strictement positive pour capaciteHoraire : " + capaciteHoraire);
        }
        if (depart.getAltitude() >= arrivee.getAltitude()) { //si depart + haut que arrivee lance exception
            throw new IllegalArgumentException(
                    "Sens de circulation invalide pour la remontee " + identifiant +
                            " : altitude depart (" + depart.getAltitude() + ") >= arrivee (" + arrivee.getAltitude() + ")");
        }
        this.dureeTrajet = dureeTrajet;
        this.detailRemontee = detailRemontee;
        this.capaciteHoraire = capaciteHoraire;
    }

    public abstract TypeRemontee getType(); //lit type de remontee

    @Override //redefinit la methode duree de Arc
    public double duree() {
        return dureeTrajet;
    } //duree = duree trajet

    public double getDureeTrajet() {
        return dureeTrajet;
    } //lit duree du trajet

    public int getDetailRemontee() {
        return detailRemontee;
    } //lit detail remontee (taille utilisateur, nombre de places ou capacité cabine)

    public int getCapaciteHoraire() {
        return capaciteHoraire;
    } //lit capacite horaire

    public void setCapaciteHoraire(int capaciteHoraire) { //change capacite horaire (
        if (capaciteHoraire <= 0) { //si capcite<0 lance exception
            throw new IllegalArgumentException("La capacite horaire doit etre strictement positive.");
        }
        this.capaciteHoraire = capaciteHoraire;
    }

    @Override //redefinit methode toString
    public String toString() {
        return String.format("%s - %s %s (%d m, %.1f min, %d sk/h, %s -> %s) [%s]",
                getIdentifiant(), getType().getLibelle(), getNom(), getLongueur(), duree(),
                capaciteHoraire, getDepart().getIdentifiant(), getArrivee().getIdentifiant(),
                getEtat().getLibelle()); //affiche id, type, nom, longueur, duree, capacite, sens, etat
    }
}
