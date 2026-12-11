package fr.ece.snowride.modele;

/**
 * Classe qui stocke les resultats de l'analyse de capacite et de saturation d'une remontee mecanique.
 * Indique si c'est un goulot d'etranglement
 */
public class IndicateurRemontee {
    // attribut constant
    public static final double SEUIL_GOULOT_POURCENT = 80.0; //seuil a partir duquel une remontee est consideree comme un goulot (80 %)
    // attributs
    private final RemonteeMecanique remontee;
    private final int nbItineraires; // nbre itineraires qui passent par cette remontee
    private final int capaciteHoraire; //nombre de skieurs que la remontee peut transporter par heure (sk/h)
    private final int fluxEstime; //nbre de skieurs estimes qui veulent utiliser la remontee par heure (sk/h)
    private final double tauxUtilisation; //en % (flux estime par rapport a la capacite)

    // constructeur
    public IndicateurRemontee(RemonteeMecanique remontee, int nbItineraires, int fluxEstime, double tauxUtilisation) {
        this.remontee = remontee;
        this.nbItineraires = nbItineraires;
        this.capaciteHoraire = remontee.getCapaciteHoraire(); // lue dans la remontee
        this.fluxEstime = fluxEstime;
        this.tauxUtilisation = tauxUtilisation;
    }
    // getters
    public RemonteeMecanique getRemontee() {
        return remontee;
    }
    public int getNbItineraires() {
        return nbItineraires;
    }
    public int getCapaciteHoraire() {
        return capaciteHoraire;
    }
    public int getFluxEstime() {
        return fluxEstime;
    }
    public double getTauxUtilisation() {
        return tauxUtilisation;
    }

    /**
     * Methode qui indique si la remontee est consideree comme un goulot d'etranglement (si taux d'utilisation >= 80 %)
     * retourne : true si goulot potentiel
     */
    public boolean estGoulot() {
        return tauxUtilisation >= SEUIL_GOULOT_POURCENT; // taux d'utilisation >= 80 %
    }

    /**
     * Methode qui redefinie toString(). Construit le texte affiche pour la remontee :
     * identifiant, nom, nombre d'itineraires, capacite, flux et taux d'utilisation, avec la mention [GOULOT] si c'est un goulot.
     * retourne : le texte decrivant l'indicateur
     */
    @Override
    public String toString() {
        return String.format("%s (%s) : %d itineraire(s) | Capacite : %d sk/h | Flux : %d sk/h | Utilisation : %.1f%%%s",
                remontee.getIdentifiant(), remontee.getNom(), nbItineraires, capaciteHoraire, fluxEstime, tauxUtilisation, estGoulot() ? " [GOULOT]" : "");
    }
}
