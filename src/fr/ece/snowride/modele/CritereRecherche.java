package fr.ece.snowride.modele; 

/**
 * Classe qui stocke les criteres de l'usager pour sa recherche d'itineraire
 * Elle sert a dire quels arcs on a le droit d'utiliser
 * et ce qu'on cherche a optimiser (duree, longueur et multicritere).
 */
public class CritereRecherche {

    // Attributs
    private Niveau niveauMax; //niveau de piste maximal
    private double dureeMax; // duree maximale du parcours, en minutes
    private TypeRemontee typeRemontee;
    private int nbreDescentesSouhaite;
    private TypeCritere critere; // choix entre duree, longueur et multicritere
    private boolean retourAuDepart;
    private double poidsDuree; //poids de la duree dans la somme ponderee (extension multicritere)
    private double poidsLongueur; //poids de la longueur dans la somme ponderee  (extension multicritere)
    private boolean eviterSaturees; //eviter les remontees saturees  (extension goulots)

    //Constructeurs : construit un critere de recherche par defaut
    public CritereRecherche() {
        this.niveauMax = Niveau.NOIR;   // NOIR = le plus difficile
        this.dureeMax = Double.POSITIVE_INFINITY;// pas de limite de duree
        this.typeRemontee = null;  // tous types autorises
        this.nbreDescentesSouhaite = 1;
        this.critere = TypeCritere.DUREE;
        this.retourAuDepart = false;
        this.poidsDuree = 0.6; // duree compte pour 60% (extension multicritere)
        this.poidsLongueur = 0.4; // longueur compte pour 40% (multicritere)
        this.eviterSaturees = false;
    }

     //Constructeur : construit un critere avec les valeurs choisies par l'usager
    public CritereRecherche(Niveau niveauMax, double dureeMax, TypeRemontee typeRemontee, int nbreDescentesSouhaite, TypeCritere critere) {
        this();   // on commence par les valeurs par defaut
        if (niveauMax != null) {
            this.niveauMax = niveauMax;
        }
        if (dureeMax > 0) {
            this.dureeMax = dureeMax;
        }
        this.typeRemontee = typeRemontee;
        this.nbreDescentesSouhaite = Math.max(0, nbreDescentesSouhaite);   // jamais negatif
        if (critere != null) {
            this.critere = critere;
        }
    }

    /**
     * Methode principale : verifie si un arc est empruntable, c'est-a-dire s'il est ouvert et conforme aux preferences du skieur
     * Une piste est refusee si elle est plus difficile que le niveau maximal
     * une remontee est refusee si son type n'est pas celui demande.
     * parametre arc : arc a evaluer
     * retourne : true si l'arc est ouvert et conforme aux preferences
     */
    public boolean accepte(Arc arc) {
        // arc null ou ferme : on ne peut pas l'utiliser
        if (arc == null || !arc.estOuvert()) {
            return false;
        }
        // cas d'une piste : on compare son niveau au niveau maximal accepte
        if (arc instanceof Piste) {
            Piste piste = (Piste) arc;   // conversion (cast) : on sait que c'est une piste
            return piste.getNiveauPiste().estInferieurOuEgal(niveauMax);
        }
        // cas d'une remontee : on compare son type au type voulu
        if (arc instanceof RemonteeMecanique) {
            RemonteeMecanique remontee = (RemonteeMecanique) arc; // cast
            if (typeRemontee != null && remontee.getType() != typeRemontee) {
                return false;   // un type precis est demande et ce n'est pas celui-la
            }
            return true;
        }
        return true;
    }

    //getter
    public Niveau getNiveauMax() {
        return niveauMax;
    }

    //setter
    public void setNiveauMax(Niveau niveauMax) { //modifie le niveau de piste maximal accepte
        if (niveauMax != null) {
            this.niveauMax = niveauMax;
        } else {
            this.niveauMax = Niveau.NOIR;   // valeur par defaut (NOIR)
        }
    }

    //getter
    public double getDureeMax() {
        return dureeMax;
    }

    //setter
    public void setDureeMax(double dureeMax) {
        if (dureeMax > 0) {
            this.dureeMax = dureeMax;
        } else {
            this.dureeMax = Double.POSITIVE_INFINITY;   // pas de limite (infini)
        }
    }


    //getter
    public TypeRemontee getTypeRemontee() {
        return typeRemontee;
    }

    //setter
    public void setTypeRemontee(TypeRemontee typeRemontee) {
        this.typeRemontee = typeRemontee;
    }

    // getter
    public int getNbreDescentesSouhaite() {
        return nbreDescentesSouhaite;
    }

    //setter
    public void setNbreDescentesSouhaite(int nbreDescentesSouhaite) {
        this.nbreDescentesSouhaite = Math.max(0, nbreDescentesSouhaite);
    }

    //getter
    public TypeCritere getCritere() {
        return critere; // retourne : le critere (DUREE, LONGUEUR ou MULTICRITERE)
    }

    //setter
    public void setCritere(TypeCritere critere) {
        if (critere != null) {
            this.critere = critere;
        } else {
            this.critere = TypeCritere.DUREE;   // valeur par defaut
        }
    }

    //getter
    public boolean isRetourAuDepart() { // indique si le parcours doit revenir au depart
        return retourAuDepart;
    }

    //setter
    public void setRetourAuDepart(boolean retourAuDepart) {
        this.retourAuDepart = retourAuDepart;
    }

    // getter (extension multicritere)
    public double getPoidsDuree() {
        return poidsDuree;
    }

    //setter (extension multicritere)
    public void setPoidsDuree(double poidsDuree) {
        this.poidsDuree = Math.max(0.0, poidsDuree);
    }

    // getter (extension multicritere)
    public double getPoidsLongueur() {
        return poidsLongueur;
    }

    //setter (extension multicritere)
    public void setPoidsLongueur(double poidsLongueur) {
        this.poidsLongueur = Math.max(0.0, poidsLongueur);
    }

    //getter : indique si on evite les remontees saturees (extension goulots)
    public boolean isEviterSaturees() {
        return eviterSaturees;
    }

    //setter : active/desactive l'evitement des remontees saturees
    public void setEviterSaturees(boolean eviterSaturees) {
        this.eviterSaturees = eviterSaturees;
    }
}
