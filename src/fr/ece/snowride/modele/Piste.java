package fr.ece.snowride.modele;

/**
 * Piste =piste de ski qui relie un point (=en haut) à un autre point (=bas).
 * Duree calculée grace a sa longueur et sa difficulte.
 */
public class Piste extends Arc { //herite de Arc
    private final Niveau niveauPiste; //difficulté piste : vert, bleu, rouge, noir

    /**
     * Piste : construit une piste de ski
     */
    public Piste(String identifiant, String nom, int longueur, EtatArc etat,
                 Niveau niveauPiste, PointDomaine depart, PointDomaine arrivee) {
        super(identifiant, nom, longueur, etat, depart, arrivee);//appelle constructeur de arc
        if (niveauPiste == null) { //si difficulté pas donné lance exception
            throw new IllegalArgumentException("Le niveau de piste est obligatoire.");
        }
        if (depart.getAltitude() <= arrivee.getAltitude()) { //si arrivée + haute que depart lance exception
            throw new IllegalArgumentException(
                    "Sens de circulation invalide pour la piste " + identifiant +
                            " : altitude depart (" + depart.getAltitude() + ") <= arrivee (" + arrivee.getAltitude() + ")");
        }
        this.niveauPiste = niveauPiste; //initialise difficulté
    }

    public Niveau getNiveauPiste() {
        return niveauPiste;
    } //lit niveau piste
    
    @Override // redefinit methode duree de arc (=duree descente en min selon difficulté)
    public double duree() { //calcule duree en focntion de la difficulte
        double vitesseMetresParMinute; //vitesse en metre par minute
        switch (niveauPiste) {
            case VERT:
                vitesseMetresParMinute = 250.0; //250m/min environ 15km/h
                break;
            case BLEU:
                vitesseMetresParMinute = 1000.0 / 3.0; //333m/min environ 20km/h
                break;
            case ROUGE:
                vitesseMetresParMinute = 1250.0 / 3.0; //416m/min environ 25km/h
                break;
            case NOIR:
            default:
                vitesseMetresParMinute = 500.0; //500m/min environ 30km/h
                break;
        }
        return Math.round((getLongueur() / vitesseMetresParMinute) * 100.0) / 100.0; //retourne le temps(min)= longueur/vitesse
    }

    @Override // redefinit methode tostring
    public String toString() { //affiche piste avec identifiant, nom, difficulté, longueur, durée, sens, état
        return String.format("%s - Piste %s (%s, %d m, %.1f min, %s -> %s) [%s]",
                getIdentifiant(), getNom(), niveauPiste.getLibelle(), getLongueur(), duree(),
                getDepart().getIdentifiant(), getArrivee().getIdentifiant(), getEtat().getLibelle());
    }
}
